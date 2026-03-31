package com.bsc.autotrade.modules.sip.service;

import com.bsc.autotrade.api.factory.EnityFactory;
import com.bsc.autotrade.api.model.RequestWrapper;
import com.bsc.autotrade.api.model.ResponseWrapper;
import com.bsc.autotrade.api.model.request.IRequestDetail;
import com.bsc.autotrade.api.model.request.sip.SipRequestDetail;
import com.bsc.autotrade.api.model.response.sip.SipResponseDetail;
import com.bsc.autotrade.api.service.ValidationService;
import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.constant.CommonConstants.ErrorMessages;
import com.bsc.autotrade.constant.Enum.OrderType;
import com.bsc.autotrade.data.CommonRepository;
import com.bsc.autotrade.infrastructure.cache.ICache;
import com.bsc.autotrade.infrastructure.cache.LocalCache;
import com.bsc.autotrade.listener.adapter.model.StockInfo;
import com.bsc.autotrade.model.Instrument;
import com.bsc.autotrade.model.Quote;
import com.bsc.autotrade.modules.execution.repository.OrderRepository;
import com.bsc.autotrade.modules.execution.sending.CancelOrderSending;
import com.bsc.autotrade.modules.execution.sending.NewOrderSending;
import com.bsc.autotrade.modules.sip.repository.SipPlanRepository;
import com.bsc.autotrade.thread.OrderQueue;
import com.bsc.autotrade.utility.DateTime;
import com.bsc.autotrade.utility.MarketUtils;
import com.hazelcast.map.IMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

import static com.bsc.autotrade.constant.CommonConstants.InvestCycle.*;
import static com.bsc.autotrade.constant.CommonConstants.ORDER_SIDE_BUY;
import static com.bsc.autotrade.constant.CommonConstants.OrderStatus.*;
import static com.bsc.autotrade.utility.DateTime.*;
import static com.bsc.autotrade.utility.GenerateData.genKeyCache;

@Service
@Slf4j
public class SipService {
    @Autowired
    EnityFactory enityFactory;
    private static final String DIGITS = "0123456789";
    private static final Random RAND = new Random();
    @Autowired
    private SipPlanRepository sipPlanRepository;

    @Autowired
    @Qualifier("orderCache")
    ICache orderCache;

    @Autowired
    @Qualifier("stockInfoCache")
    ICache stockInfoCache;

    @Autowired
    @Qualifier("oddLotStockInfoCache")
    ICache oddLotStockInfoCache;

    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    @Autowired
    ValidationService validationService;

    @Autowired
    CancelOrderSending cancelOrderSending;

    @Autowired
    CommonRepository commonRepository;

    @Autowired
    OrderRepository orderRepo;

    @Autowired
    MarketUtils marketUtils;

    @Autowired
    NewOrderSending newOrderSending;
    private static final int THREAD_POOL_SIZE = 50; // Specify the desired number of threads
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");


    @Autowired
    OrderQueue orderQueue;

    public ResponseWrapper process(RequestWrapper request) {
        log.info("process PipService: " + request.toString());

        ResponseWrapper response = null;
        SipRequestDetail detail = (SipRequestDetail) request.getDetail();
        String errorCode = "0";
        String action = detail.getAction();
        if (action.equalsIgnoreCase(CommonConstants.Action.PLACE_ORDER)) {
            // Create Quotes
            Quote quote = generateQuote(detail, action, request.getRequestId());
            quote.setStatus(CommonConstants.OrderStatus.ORDER_STATUS_PENDING);
            // Create Quotes
            log.info("Create new PipService with quoteId: " + quote.getQuoteId() + "|| Quote="
                    + quote.toString());
            // 1.Put to cache
            orderCache.putOrderMap(OrderType.SIP, genKeyCache(quote.getInvestCycle(), quote.getInvestDay(), quote.getOrderTime()), quote);
            // 2.persistent to DB
            sipPlanRepository.save(quote);
            if (errorCode.equalsIgnoreCase("0")) {
                response = enityFactory.successedResponseEnity(request.getMsgType());
                SipResponseDetail responseDetail = (SipResponseDetail) response.getDetail();
                responseDetail.setQuoteId(quote.getQuoteId());

            } else {
                enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.BAD_REQUEST, ErrorMessages.BAD_REQUEST, "");
                log.error("Error insert Autotrade order, quoteid: " + quote.getQuoteId() + ". DB issue, errorCode: "
                        + errorCode);

            }
        } else if (action.equalsIgnoreCase(CommonConstants.Action.AMEND_ORDER)) {
            Quote oldQuote = sipPlanRepository.findByQuoteId(detail.getQuoteId());
            if (oldQuote != null) {
                log.info("Amend Order PipService with quoteId: " + detail.getQuoteId()
                        + " || OldQuote= " + oldQuote.toString()
                        + " || New Quote= " + detail.toString());

                String oldCacheKey = genKeyCache(
                        oldQuote.getInvestCycle(),
                        oldQuote.getInvestDay(),
                        oldQuote.getOrderTime()
                );
                orderCache.removeOrderMap(OrderType.SIP, oldCacheKey, oldQuote.getQuoteId());

                // Cập nhật thông tin từ detail
                oldQuote.setSymbol(detail.getSymbol());
                oldQuote.setAcctNo(detail.getAcctNo());
                oldQuote.setCustodyCd(detail.getCustodyCd());
                oldQuote.setInvestAmount(detail.getInvestAmount());
                oldQuote.setOddLotAllow(detail.isOddLotAllow());
                oldQuote.setInvestCycle(detail.getInvestCycle() != null ? detail.getInvestCycle().toLowerCase() : null);
                oldQuote.setInvestDay(detail.getInvestDay() != null ? detail.getInvestDay().toLowerCase() : null);
                oldQuote.setOrderTime(detail.getOrderTime() != null ? normalizeTime(detail.getOrderTime()) : null);
                oldQuote.setNextProcessDate(null);
                oldQuote.setStatus(CommonConstants.OrderStatus.ORDER_STATUS_PENDING);
                oldQuote.setSubStatus(null);

                LocalDate nextDate = calculateNextExpectedDate(oldQuote, DateTime.systemDate);
                oldQuote.setExpectedNextDate(nextDate != null ? nextDate.toString() : null);

                // Cập nhật DB
                sipPlanRepository.updateByQuoteId(oldQuote);
                // Cập nhật lại cache
                String cacheKey = genKeyCache(oldQuote.getInvestCycle(), oldQuote.getInvestDay(), oldQuote.getOrderTime());
                orderCache.putOrderMap(OrderType.SIP, cacheKey, oldQuote);

                // Phản hồi OK
                response = enityFactory.successedResponseEnity(request.getMsgType());
                SipResponseDetail responseDetail = (SipResponseDetail) response.getDetail();
                responseDetail.setQuoteId(oldQuote.getQuoteId());
            } else {
                log.error("Cannot find AutoTrade with quoteid: " + detail.getQuoteId());
                response = enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.INVALID_ORDER, CommonConstants.ErrorMessages.INVALID_ORDER, "");
            }

        } else if (action.equalsIgnoreCase(CommonConstants.Action.STOP_ORDER)) {
            Quote quote = sipPlanRepository.findByQuoteId(detail.getQuoteId());
            if (quote != null) {
                log.info("Stop Order PipService with quoteId: " + detail.getQuoteId()
                        + " || Quote= " + quote.toString());
                // Cập nhật thông tin từ detail
                quote.setStatus(ORDER_STATUS_STOP);
                // Cập nhật DB
                sipPlanRepository.updateByQuoteId(quote);
                // Cập nhật lại cache
                String cacheKey = genKeyCache(quote.getInvestCycle(), quote.getInvestDay(), quote.getOrderTime());
                orderCache.putOrderMap(OrderType.SIP, cacheKey, quote);

                // Phản hồi OK
                response = enityFactory.successedResponseEnity(request.getMsgType());
                SipResponseDetail responseDetail = (SipResponseDetail) response.getDetail();
                responseDetail.setQuoteId(quote.getQuoteId());
            } else {
                log.error("Cannot find AutoTrade with quoteid: " + detail.getQuoteId());
                response = enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.INVALID_ORDER, CommonConstants.ErrorMessages.INVALID_ORDER, "");
            }
        } else if (action.equalsIgnoreCase(CommonConstants.Action.CONTINUE_ORDER)) {
            Quote quote = sipPlanRepository.findByQuoteId(detail.getQuoteId());
            if (quote != null) {
                if (CommonConstants.OrderStatus.ORDER_STATUS_ACTIVED.equalsIgnoreCase(quote.getStatus()) ||
                        CommonConstants.OrderStatus.ORDER_STATUS_CANCELED.equalsIgnoreCase(quote.getStatus())) {
                    return enityFactory.errorResponseEnity(
                            CommonConstants.ErrorCodes.INVALID_ORDER,
                            "Lệnh đã kết thúc hoặc đã hủy, không thể tiếp tục .",
                            ""
                    );
                }
                log.info("Continue Order PipService with quoteId: " + detail.getQuoteId()
                        + " || Quote= " + quote.toString());
                // Cập nhật thông tin từ detail
                quote.setStatus(ORDER_STATUS_PENDING);
                // Cập nhật DB
                sipPlanRepository.updateByQuoteId(quote);
                // Cập nhật lại cache
                String cacheKey = genKeyCache(quote.getInvestCycle(), quote.getInvestDay(), quote.getOrderTime());
                orderCache.putOrderMap(OrderType.SIP, cacheKey, quote);

                // Phản hồi OK
                response = enityFactory.successedResponseEnity(request.getMsgType());
                SipResponseDetail responseDetail = (SipResponseDetail) response.getDetail();
                responseDetail.setQuoteId(quote.getQuoteId());
            } else {
                log.error("Cannot find AutoTrade with quoteid: " + detail.getQuoteId());
                response = enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.INVALID_ORDER, CommonConstants.ErrorMessages.INVALID_ORDER, "");
            }
        }
        return response;
    }


    @Scheduled(cron = "${cron.autotrade.schedule.interval}")
    public void processOrdersScheduled() {
        try {
            final LocalDate today = LocalDate.now(ZONE);
            final LocalTime now = LocalTime.now(ZONE).withSecond(0).withNano(0);

            IMap<String, Map<String, Quote>> orderSchedule =
                    orderCache.getOrderMapByType(OrderType.SIP);
            if (orderSchedule == null || orderSchedule.isEmpty()) return;

            for (Map.Entry<String, Map<String, Quote>> entry : orderSchedule.entrySet()) {
                Map<String, Quote> quoteMap = entry.getValue();
                if (quoteMap == null || quoteMap.isEmpty()) continue;

                for (Quote quote : quoteMap.values()) {
                    if (quote == null) continue;
                    if (!CommonConstants.OrderStatus.ORDER_STATUS_PENDING
                            .equalsIgnoreCase(quote.getStatus())) {
                        continue;
                    }

                    if (!isTimeToRunNow(quote, now)) continue;

                    // 2) Nếu đang chờ bù sang ngày làm việc kế tiếp
                    if (WAIT_NEXT_DAY.equalsIgnoreCase(quote.getSubStatus())) {
                        LocalDate nextProcessDate = safeParseDate(quote.getNextProcessDate());
                        if (nextProcessDate != null && today.isEqual(nextProcessDate)) {
                            processQuote(quote);
                            // clear trạng thái chờ bù
                            quote.setSubStatus(null);
                            quote.setNextProcessDate(null);
                            sipPlanRepository.updateByQuoteId(quote);
                        }
                        continue;
                    }

                    // 3) Hôm nay có khớp lịch KH (bỏ qua working day)?
                    LocalDate scheduledDate = computeScheduledDateForToday(quote, today);
                    boolean scheduleMatchesToday = scheduledDate != null && scheduledDate.isEqual(today);
                    if (!scheduleMatchesToday) continue;

                    // 4) Nếu là ngày làm việc → gửi; nếu không → chờ bù sang systemDate
                    if (isWorkingDay(today)) {
                        processQuote(quote);
                    } else {
                        LocalDate nextWD = chooseNextWorkingDayFallback(quote, today);
                        quote.setSubStatus(WAIT_NEXT_DAY);
                        quote.setNextProcessDate(nextWD.toString());
                        sipPlanRepository.updateByQuoteId(quote);
                    }
                }
            }
        } catch (Exception e) {
            log.error("ERROR processOrdersScheduled: ", e);
        }
    }

    private boolean isTimeToRunNow(Quote q, LocalTime now) {
        LocalTime orderTime = safeParseTime(q.getOrderTime());
        return orderTime != null && now.equals(orderTime);
    }


    private LocalDate computeScheduledDateForToday(Quote quote, LocalDate today) {
        String cycle = safeLower(quote.getInvestCycle());
        if (cycle == null) return null;

        switch (cycle) {
            case DAILY:
                return today;

            case WEEKLY: {
                DayOfWeek desired = parseWeekdayVNOrName(quote.getInvestDay());
                if (desired == null) return null;
                return (today.getDayOfWeek() == desired) ? today : null;
            }

            case MONTHLY: {
                Integer day = safeInt(quote.getInvestDay());
                if (day == null || day < 1) return null;
                int length = today.lengthOfMonth();
                int d = Math.min(day, length);
                return (today.getDayOfMonth() == d) ? today : null;
            }

            default:
                return null;
        }
    }


    private LocalDate chooseNextWorkingDayFallback(Quote quote, LocalDate today) {
        if (systemDate != null) return systemDate;
        return nextWorkingDay(today);
    }

    private LocalDate nextWorkingDay(LocalDate date) {
        LocalDate d = date.plusDays(1);
        while (!isWorkingDay(d)) d = d.plusDays(1);
        return d;
    }

    private LocalTime safeParseTime(String hhmm) {
        try {
            if (hhmm == null || hhmm.isEmpty()) return null;
            return LocalTime.parse(hhmm, TIME_FORMATTER);
        } catch (Exception e) {
            log.warn("Invalid orderTime '{}'", hhmm);
            return null;
        }
    }

    private LocalDate safeParseDate(String iso) {
        try {
            if (iso == null || iso.isEmpty()) return null;
            return LocalDate.parse(iso);
        } catch (Exception e) {
            log.warn("Invalid nextProcessDate '{}'", iso);
            return null;
        }
    }

    private String safeLower(String s) {
        return (s == null) ? null : s.trim().toLowerCase(Locale.ROOT);
    }

    private Integer safeInt(String s) {
        try {
            if (s == null) return null;
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private DayOfWeek parseWeekdayVNOrName(String investDay) {
        if (investDay == null) return null;
        String s = investDay.trim().toLowerCase(Locale.ROOT);

        Integer vn = safeInt(s);
        if (vn != null) {
            switch (vn) {
                case 2:
                    return DayOfWeek.MONDAY;
                case 3:
                    return DayOfWeek.TUESDAY;
                case 4:
                    return DayOfWeek.WEDNESDAY;
                case 5:
                    return DayOfWeek.THURSDAY;
                case 6:
                    return DayOfWeek.FRIDAY;
                case 7:
                    return DayOfWeek.SATURDAY;
                case 8:
                    return DayOfWeek.SUNDAY;
            }
            return null;
        }

        // Hỗ trợ tên
        switch (s) {
            case "mon":
            case "monday":
                return DayOfWeek.MONDAY;
            case "tue":
            case "tuesday":
                return DayOfWeek.TUESDAY;
            case "wed":
            case "wednesday":
                return DayOfWeek.WEDNESDAY;
            case "thu":
            case "thursday":
                return DayOfWeek.THURSDAY;
            case "fri":
            case "friday":
                return DayOfWeek.FRIDAY;
            case "sat":
            case "saturday":
                return DayOfWeek.SATURDAY;
            case "sun":
            case "sunday":
                return DayOfWeek.SUNDAY;
            default:
                return null;
        }
    }


    private void processQuote(Quote quote) {

        BigDecimal activePrice = getMatchPrice(quote.getSymbol());
        if (activePrice == null || activePrice.compareTo(BigDecimal.ZERO) <= 0) {
            activePrice = getMarketPrice(quote.getSymbol());
        }

        if (activePrice == null || activePrice.signum() <= 0) {
            String errorString = "Active price is invalid for symbol=" + quote.getSymbol();
            orderRepo.updateSubOrderStatus(
                    quote.getQuoteId(),
                    CommonConstants.OrderStatus.ORDER_STATUS_REJECT,
                    quote.getClasscd(),
                    CommonConstants.ErrorCodes.OUT_OF_FLCE_BOUNDARY_PRICE,
                    errorString
            );
            return;
        }

        BigDecimal buyPrice = activePrice.add(marketUtils.getTickSize(quote.getSymbol(),activePrice));

        long totalQty = quote.getInvestAmount()
                .divide(buyPrice, 0, RoundingMode.DOWN)
                .longValue();

        final long lotSize = marketUtils.getLotSize(quote.getSymbol());
        long fullLots = (totalQty / lotSize) * lotSize;
        long oddLotQty = totalQty - fullLots;

        if (!quote.isOddLotAllow() && totalQty < lotSize) {
            String errorString = String.format(
                    "Invested amount is not enough to buy %d shares (active price: %s, calculated quantity: %d)",
                    lotSize, buyPrice, totalQty
            );
            orderRepo.updateSubOrderStatus(
                    quote.getQuoteId(),
                    CommonConstants.OrderStatus.ORDER_STATUS_REJECT,
                    quote.getClasscd(),
                    CommonConstants.ErrorCodes.INVALID_LOT_QTTY,
                    errorString
            );
            return;
        }

        if (fullLots <= 0 && (!quote.isOddLotAllow() || oddLotQty <= 0)) {
            String errorString = "Calculated quantity is zero. totalQty=" + totalQty;
            orderRepo.updateSubOrderStatus(
                    quote.getQuoteId(),
                    CommonConstants.OrderStatus.ORDER_STATUS_REJECT,
                    quote.getClasscd(),
                    CommonConstants.ErrorCodes.INVALID_LOT_QTTY,
                    errorString
            );
            return;
        }

        // Dùng cùng một giá cho cả lô chẵn và lô lẻ
        quote.setActivePrice(buyPrice);
        quote.setPrice(buyPrice);
        quote.setPriceType(CommonConstants.OrderSender.TYPE_LIMIT);

        long currentCount = (quote.getActivationCount() == null) ? 0L : quote.getActivationCount();
        long nextCount = currentCount + 1;
        quote.setActivationCount(nextCount);
        LocalDate nextExpected = calculateNextExpectedDate(quote, DateTime.systemDate);
        String nextExpectedStr = nextExpected != null ? nextExpected.toString() : null;
        quote.setExpectedNextDate(nextExpectedStr);
        try {
            sipPlanRepository.updateExecutionTracking(quote.getQuoteId(), nextCount, nextExpectedStr);
            log.debug("Updated campaign tracking: quoteId={}, count={}, nextDate={}",
                    quote.getQuoteId(), nextCount, nextExpectedStr);
        } catch (Exception e) {
            log.error("Failed to update execution tracking for quote: " + quote.getQuoteId(), e);
        }

        if (fullLots > 0) {
            quote.setQtty(fullLots);
            quote.setSide(ORDER_SIDE_BUY);
            activeOrder(quote);
        }

        if (!quote.isOddLotAllow()) {
            if (oddLotQty > 0) {
                log.debug("Odd lot not allowed. Dropping oddQty={} for quoteId={}", oddLotQty, quote.getQuoteId());
            }
            return;
        }

        if (oddLotQty > 0) {
            quote.setQtty(oddLotQty);
            quote.setSide(ORDER_SIDE_BUY);
            activeOrder(quote);
        }
    }


    private void activeOrder(Quote quote) {
        log.info("Active Order========quoteid:" + quote.getQuoteId() + "| qtty:" + quote.getQtty() + "| price:" + quote.getPrice());
        try {
            Quote newQuote = (Quote) quote.clone();
            orderQueue.addToQueue(newQuote, com.bsc.autotrade.constant.CommonConstants.Action.PLACE_ORDER);
        } catch (Exception e) {
            log.error("Error when active AutoTradeOrder========quoteid:" + quote.getQuoteId() + "," + e);
        }


    }

    public boolean isValidTimeFormat(String timeStr) {
        try {
            LocalTime.parse(timeStr, DateTimeFormatter.ofPattern("HH:mm"));
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public Quote generateQuote(IRequestDetail request, String quoteId, String requestId) {
        try {
            SipRequestDetail sipRequestDetail = (SipRequestDetail) request;
            String quoteid = generateQuoteid(10);
            Quote quote = Quote.builder()
                    .quoteId(quoteid)
                    .classcd(com.bsc.autotrade.constant.CommonConstants.ClassCD.SIP)
                    .custodyCd(sipRequestDetail.getCustodyCd())
                    .acctNo(sipRequestDetail.getAcctNo())
                    .custId(sipRequestDetail.getCustId())
                    .acctType(sipRequestDetail.getAcctType())
                    .symbol(sipRequestDetail.getSymbol())
                    .investAmount(sipRequestDetail.getInvestAmount())
                    .oddLotAllow(sipRequestDetail.isOddLotAllow())
                    .investCycle(sipRequestDetail.getInvestCycle() != null ? sipRequestDetail.getInvestCycle().toLowerCase() : null)
                    .investDay(sipRequestDetail.getInvestDay() != null ? sipRequestDetail.getInvestDay().toLowerCase() : null)
                    .orderTime(sipRequestDetail.getOrderTime() != null ? normalizeTime(sipRequestDetail.getOrderTime()) : null)
                    .createDate(sipRequestDetail.getCreateDate())
                    .ipAddress(sipRequestDetail.getIpAddress())
                    .otauthType(sipRequestDetail.getOtauthType())
                    .deviceType(sipRequestDetail.getDeviceType())
                    .deviceId(sipRequestDetail.getDeviceId())
                    .build();
            LocalDate nextDate = calculateNextExpectedDate(quote, DateTime.systemDate);
            quote.setExpectedNextDate(nextDate != null ? nextDate.toString() : null);
            return quote;
        } catch (Exception e) {
            log.error("Error generateQuote", e);
            return null;
        }
    }

    public static String generateQuoteid(int length) {
        if (length <= 0) throw new IllegalArgumentException("Length must be > 0");
        StringBuilder sb = new StringBuilder(length);
        sb.append(DIGITS.charAt(RAND.nextInt(9) + 1));
        for (int i = 1; i < length; i++) {
            sb.append(DIGITS.charAt(RAND.nextInt(10)));
        }
        return sb.toString();
    }

    public LocalDate calculateNextExpectedDate(Quote quote, LocalDate fromDate) {
        String cycle = quote.getInvestCycle() != null ? quote.getInvestCycle().toLowerCase() : "";
        LocalDate nextDate = fromDate.plusDays(1); // Luôn tính từ ngày mai

        while (nextDate.isBefore(fromDate.plusYears(1))) { // Giới hạn tìm kiếm 1 năm
            boolean isMatchCycle = false;
            switch (cycle) {
                case DAILY:
                    isMatchCycle = true;
                    break;
                case WEEKLY:
                    if (nextDate.getDayOfWeek() == parseWeekdayVNOrName(quote.getInvestDay())) isMatchCycle = true;
                    break;
                case MONTHLY:
                    int day = safeInt(quote.getInvestDay());
                    if (nextDate.getDayOfMonth() == Math.min(day, nextDate.lengthOfMonth())) isMatchCycle = true;
                    break;
            }

            if (isMatchCycle && isWorkingDay(nextDate)) {
                return nextDate;
            }
            nextDate = nextDate.plusDays(1);
        }
        return null;
    }

    private BigDecimal getMarketPrice(String symbol) {
        try {
            Object raw = stockInfoCache.getMarket(OrderType.STOCKINFO).get(symbol);
            if (raw instanceof StockInfo s) {
                if (s.getBidprice1() != null && s.getBidprice1().compareTo(BigDecimal.ZERO) > 0) return s.getBidprice1();
                if (s.getReference() != null && s.getReference().compareTo(BigDecimal.ZERO) > 0) return s.getReference();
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
}
