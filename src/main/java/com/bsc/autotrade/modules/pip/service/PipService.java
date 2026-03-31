package com.bsc.autotrade.modules.pip.service;

import com.bsc.autotrade.api.factory.EnityFactory;
import com.bsc.autotrade.api.model.RequestWrapper;
import com.bsc.autotrade.api.model.ResponseWrapper;
import com.bsc.autotrade.api.model.request.pip.PipPlanRequestDetail;
import com.bsc.autotrade.api.model.response.pip.PipResponseDetail;
import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.constant.Enum.OrderType;
import com.bsc.autotrade.infrastructure.cache.ICache;
import com.bsc.autotrade.infrastructure.cache.LocalCache;
import com.bsc.autotrade.listener.adapter.model.StockInfo;
import com.bsc.autotrade.model.Instrument;
import com.bsc.autotrade.model.Quote;
import com.bsc.autotrade.model.portfolio.PortfolioDTO;
import com.bsc.autotrade.model.portfolio.PortfolioItemDTO;
import com.bsc.autotrade.modules.pip.repository.PipPlanRepository;
import com.bsc.autotrade.modules.pip.repository.UserPortfolioRepository;
import com.bsc.autotrade.thread.OrderQueue;
import com.bsc.autotrade.utility.DateTime;
import com.bsc.autotrade.utility.MarketUtils;
import com.hazelcast.map.IMap;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.bsc.autotrade.constant.CommonConstants.*;
import static com.bsc.autotrade.constant.CommonConstants.ErrorMessages.INTERNAL_ERROR;
import static com.bsc.autotrade.constant.CommonConstants.InvestCycle.*;
import static com.bsc.autotrade.constant.CommonConstants.OrderStatus.*;
import static com.bsc.autotrade.infrastructure.cache.LocalCache.sessionMap;
import static com.bsc.autotrade.utility.GenerateData.genKeyCache;

@Service
@Slf4j
public class PipService {

    @Autowired
    EnityFactory enityFactory;
    @Autowired
    PipPlanRepository pipRepository;
    @Autowired
    UserPortfolioRepository userPortfolioRepository;
    @Autowired
    DefaultPortfolioService defaultPortfolioService;
    @Autowired
    GetCorePortfolioService getCorePortfolioService;
    @Autowired
    OrderQueue orderQueue;
    @Autowired
    MarketUtils marketUtils;

    @Autowired
    @Qualifier("orderCache")
    ICache orderCache;
    @Autowired
    @Qualifier("stockInfoCache")
    ICache stockInfoCache;


    private static final String DIGITS = "0123456789";
    private static final Random RAND = new Random();
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public void initData() {
        pipRepository.initData();
    }

    // =========================================================================================
    // 1. PROCESS REQUEST (ENTRY POINT)
    // =========================================================================================
    public ResponseWrapper process(RequestWrapper request) {
        log.info("process PipService: " + request.toString());
        PipPlanRequestDetail detail = (PipPlanRequestDetail) request.getDetail();
        String action = detail.getAction();

        if (action.equalsIgnoreCase(CommonConstants.Action.PLACE_ORDER)) {
            if (isActivePlanExistOnAccount(detail.getAcctNo(), null)) {
                String errMsg = String.format("Tiểu khoản này đang được sử dụng cho 1 kế hoạch đầu tư khác.");
                return enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.INVALID_ORDER, errMsg, "");
            }

            Quote quote = mapRequestToQuote(detail);
            quote.setStatus(CommonConstants.OrderStatus.ORDER_STATUS_PENDING);
            quote.setActivationCount(0L);

            if (!ONCE.equalsIgnoreCase(quote.getInvestCycle())) {
                quote.setRecurringRestructure(true);
            }

            LocalDate firstRunDate = LocalDate.now(ZONE);
            boolean isMarketOpen = isContinuousMarket();

            if (!isMarketOpen) {
                LocalTime nowTime = LocalTime.now(ZONE);
                if (!DateTime.isWorkingDay(firstRunDate) || nowTime.isAfter(LocalTime.of(14, 30))) {
                    firstRunDate = nextWorkingDay(firstRunDate);
                }
            }

            quote.setOrderStartDate(firstRunDate.toString());
            quote.setExpectedNextDate(firstRunDate.toString());
            quote.setNextProcessDate(null);

            try {
                pipRepository.save(quote);
                String cacheKey = genKeyCache(quote.getInvestCycle(), quote.getInvestDay(), quote.getOrderTime());
                orderCache.putOrderMap(OrderType.PIP, cacheKey, quote);

                if (!isMarketOpen) {
                    String msg = String.format("Ngoài giờ giao dịch. Kế hoạch đã được lưu và dự kiến sẽ được thực hiện vào phiên làm việc tiếp theo!");
                    return enityFactory.errorResponseEnity(ErrorCodes.SUCCESS, msg, "");
                }

                ResponseWrapper response = enityFactory.successedResponseEnity(request.getMsgType());
                PipResponseDetail resDetail = (PipResponseDetail) response.getDetail();
                resDetail.setQuoteId(quote.getQuoteId());
                return response;

            } catch (Exception e) {
                log.error("Error creating PIP Quote", e);
                return enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.INTERNAL_ERROR, INTERNAL_ERROR, "");
            }

        } else if (action.equalsIgnoreCase(CommonConstants.Action.AMEND_ORDER)) {
            Quote oldQuote = pipRepository.findByQuoteId(detail.getQuoteId());
            if (oldQuote != null) {
                if (CommonConstants.OrderStatus.ORDER_STATUS_ACTIVED.equalsIgnoreCase(oldQuote.getStatus()) ||
                        CommonConstants.OrderStatus.ORDER_STATUS_CANCELED.equalsIgnoreCase(oldQuote.getStatus())) {
                    return enityFactory.errorResponseEnity(
                            CommonConstants.ErrorCodes.INVALID_ORDER,
                            "Kế hoạch đã kết thúc hoặc đã hủy, không thể chỉnh sửa thông tin.",
                            ""
                    );
                }

                if (isActivePlanExistOnAccount(oldQuote.getAcctNo(), oldQuote.getQuoteId())) {
                    String errMsg = String.format("Không thể sửa! Tiểu khoản %s đang có một kế hoạch đầu tư khác đang hoạt động.", oldQuote.getAcctNo());
                    return enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.INVALID_ORDER, errMsg, "");
                }

                String oldKey = genKeyCache(oldQuote.getInvestCycle(), oldQuote.getInvestDay(), oldQuote.getOrderTime());
                orderCache.removeOrderMap(OrderType.PIP, oldKey, oldQuote.getQuoteId());

                updateQuoteFromRequest(oldQuote, detail);

                // [NEW] Tính toán lại Ngày chạy dự kiến do chu kỳ/ngày/giờ vừa bị thay đổi
                LocalDate currentDate = LocalDate.now(ZONE);
                if (ONCE.equalsIgnoreCase(oldQuote.getInvestCycle())) {
                    oldQuote.setExpectedNextDate(currentDate.toString());
                } else {
                    LocalDate nextDate = calculateNextExpectedDate(oldQuote, currentDate);
                    oldQuote.setExpectedNextDate(nextDate != null ? nextDate.toString() : null);

                    // Đồng bộ luôn NextProcessDate nếu cần
                    LocalTime executionTime = safeParseTime(oldQuote.getOrderTime());
                    if (nextDate != null && executionTime != null) {
                        oldQuote.setNextProcessDate(LocalDateTime.of(nextDate, executionTime).toString());
                    }
                }

                if (!CommonConstants.OrderStatus.ORDER_STATUS_STOP.equalsIgnoreCase(oldQuote.getStatus())) {
                    oldQuote.setStatus(CommonConstants.OrderStatus.ORDER_STATUS_PENDING);
                }

                pipRepository.update(oldQuote);

                String newKey = genKeyCache(oldQuote.getInvestCycle(), oldQuote.getInvestDay(), oldQuote.getOrderTime());
                orderCache.putOrderMap(OrderType.PIP, newKey, oldQuote);

                return enityFactory.successedResponseEnity(request.getMsgType());
            } else {
                return enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.INVALID_ORDER, "Plan not found", "");
            }

        } else if (action.equalsIgnoreCase(CommonConstants.Action.STOP_ORDER) ||
                action.equalsIgnoreCase(CommonConstants.Action.CONTINUE_ORDER)) {
            Quote quote = pipRepository.findByQuoteId(detail.getQuoteId());
            if (quote != null) {
                if (CommonConstants.OrderStatus.ORDER_STATUS_ACTIVED.equalsIgnoreCase(quote.getStatus()) ||
                        CommonConstants.OrderStatus.ORDER_STATUS_CANCELED.equalsIgnoreCase(quote.getStatus())) {
                    return enityFactory.errorResponseEnity(
                            CommonConstants.ErrorCodes.INVALID_ORDER,
                            "Lệnh đã kết thúc hoặc đã hủy, không thể tiếp tục hoặc tạm dừng.",
                            ""
                    );
                }
                if (action.equalsIgnoreCase(CommonConstants.Action.CONTINUE_ORDER)) {
                    if (isActivePlanExistOnAccount(quote.getAcctNo(), quote.getQuoteId())) {
                        String errMsg = String.format("Không thể tiếp tục! Tiểu khoản %s đang có một kế hoạch đầu tư khác hoạt động.", quote.getAcctNo());
                        return enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.INVALID_ORDER, errMsg, "");
                    }
                }

                String status = action.equalsIgnoreCase(CommonConstants.Action.STOP_ORDER) ? ORDER_STATUS_STOP : ORDER_STATUS_PENDING;
                quote.setStatus(status);

                if (action.equalsIgnoreCase(CommonConstants.Action.CONTINUE_ORDER)) {
                    quote.setSubStatus(null);
                }

                pipRepository.update(quote);
                orderCache.putOrderMap(OrderType.PIP, genKeyCache(quote.getInvestCycle(), quote.getInvestDay(), quote.getOrderTime()), quote);
                return enityFactory.successedResponseEnity(request.getMsgType());
            } else {
                return enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.INVALID_ORDER, "Plan not found", "");
            }
        }

        return enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.INVALID_ORDER, "Unknown Action", "");
    }


    // =========================================================================================
    // 2. SCHEDULER (QUÉT LỆNH)
    // =========================================================================================
    @Scheduled(cron = "${cron.autotrade.schedule.interval}")
    public void processPipPlansScheduled() {
        try {
            final LocalDate today = LocalDate.now(ZONE);
            final LocalDateTime nowDT = LocalDateTime.now(ZONE);

            IMap<String, Map<String, Quote>> planSchedule = orderCache.getOrderMapByType(OrderType.PIP);
            if (planSchedule == null) return;

            for (Map.Entry<String, Map<String, Quote>> entry : planSchedule.entrySet()) {
                Map<String, Quote> quoteMap = entry.getValue();
                if (quoteMap == null) continue;

                for (Quote quote : quoteMap.values()) {
                    if (quote == null || !ORDER_STATUS_PENDING.equalsIgnoreCase(quote.getStatus())) continue;

                    // 1. LỆNH CHẠY LẦN ĐẦU TIÊN (Dựa vào cờ ActivationCount)
                    if (quote.getActivationCount() != null && quote.getActivationCount() == 0) {
                        if (isContinuousMarket()) {
                            executeRestructure(quote); // Chạy ngay khi có cờ phiên mở cửa
                        }
                        continue;
                    }

                    // 2. LỆNH CHẠY ĐỊNH KỲ (Đã qua lần đầu)
                    if (quote.getNextProcessDate() != null) {
                        LocalDateTime runTime = parseDateTime(quote.getNextProcessDate(), today);
                        if (runTime != null && (nowDT.isAfter(runTime) || nowDT.isEqual(runTime))) {
                            executeRestructure(quote);
                        }
                    } else {
                        // Fallback cho Quote cũ
                        if (isTimeToRunNow(quote, nowDT.toLocalTime()) && isScheduledForToday(quote, today)) {
                            if (DateTime.isWorkingDay(today)) {
                                executeRestructure(quote);
                            } else {
                                LocalDate nextWD = chooseNextWorkingDayFallback(quote, today);
                                quote.setSubStatus(WAIT_NEXT_DAY);
                                quote.setNextProcessDate(LocalDateTime.of(nextWD, safeParseTime(quote.getOrderTime())).toString());
                                updateQuoteInDbAndCache(quote);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error processPipPlansScheduled: ", e);
        }
    }


    // =========================================================================================
    // 3. LOGIC THỰC THI (EXECUTION)
    // =========================================================================================

    private void executeRestructure(Quote quote) {
        quote.setStatus(ORDER_STATUS_PROCESSING);
        updateQuoteInDbAndCache(quote);
        log.info(">>> PIP RESTRUCTURE (SELL & BUY): QuoteID={}", quote.getQuoteId());
        try {
            List<PortfolioItemDTO> modelPortfolio = getAndFilterPortfolio(quote);
            Map<String, Long> currentHoldings = getCorePortfolioService.getCorePortfolio(quote.getAcctNo());

            CalculationResult result = calculateOrders(quote, modelPortfolio, currentHoldings);

            int sellCount = 0;
            for (OrderRequest order : result.getSellOrders()) {
                sendSingleOrder(quote, order);
                sellCount++;
            }

            int buyCount = 0;
            for (OrderRequest order : result.getBuyOrders()) {
                sendSingleOrder(quote, order);
                buyCount++;
            }

            log.info("Quote {} executed immediately. Sold {} and Bought {} orders.", quote.getQuoteId(), sellCount, buyCount);

            finishCycle(quote);

        } catch (Exception e) {
            log.error("Lỗi khi tái cơ cấu Quote: " + quote.getQuoteId(), e);
            quote.setStatus(ORDER_STATUS_PENDING);
            updateQuoteInDbAndCache(quote);
        }
    }

    private CalculationResult calculateOrders(Quote quote, List<PortfolioItemDTO> modelPortfolio, Map<String, Long> currentHoldings) {
        List<OrderRequest> sells = new ArrayList<>();
        List<OrderRequest> buys = new ArrayList<>();

        Set<String> allSymbols = new HashSet<>(currentHoldings.keySet());
        allSymbols.addAll(modelPortfolio.stream().map(PortfolioItemDTO::getSymbol).collect(Collectors.toSet()));

        Map<String, BigDecimal> marketPrices = new HashMap<>();
        BigDecimal currentNavValue = BigDecimal.ZERO;

        for (String sym : allSymbols) {
            BigDecimal price = getMarketPrice(sym);
            marketPrices.put(sym, price);

            long qty = currentHoldings.getOrDefault(sym, 0L);
            if (price.compareTo(BigDecimal.ZERO) > 0 && qty > 0) {
                currentNavValue = currentNavValue.add(price.multiply(BigDecimal.valueOf(qty)));
            }
        }

        BigDecimal totalTargetNAV;
        boolean isFirstRun = (quote.getActivationCount() == null || quote.getActivationCount() == 0);

        if (isFirstRun) {
            totalTargetNAV = quote.getInvestAmount();
        } else {
            BigDecimal addAmt = quote.getTopUpAmount() != null ? quote.getTopUpAmount() : BigDecimal.ZERO;
            totalTargetNAV = currentNavValue.add(addAmt);
        }

        log.info("QuoteID={} | FirstRun={} | CurrentNAV={} | TargetNAV={}", quote.getQuoteId(), isFirstRun, currentNavValue, totalTargetNAV);

        if (totalTargetNAV.compareTo(BigDecimal.ZERO) <= 0) return new CalculationResult(sells, buys);

        BigDecimal totalValidModelWeight = BigDecimal.ZERO;
        Map<String, BigDecimal> validModelWeights = new HashMap<>();

        for (PortfolioItemDTO item : modelPortfolio) {
            totalValidModelWeight = totalValidModelWeight.add(item.getWeight());
            validModelWeights.put(item.getSymbol(), item.getWeight());
        }

        for (String sym : allSymbols) {
            if (quote.getRestrictedStocks() != null && quote.getRestrictedStocks().contains(sym)) continue;

            BigDecimal price = marketPrices.getOrDefault(sym, BigDecimal.ZERO);
            if (price.compareTo(BigDecimal.ZERO) <= 0) continue;

            BigDecimal targetStockVal = BigDecimal.ZERO;

            if (validModelWeights.containsKey(sym) && totalValidModelWeight.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal normalizedWeight = validModelWeights.get(sym).divide(totalValidModelWeight, 6, RoundingMode.DOWN);
                targetStockVal = totalTargetNAV.multiply(normalizedWeight);
            }

            long targetQty = targetStockVal.divide(price, 0, RoundingMode.DOWN).longValue();
            long currentQty = currentHoldings.getOrDefault(sym, 0L);
            long delta = targetQty - currentQty;

            if (delta == 0) continue;

            // Lấy thông tin Trần/Sàn từ cache
            BigDecimal ceilPrice = null;
            BigDecimal floorPrice = null;
            try {
                Object rawInfo = stockInfoCache.getMarket(OrderType.STOCKINFO).get(sym);
                if (rawInfo instanceof StockInfo sInfo) {
                    ceilPrice = sInfo.getCeiling();
                    floorPrice = sInfo.getFloor();
                }
            } catch (Exception ignored) {
            }

            BigDecimal matchPrice = getMatchPrice(sym);
            if (matchPrice == null) matchPrice = price;
            BigDecimal tick = marketUtils.getTickSize(sym, matchPrice);

            // Chặn giá Trần / Sàn
            BigDecimal executionSellPrice = matchPrice.subtract(tick);
            if (floorPrice != null && executionSellPrice.compareTo(floorPrice) < 0) executionSellPrice = floorPrice;

            BigDecimal executionBuyPrice = matchPrice.add(tick);
            if (ceilPrice != null && executionBuyPrice.compareTo(ceilPrice) > 0) executionBuyPrice = ceilPrice;

            // Xử lý Lô Lẻ / Lô Chẵn
            long absDelta = Math.abs(delta);
            long evenQty = (absDelta / 100) * 100;
            long oddQty = absDelta % 100;

            if (delta < 0) { // BÁN
                if (evenQty > 0) {
                    sells.add(new OrderRequest(sym, evenQty, executionSellPrice, ORDER_SIDE_SELL));
                }
                if (quote.isOddLotAllow() && oddQty > 0) {
                    sells.add(new OrderRequest(sym, oddQty, executionSellPrice, ORDER_SIDE_SELL));
                }
            } else { // MUA
                if (evenQty > 0) {
                    buys.add(new OrderRequest(sym, evenQty, executionBuyPrice, ORDER_SIDE_BUY));
                }
                if (quote.isOddLotAllow() && oddQty > 0) {
                    buys.add(new OrderRequest(sym, oddQty, executionBuyPrice, ORDER_SIDE_BUY));
                }
            }
        }
        return new CalculationResult(sells, buys);
    }

    private void finishCycle(Quote quote) {
        long currentCount = quote.getActivationCount() == null ? 0 : quote.getActivationCount();
        quote.setActivationCount(currentCount + 1); // Đổi cờ kết thúc lần chạy đầu tiên
        quote.setSubStatus(null);
        quote.setNextProcessDate(null);

        LocalDate today = LocalDate.now(ZONE);

        if (ONCE.equalsIgnoreCase(quote.getInvestCycle())) {
            if (quote.isRecurringRestructure()) {
                log.info("Quote {} finished ONCE. Switching to Recurring Schedule.", quote.getQuoteId());
                String oldKey = genKeyCache(quote.getInvestCycle(), quote.getInvestDay(), quote.getOrderTime());
                orderCache.removeOrderMap(OrderType.PIP, oldKey, quote.getQuoteId());

                if (quote.getRestructureCycle() != null) {
                    quote.setInvestCycle(quote.getRestructureCycle());
                    quote.setInvestDay(quote.getRestructureDay());
                    quote.setOrderTime(quote.getRestructureTime());

                    LocalDate nextDate = calculateNextExpectedDate(quote, today);
                    quote.setExpectedNextDate(nextDate != null ? nextDate.toString() : null);
                    if (nextDate != null) {
                        quote.setNextProcessDate(LocalDateTime.of(nextDate, safeParseTime(quote.getOrderTime())).toString());
                    }

                    quote.setStatus(ORDER_STATUS_PENDING);
                    updateQuoteInDbAndCache(quote);
                } else {
                    quote.setStatus(ORDER_STATUS_ACTIVED);
                    updateQuoteInDbAndCache(quote);
                }
            } else {
                quote.setStatus(ORDER_STATUS_ACTIVED);
                quote.setExpectedNextDate(null);
                updateQuoteInDbAndCache(quote);
            }
        } else {
            // Lần chạy định kỳ: Tính toán NextProcessDate cho chu kỳ kế tiếp dựa vào orderTime
            LocalDate nextDate = calculateNextExpectedDate(quote, today);
            quote.setStatus(ORDER_STATUS_PENDING);
            quote.setExpectedNextDate(nextDate != null ? nextDate.toString() : null);

            LocalTime executionTime = safeParseTime(quote.getOrderTime());
            if (nextDate != null && executionTime != null) {
                quote.setNextProcessDate(LocalDateTime.of(nextDate, executionTime).toString());
            }
            updateQuoteInDbAndCache(quote);
        }
    }

    // =========================================================================================
    // 4. HELPERS & UTILS
    // =========================================================================================

    private boolean isContinuousMarket() {
        List<String> continuousSessionFlags = List.of(HOSE_CONTINUE_EX_CODE);
        String hsxStatus = sessionMap.get(EXCHANGE_HOSE);
        boolean isHSXOpen = hsxStatus != null && continuousSessionFlags.contains(hsxStatus);

        return DateTime.isWorkingDay(LocalDate.now(ZONE)) && isHSXOpen;
    }

    private void updateQuoteInDbAndCache(Quote quote) {
        String key = genKeyCache(quote.getInvestCycle(), quote.getInvestDay(), quote.getOrderTime());
        orderCache.putOrderMap(OrderType.PIP, key, quote);
        pipRepository.update(quote);
    }

    private Quote mapRequestToQuote(PipPlanRequestDetail detail) {
        return Quote.builder()
                .quoteId(generateQuoteid(10))
                .custodyCd(detail.getCustodyCd())
                .acctNo(detail.getAcctNo())
                .custId(detail.getCustId())
                .acctType(detail.getAcctType())
                .investAmount(detail.getInvestAmount())
                .topUpAmount(detail.getTopUpAmount())
                .portfolioId(detail.getPortfolioId())
                .restrictedStocks(detail.getRestrictedStocks())
                .oddLotAllow(detail.isOddLotAllow())
                .investCycle(detail.getInvestCycle())
                .investDay(detail.getInvestDay())
                .orderTime(detail.getOrderTime())
                .recurringRestructure(detail.isRecurringRestructure())
                .restructureCycle(detail.getRestructureCycle())
                .restructureDay(detail.getRestructureDay())
                .restructureTime(detail.getRestructureTime())
                .createDate(DateTime.getNowDateTime())
                .classcd(CommonConstants.ClassCD.PIP)
                .build();
    }

    private void updateQuoteFromRequest(Quote q, PipPlanRequestDetail detail) {
        if (detail.getInvestAmount() != null) q.setInvestAmount(detail.getInvestAmount());
        if (detail.getTopUpAmount() != null) q.setTopUpAmount(detail.getTopUpAmount());
        if (detail.getRestrictedStocks() != null) q.setRestrictedStocks(detail.getRestrictedStocks());
        q.setOddLotAllow(detail.isOddLotAllow());
        if (detail.getInvestCycle() != null) q.setInvestCycle(detail.getInvestCycle());
        if (detail.getInvestDay() != null) q.setInvestDay(detail.getInvestDay());
        if (detail.getOrderTime() != null) q.setOrderTime(detail.getOrderTime());

        q.setRecurringRestructure(detail.isRecurringRestructure());
        if (detail.getRestructureCycle() != null) q.setRestructureCycle(detail.getRestructureCycle());
        if (detail.getRestructureDay() != null) q.setRestructureDay(detail.getRestructureDay());
        if (detail.getRestructureTime() != null) q.setRestructureTime(detail.getRestructureTime());
    }

    private void sendSingleOrder(Quote parent, OrderRequest req) {
        Quote child = Quote.builder()
                .quoteId(parent.getQuoteId())
                .acctNo(parent.getAcctNo())
                .custodyCd(parent.getCustodyCd())
                .custId(parent.getCustId())
                .symbol(req.symbol)
                .side(req.side)
                .qtty(req.qty)
                .price(req.price)
                .priceType(CommonConstants.OrderSender.TYPE_LIMIT)
                .classcd(CommonConstants.ClassCD.PIP)
                .ipAddress(parent.getIpAddress())
                .deviceId(parent.getDeviceId())
                .otauthType(parent.getOtauthType())
                .deviceType(parent.getDeviceType())
                .restructureOrder(true)
                .build();
        try {
            orderQueue.addToQueue(child, CommonConstants.Action.PLACE_ORDER);
        } catch (Exception e) {
            log.error("Error pushing PIP order", e);
        }
    }

    private List<PortfolioItemDTO> getAndFilterPortfolio(Quote quote) {
        List<PortfolioItemDTO> items = new ArrayList<>();
        List<PortfolioDTO> userPs = userPortfolioRepository.getPortfoliosByAccount(quote.getCustodyCd(), quote.getAcctNo());
        Optional<PortfolioDTO> p = userPs.stream().filter(x -> x.getId().equals(quote.getPortfolioId())).findFirst();

        if (p.isPresent()) {
            items.addAll(p.get().getItems());
        } else {
            List<PortfolioDTO> sysPs = defaultPortfolioService.getDefaultPortfolios();
            Optional<PortfolioDTO> sysP = sysPs.stream().filter(x -> x.getId().equals(quote.getPortfolioId())).findFirst();
            sysP.ifPresent(portfolioDTO -> items.addAll(portfolioDTO.getItems()));
        }

        if (quote.getRestrictedStocks() != null && !quote.getRestrictedStocks().isEmpty()) {
            items.removeIf(i -> quote.getRestrictedStocks().contains(i.getSymbol()));
        }
        return items;
    }


    private boolean isActivePlanExistOnAccount(String acctNo, String excludeQuoteId) {
        if (acctNo == null) return false;
        try {
            List<Quote> existingPlans = pipRepository.findByAcctNos(Collections.singletonList(acctNo));
            if (existingPlans == null || existingPlans.isEmpty()) return false;

            for (Quote p : existingPlans) {
                if (excludeQuoteId != null && excludeQuoteId.equals(p.getQuoteId())) continue;

                if (ORDER_STATUS_PENDING.equalsIgnoreCase(p.getStatus()) ||
                        ORDER_STATUS_STOP.equalsIgnoreCase(p.getStatus())) {
                    return true;
                }
            }
        } catch (Exception e) {
            log.error("Check active plan exist on account failed", e);
        }
        return false;
    }

    private boolean isTimeToRunNow(Quote q, LocalTime now) {
        if (ONCE.equalsIgnoreCase(q.getInvestCycle())) return true;
        LocalTime orderTime = safeParseTime(q.getOrderTime());
        return orderTime != null && now.getHour() == orderTime.getHour() && now.getMinute() == orderTime.getMinute();
    }

    private boolean isScheduledForToday(Quote quote, LocalDate today) {
        LocalDate sched = computeScheduledDateForToday(quote, today);
        return sched != null && sched.isEqual(today);
    }

    private LocalDate computeScheduledDateForToday(Quote quote, LocalDate today) {
        String cycle = safeLower(quote.getInvestCycle());
        if (cycle == null) return null;
        switch (cycle) {
            case ONCE:
                LocalDate expected = safeParseDate(quote.getExpectedNextDate());
                return (expected != null && expected.isEqual(today)) ? today : null;
            case WEEKLY:
                DayOfWeek desired = parseWeekdayVNOrName(quote.getInvestDay());
                return (desired != null && today.getDayOfWeek() == desired) ? today : null;
            case MONTHLY:
                Integer day = safeInt(quote.getInvestDay());
                if (day == null || day < 1) return null;
                int d = Math.min(day, today.lengthOfMonth());
                return (today.getDayOfMonth() == d) ? today : null;
            default:
                return null;
        }
    }

    public LocalDate calculateNextExpectedDate(Quote quote, LocalDate fromDate) {
        String cycle = safeLower(quote.getInvestCycle());
        if (ONCE.equals(cycle)) return null;

        LocalDate nextDate = fromDate.plusDays(1);
        while (nextDate.isBefore(fromDate.plusYears(1))) {
            boolean isMatch = false;
            switch (cycle) {
                case WEEKLY:
                    if (nextDate.getDayOfWeek() == parseWeekdayVNOrName(quote.getInvestDay())) isMatch = true;
                    break;
                case MONTHLY:
                    Integer day = safeInt(quote.getInvestDay());
                    if (day != null && nextDate.getDayOfMonth() == Math.min(day, nextDate.lengthOfMonth()))
                        isMatch = true;
                    break;
            }
            if (isMatch && DateTime.isWorkingDay(nextDate)) return nextDate;
            nextDate = nextDate.plusDays(1);
        }
        return null;
    }

    private LocalDate chooseNextWorkingDayFallback(Quote quote, LocalDate today) {
        if (DateTime.systemDate != null && DateTime.systemDate.isAfter(today)) return DateTime.systemDate;
        return nextWorkingDay(today);
    }

    private LocalDate nextWorkingDay(LocalDate d) {
        LocalDate next = d.plusDays(1);
        while (!DateTime.isWorkingDay(next)) next = next.plusDays(1);
        return next;
    }

    private String safeLower(String s) {
        return (s == null) ? "" : s.trim().toLowerCase(Locale.ROOT);
    }

    private LocalTime safeParseTime(String hhmm) {
        try {
            return (hhmm == null || hhmm.isEmpty()) ? null : LocalTime.parse(hhmm, TIME_FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }

    private LocalDate safeParseDate(String iso) {
        try {
            return (iso == null || iso.isEmpty()) ? null : LocalDate.parse(iso);
        } catch (Exception e) {
            return null;
        }
    }

    private LocalDateTime parseDateTime(String dateStr, LocalDate defaultDate) {
        try {
            return LocalDateTime.parse(dateStr);
        } catch (Exception e) {
            try {
                return LocalDateTime.of(defaultDate, LocalTime.parse(dateStr));
            } catch (Exception ex) {
                return null;
            }
        }
    }

    private Integer safeInt(String s) {
        try {
            return (s == null) ? null : Integer.parseInt(s.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private DayOfWeek parseWeekdayVNOrName(String s) {
        if (s == null) return null;
        s = s.trim().toLowerCase();
        try {
            int i = Integer.parseInt(s);
            if (i >= 2 && i <= 8) return DayOfWeek.of(i == 8 ? 7 : i - 1);
        } catch (Exception e) {
        }
        if (s.contains("mon")) return DayOfWeek.MONDAY;
        if (s.contains("tue")) return DayOfWeek.TUESDAY;
        if (s.contains("wed")) return DayOfWeek.WEDNESDAY;
        if (s.contains("thu")) return DayOfWeek.THURSDAY;
        if (s.contains("fri")) return DayOfWeek.FRIDAY;
        if (s.contains("sat")) return DayOfWeek.SATURDAY;
        if (s.contains("sun")) return DayOfWeek.SUNDAY;
        return null;
    }

    private BigDecimal getMarketPrice(String symbol) {
        try {
            Object raw = stockInfoCache.getMarket(OrderType.STOCKINFO).get(symbol);
            if (raw instanceof StockInfo s) {
                if (s.getBidprice1() != null && s.getBidprice1().compareTo(BigDecimal.ZERO) > 0)
                    return s.getBidprice1();
                if (s.getReference() != null && s.getReference().compareTo(BigDecimal.ZERO) > 0)
                    return s.getReference();
            }
            Instrument instrument = LocalCache.instrumentMap.get(symbol);
            return (instrument != null) ? instrument.getPriceRF() : BigDecimal.ZERO;
        } catch (Exception e) {
            log.error("Error getting market price for " + symbol, e);
            return BigDecimal.ZERO;
        }
    }

    private BigDecimal getMatchPrice(String symbol) {
        try {
            Object raw = stockInfoCache.getMarket(OrderType.STOCKINFO).get(symbol);
            if (raw instanceof StockInfo s) return s.getCloseprice();
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    public static String generateQuoteid(int length) {
        StringBuilder sb = new StringBuilder(length);
        sb.append(DIGITS.charAt(RAND.nextInt(9) + 1));
        for (int i = 1; i < length; i++) sb.append(DIGITS.charAt(RAND.nextInt(10)));
        return sb.toString();
    }

    @Data
    @AllArgsConstructor
    @Builder
    private static class OrderRequest {
        String symbol;
        long qty;
        BigDecimal price;
        String side;
    }

    @Data
    @AllArgsConstructor
    private static class CalculationResult {
        List<OrderRequest> sellOrders;
        List<OrderRequest> buyOrders;
    }
}