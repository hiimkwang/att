package com.bsc.autotrade.data;


import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.data.mapper.MarketRowMapper;
import com.bsc.autotrade.data.model.MarketInfo;
import com.bsc.autotrade.infrastructure.cache.LocalCache;
import com.bsc.autotrade.data.model.Market;
import com.bsc.autotrade.infrastructure.integration.CallApiInternalService;
import com.bsc.autotrade.model.Instrument;
import com.bsc.autotrade.model.TickSize;
import com.bsc.autotrade.utility.DataConvert;
import com.bsc.autotrade.utility.DateTime;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static com.bsc.autotrade.infrastructure.cache.LocalCache.sessionMap;
import static com.bsc.autotrade.utility.DateTime.parseDateWithFallback;

@Repository
@Slf4j
public class CommonRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private SimpleJdbcCall getSymbolPriceSimpleJdbcCall;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    CallApiInternalService callApiInternalService;

    @Autowired
    private NamedParameterJdbcTemplate namedJdbcTemplate;

    private static Logger logOther = LoggerFactory.getLogger("other-log");

    public void InitCommonData() {
        initDataFromSysvar();
        initMarketInfo();
        initRateCache();
        initTickSize();
        initMaxQtty();
    }

    // SELECT * FROM SYSVAR WHERE GRNAME = 'ENGINE' AND VARNAME = ?"
    private void initDataFromSysvar() {
        try {
            // Gọi API nội bộ
            String json = callApiInternalService.process("/api/accounts/GetCurrdate", "GET", null, null);

            if (json == null || json.isBlank()) {
                log.error("GetCurrdate API trả về rỗng.");
                return;
            }

            // Parse JSON: { "d": [ { "cfgvalue": "09/10/2025" } ] }
            JsonNode root = objectMapper.readTree(json);
            JsonNode dNode = root.path("d");

            String currentDateStr = null;
            if (dNode.isArray() && dNode.size() > 0) {
                JsonNode first = dNode.get(0);
                // chấp nhận cả cfgvalue/CFGVALUE
                JsonNode cfgNode = first.has("cfgvalue") ? first.get("cfgvalue")
                        : first.has("CFGVALUE") ? first.get("CFGVALUE") : null;
                if (cfgNode != null && !cfgNode.isNull()) {
                    currentDateStr = cfgNode.asText(null);
                }
            }
            if (currentDateStr == null || currentDateStr.isBlank()) {
                log.error("Không tìm thấy trường cfgvalue trong response GetCurrdate: {}", json);
                return;
            }
            currentDateStr = currentDateStr.trim();

            // Parse ngày theo format hệ thống; fallback "dd/MM/yyyy"
            LocalDate systemDate = parseDateWithFallback(currentDateStr);

            log.info("Get current date from API: {}", currentDateStr);
            DateTime.setSystemDate(systemDate);

        } catch (Exception ex) {
            log.error("Get engine config Current Date via API failed: {}", ex.getMessage(), ex);
        }
    }

    // CSPKS_CONDITION_ORDER.sp_get_symbol_price
    public void initRateCache() {
        try {
            final String json = callApiInternalService.process("/api/accounts/GetSp_get_symbol_price", "GET", null, null);
            if (json == null || json.isBlank()) {
                log.error("GetSp_get_symbol_price API trả về rỗng.");
                return;
            }

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(json);
            JsonNode arr = root.path("d");
            if (!arr.isArray()) {
                log.error("Response không đúng định dạng mảng 'd': {}", json);
                return;
            }

            for (JsonNode rs : arr) {
                String symbol = rs.path("symbol").asText(null);
                String exchange = rs.path("exchange").asText(null);
                String board = rs.path("board").asText(null);
                String halt = rs.path("halt").asText(null);

                if (symbol == null || exchange == null || board == null) {
                    log.warn("Bỏ qua bản ghi thiếu field bắt buộc: {}", rs.toString());
                    continue;
                }

                BigDecimal priceRF, priceCE, priceFL;
                try {
                    priceRF = new BigDecimal(rs.path("price_rf").asText());
                    priceCE = new BigDecimal(rs.path("price_ce").asText());
                    priceFL = new BigDecimal(rs.path("price_fl").asText());
                } catch (NumberFormatException e) {
                    log.warn("Không parse được giá cho symbol {}: rf={}, ce={}, fl={}",
                            symbol, rs.path("price_rf").asText(), rs.path("price_ce").asText(), rs.path("price_fl").asText());
                    continue;
                }

                exchange = DataConvert.convertExchange(exchange);
                board = DataConvert.convertBoard(board);

                Market market = new Market();
                market.setSymbol(symbol);
                market.setPriceRF(priceRF);
                market.setDate(new java.util.Date());

                Instrument obj = LocalCache.instrumentMap.get(symbol);
                if (obj == null) {
                    obj = new Instrument();
                    obj.setSymbol(symbol);
                    obj.setExchange(exchange);
                    obj.setBoard(board);
                    obj.setPriceCE(priceCE);
                    obj.setPriceRF(priceRF);
                    obj.setPriceFL(priceFL);
                    obj.setHalt(halt);
                    LocalCache.instrumentMap.put(symbol, obj);
                    logOther.info("Add instrument to map: " + obj.toString());
                } else {
                    obj.setSymbol(symbol);
                    obj.setExchange(exchange);
                    obj.setBoard(board);
                    obj.setPriceCE(priceCE);
                    obj.setPriceRF(priceRF);
                    obj.setPriceFL(priceFL);
                    obj.setHalt(halt);
                    logOther.warn("Instrument already exist on cache");
                }
            }
        } catch (Exception e) {
            log.error("Cannot get or parsing instrument data: " + e.getMessage(), e);
        }
    }


    // SELECT EXCHANGE,SESSIONEX FROM MARKETINFO
	private void initMarketInfo() {
		final String query = "SELECT EXCHANGE, SESSIONEX FROM MARKET_INFO";
		List<MarketInfo> marketInfors = jdbcTemplate.query(query, new MarketRowMapper());
		for (MarketInfo marketInfo : marketInfors) {
            sessionMap.put(marketInfo.getExchange(),marketInfo.getSessionex());
		}
        log.info("Get current session from DB ===> {}", sessionMap.keySet());

	}

    // CSPKS_CONDITION_ORDER.sp_get_ticksize
    private void initTickSize() {
        try {
            final String json = callApiInternalService.process("/api/accounts/GetTickSize", "GET", null, null);
            if (json == null || json.isBlank()) {
                log.error("GetTickSize API trả về rỗng.");
                return;
            }

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(json);
            JsonNode arr = root.path("d");

            if (!arr.isArray()) {
                log.error("GetTickSize response không đúng định dạng mảng 'd': {}", json);
                return;
            }

            log.info("Get TickSize from API");

            for (com.fasterxml.jackson.databind.JsonNode item : arr) {
                String refcodeRaw = item.path("refcode").asText(null);
                if (refcodeRaw == null) {
                    log.warn("Bỏ qua phần tử thiếu 'refcode': {}", item.toString());
                    continue;
                }

                TickSize tickSize = new TickSize();

                BigDecimal tickBd;
                try {
                    tickBd = new java.math.BigDecimal(item.path("ticksize").asText());
                } catch (NumberFormatException e) {
                    log.warn("Không parse được 'ticksize' cho refcode={}, raw={}", refcodeRaw, item.path("ticksize").asText());
                    continue;
                }
                tickSize.setTickSize(tickBd.longValue());

                BigDecimal fromPriceBd, toPriceBd;
                try {
                    fromPriceBd = new java.math.BigDecimal(item.path("fromprice").asText());
                    toPriceBd = new java.math.BigDecimal(item.path("toprice").asText());
                } catch (NumberFormatException e) {
                    log.warn("Không parse được khoảng giá cho refcode={}, from={}, to={}",
                            refcodeRaw, item.path("fromprice").asText(), item.path("toprice").asText());
                    continue;
                }

                tickSize.setRefcode(refcodeRaw);
                tickSize.setFromPrice(fromPriceBd);
                tickSize.setToPrice(toPriceBd);

                log.info(tickSize.toString());

                if (refcodeRaw.length() >= 5) {
                    String refcodeKey = refcodeRaw.substring(4);
                    LocalCache.ticksizeMap.put(refcodeKey, tickSize);
                } else {
                    log.warn("REFCODE quá ngắn để substring(4): {}", refcodeRaw);
                }
            }
        } catch (Exception ex) {
            log.error("Get TickSize via API failed: {}", ex.getMessage(), ex);
        }
    }

    private void initMaxQtty() {
        try {
            final String json = callApiInternalService.process("/api/accounts/GetMaxQuantityByBoard", "GET", null, null);
            if (json == null || json.isBlank()) {
                log.error("GetMaxQuantityByBoard API trả về rỗng.");
                return;
            }

            // Parse JSON: {"d":[{"refcode":"HSX.STO","refnval":500000.0}, ...]}
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            com.fasterxml.jackson.databind.JsonNode root = mapper.readTree(json);
            com.fasterxml.jackson.databind.JsonNode arr = root.path("d");

            if (!arr.isArray()) {
                log.error("GetMaxQuantityByBoard response không đúng định dạng mảng 'd': {}", json);
                return;
            }

            log.info("Get MaxQtty from API via GetMaxQuantityByBoard: {}", arr.toString());

            for (com.fasterxml.jackson.databind.JsonNode item : arr) {
                String refcodeRaw = item.path("refcode").asText(null);
                if (refcodeRaw != null) {
                    if (refcodeRaw.length() >= 5) {
                        String refcode = refcodeRaw.substring(4);
                        Long refnval;
                        try {
                            refnval = new java.math.BigDecimal(item.path("refnval").asText("0")).longValue();
                        } catch (NumberFormatException e) {
                            log.warn("Không parse được 'refnval' cho refcode={}, raw={}", refcodeRaw, item.path("refnval").asText());
                            continue;
                        }

                        LocalCache.maxQttyMap.put(refcode, refnval);
                        log.info("MaxQtty{REFCODE=" + refcodeRaw + ", REFNVAL=" + refnval + "}");
                    } else {
                        log.warn("REFCODE quá ngắn để substring(4): {}", refcodeRaw);
                    }
                }
            }
        } catch (Exception ex) {
            log.error("Get MaxQtty via API failed: {}", ex.getMessage(), ex);
        }
    }


    public String GetSequence() {
        try {
            final String getNextSequenceQuery = "SELECT AUTO_TRADE_SEQ.NEXTVAL seq FROM DUAL";
            return namedJdbcTemplate.queryForObject(getNextSequenceQuery, new MapSqlParameterSource(), String.class);
        } catch (Exception ex) {
            log.error("Get next sequence failed: " + ex.getMessage(), ex);
            return null;
        }
    }


}