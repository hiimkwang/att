package com.bsc.autotrade.modules.pip.repository;

import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.constant.Enum.OrderType;
import com.bsc.autotrade.infrastructure.cache.ICache;
import com.bsc.autotrade.model.Quote;
import com.bsc.autotrade.utility.DateTime;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.WeekFields;
import java.util.*;

import static com.bsc.autotrade.utility.DateTime.normalizeTime;

@Repository
@Slf4j
public class PipPlanRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    @Qualifier("orderCache")
    ICache orderCache;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${days.back.orderhist:30}")
    private int daysBack;

    // =================================================================================
    // 1. INSERT & UPDATE
    // =================================================================================

    public void save(Quote plan) {
        String sql = """
            INSERT INTO PIP (
                QUOTEID, CUSTODYCD, ACCTNO, CUSTID, ACCTTYPE, 
                INVESTAMOUNT, TOPUPAMOUNT, 
                PORTFOLIOID, RESTRICTEDSTOCKS, ODDLOTALLOW, 
                INVESTCYCLE, INVESTDAY, ORDERTIME, 
                RECURRINGRESTRUCTURE, RESTRUCTURECYCLE, RESTRUCTUREDAY, RESTRUCTURETIME,
                CREATEDATE, ORDERSTARTDATE, IPADDRESS, OTAUTHTYPE, DEVICETYPE, DEVICEID, 
                STATUS, ACTIVATIONCOUNT, EXPECTEDNEXTDATE, NEXTPROCESSDATE, CLASSCD
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?, ?)
        """;

        String jsonRestricted = convertListToJson(plan.getRestrictedStocks());

        jdbcTemplate.update(sql,
                plan.getQuoteId(), plan.getCustodyCd(), plan.getAcctNo(), plan.getCustId(), plan.getAcctType(),
                plan.getInvestAmount(), plan.getTopUpAmount(),
                plan.getPortfolioId(), jsonRestricted, boolToYN(plan.isOddLotAllow()),
                plan.getInvestCycle(), plan.getInvestDay(), plan.getOrderTime(),

                boolToYN(plan.isRecurringRestructure()),
                plan.getRestructureCycle(),
                plan.getRestructureDay(),
                plan.getRestructureTime(),

                plan.getCreateDate(), plan.getOrderStartDate(), plan.getIpAddress(), plan.getOtauthType(),
                plan.getDeviceType(), plan.getDeviceId(),
                plan.getStatus(),
                plan.getExpectedNextDate(),
                plan.getNextProcessDate(),
                plan.getClasscd()
        );
    }

    public void update(Quote plan) {
        String sql = """
            UPDATE PIP SET
                INVESTAMOUNT = ?, TOPUPAMOUNT = ?, 
                RESTRICTEDSTOCKS = ?, ODDLOTALLOW = ?, 
                INVESTCYCLE = ?, INVESTDAY = ?, ORDERTIME = ?, 
                RECURRINGRESTRUCTURE = ?, RESTRUCTURECYCLE = ?, RESTRUCTUREDAY = ?, RESTRUCTURETIME = ?,
                STATUS = ?, SUBSTATUS = ?, ACTIVATIONCOUNT = ?, 
                EXPECTEDNEXTDATE = ?, NEXTPROCESSDATE = ?, ORDERSTARTDATE = ?,
                ERRCODE = ?, ERRMSG = ?, LASTCHANGE = SYSDATE
            WHERE QUOTEID = ?
        """;

        String jsonRestricted = convertListToJson(plan.getRestrictedStocks());

        jdbcTemplate.update(sql,
                plan.getInvestAmount(), plan.getTopUpAmount(),
                jsonRestricted, boolToYN(plan.isOddLotAllow()),
                plan.getInvestCycle(), plan.getInvestDay(), plan.getOrderTime(),

                boolToYN(plan.isRecurringRestructure()),
                plan.getRestructureCycle(),
                plan.getRestructureDay(),
                plan.getRestructureTime(),

                plan.getStatus(), plan.getSubStatus(), plan.getActivationCount(),
                plan.getExpectedNextDate(), plan.getNextProcessDate(), plan.getOrderStartDate(),
                plan.getErrCode(), plan.getErrMsg(),
                plan.getQuoteId()
        );
    }

    public void updateExecutionTracking(String quoteId, Long activationCount, String expectedNextDate) {
        String sql = """
                UPDATE PIP 
                SET ACTIVATIONCOUNT = ?, 
                    EXPECTEDNEXTDATE = ?, 
                    LASTCHANGE = SYSDATE 
                WHERE QUOTEID = ?
                """;
        jdbcTemplate.update(sql, activationCount, expectedNextDate, quoteId);
    }

    // =================================================================================
    // 2. INIT DATA & QUERY
    // =================================================================================

    public void initData() {
        log.info("Init PIP Autotrade order from DB");
        List<Quote> plans = findAll();
        Map<String, Map<String, Quote>> scheduleMap = new HashMap<>();

        for (Quote plan : plans) {
            try {
                if (!CommonConstants.OrderStatus.ORDER_STATUS_PENDING.equalsIgnoreCase(plan.getStatus())) {
                    continue;
                }

                String rawTime = plan.getOrderTime();
                if (rawTime == null || rawTime.trim().isEmpty()) {
                    continue;
                }

                String time = normalizeTime(rawTime);
                if (time == null || time.isEmpty()) continue;

                String cycle = plan.getInvestCycle() == null ? "" : plan.getInvestCycle().toLowerCase();
                String key = "";

                if ("daily".equalsIgnoreCase(cycle)) {
                    key = "daily__" + time;
                } else if ("weekly".equalsIgnoreCase(cycle)) {
                    String dayOfWeek = plan.getInvestDay() == null ? "" : plan.getInvestDay().toLowerCase();
                    key = "weekly_" + dayOfWeek + "_" + time;
                } else if ("monthly".equalsIgnoreCase(cycle)) {
                    key = "monthly_" + plan.getInvestDay() + "_" + time;
                } else if ("once".equalsIgnoreCase(cycle)) {
                    key = "once__" + time;
                }

                if (!key.isEmpty()) {
                    scheduleMap.computeIfAbsent(key, k -> new HashMap<>()).put(plan.getQuoteId(), plan);
                }

            } catch (Exception e) {
                log.error("Error initData for PlanID: " + plan.getQuoteId(), e);
            }
        }

        orderCache.putAllOrderMapByTime(OrderType.PIP, scheduleMap);
        long loadedCount = scheduleMap.values().stream().mapToLong(Map::size).sum();
        log.info("Init PIP Done. Loaded {} active plans.", loadedCount);
    }

    // =================================================================================
    // 3. LOGIC CWD PROCESS
    // =================================================================================

    public void processUpdateDataAffterCwd() {
        LocalDate systemDate = DateTime.systemDate;
        if (systemDate == null) {
            systemDate = LocalDate.now();
        }
        LocalDate prevWorkDate = LocalDate.now();

        if (isNewDay(systemDate, prevWorkDate)) resetCycle("daily");
        if (isNewWeek(systemDate, prevWorkDate)) resetCycle("weekly");
        if (isNewMonth(systemDate, prevWorkDate)) resetCycle("monthly");

        log.info("PIP CWD Process: Recalculating expected dates. SysDate: {}", systemDate);

        List<Quote> allQuotes = findAll();
        for (Quote quote : allQuotes) {
            if (CommonConstants.OrderStatus.ORDER_STATUS_PENDING.equalsIgnoreCase(quote.getStatus())) {

                if (quote.getActivationCount() != null && quote.getActivationCount() == 0) {
                    // [TRƯỜNG HỢP 1] Lệnh chờ chạy tái cơ cấu lần đầu
                    LocalDate oldExpected = null;
                    try {
                        if (quote.getExpectedNextDate() != null) {
                            oldExpected = LocalDate.parse(quote.getExpectedNextDate());
                        }
                    } catch (Exception ignored) {}

                    if (oldExpected != null && oldExpected.isBefore(systemDate)) {
                        jdbcTemplate.update("UPDATE PIP SET EXPECTEDNEXTDATE = ? WHERE QUOTEID = ?",
                                systemDate.toString(), quote.getQuoteId());
                    }
                } else {
                    // [TRƯỜNG HỢP 2] Lệnh định kỳ (Đã chạy tái cơ cấu lần đầu xong)
                    if ("once".equalsIgnoreCase(quote.getInvestCycle())) {
                        continue;
                    }

                    LocalDate calculatedDate = calculateNextActivationDateInternal(quote, systemDate);
                    if (calculatedDate != null && quote.getOrderTime() != null && !quote.getOrderTime().isBlank()) {
                        try {
                            java.time.LocalTime executeTime = java.time.LocalTime.parse(quote.getOrderTime(), java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
                            String newNextProcessDate = java.time.LocalDateTime.of(calculatedDate, executeTime).toString();

                            jdbcTemplate.update("UPDATE PIP SET EXPECTEDNEXTDATE = ?, NEXTPROCESSDATE = ? WHERE QUOTEID = ?",
                                    calculatedDate.toString(), newNextProcessDate, quote.getQuoteId());
                        } catch (Exception e) {
                            log.error("Lỗi parse OrderTime cho QuoteID: " + quote.getQuoteId());
                        }
                    }
                }
            }
        }
    }

    private void resetCycle(String cycle) {
        String sql = "UPDATE PIP SET SUBSTATUS = NULL, ERRCODE = NULL, ERRMSG = NULL WHERE INVESTCYCLE = ? AND STATUS = 'P'";
        jdbcTemplate.update(sql, cycle);
    }

    private LocalDate calculateNextActivationDateInternal(Quote quote, LocalDate baseDate) {
        String cycle = quote.getInvestCycle() != null ? quote.getInvestCycle().toLowerCase() : "";

        if ("once".equals(cycle)) return null;

        LocalDate checkDate = baseDate;
        for (int i = 0; i < 366; i++) {
            boolean match = false;
            switch (cycle) {
                case "daily":
                    match = true;
                    break;
                case "weekly":
                    if (checkDate.getDayOfWeek() == parseWeekdayVNOrName(quote.getInvestDay())) match = true;
                    break;
                case "monthly":
                    Integer day = safeInt(quote.getInvestDay());
                    if (day != null && checkDate.getDayOfMonth() == Math.min(day, checkDate.lengthOfMonth()))
                        match = true;
                    break;
            }
            if (match && DateTime.isWorkingDay(checkDate)) return checkDate;
            checkDate = checkDate.plusDays(1);
        }
        return null;
    }

    // =================================================================================
    // 4. COMMON QUERIES & MAPPER
    // =================================================================================

    public boolean isPortfolioInUse(String portfolioId, String acctNo) {
        String sql = "SELECT COUNT(1) FROM PIP WHERE PORTFOLIOID = ? AND ACCTNO = ? AND STATUS IN ('P', 'A')";
        try {
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, portfolioId, acctNo);
            return count != null && count > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public List<Quote> findAll() {
        try {
            String sql = "SELECT * FROM PIP ORDER BY CREATEDATE DESC";
            return jdbcTemplate.query(sql, quoteRowMapper);
        } catch (Exception e) {
            log.error("Error findAll PIP plans", e);
            return new ArrayList<>();
        }
    }

    public Quote findByQuoteId(String quoteId) {
        String sql = "SELECT * FROM PIP WHERE QUOTEID = ?";
        try {
            return jdbcTemplate.queryForObject(sql, quoteRowMapper, quoteId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        } catch (Exception e) {
            log.error("Error findByQuoteId PIP: " + quoteId, e);
            return null;
        }
    }

    public List<Quote> findByAcctNos(List<String> acctNos) {
        if (acctNos == null || acctNos.isEmpty()) return new ArrayList<>();
        String inClause = String.join(",", Collections.nCopies(acctNos.size(), "?"));
        Object[] params = acctNos.toArray();
        String sql = "SELECT * FROM PIP WHERE ACCTNO IN (" + inClause + ") ORDER BY CREATEDATE";
        return jdbcTemplate.query(sql, params, quoteRowMapper);
    }

    public void deleteByQuoteId(String quoteId) {
        String backupSql = "INSERT INTO PIP_BK SELECT a.*, SYSDATE AS BK_TIME FROM PIP a WHERE a.QUOTEID = ?";
        jdbcTemplate.update(backupSql, quoteId);

        jdbcTemplate.update("UPDATE PIP_BK SET STATUS = 'C' WHERE QUOTEID = ?", quoteId);

        String deleteSql = "DELETE FROM PIP WHERE QUOTEID = ?";
        jdbcTemplate.update(deleteSql, quoteId);
    }

    private final RowMapper<Quote> quoteRowMapper = new RowMapper<Quote>() {
        @Override
        public Quote mapRow(ResultSet rs, int rowNum) throws SQLException {
            boolean oddLot = "Y".equalsIgnoreCase(rs.getString("ODDLOTALLOW"));
            boolean recurring = "Y".equalsIgnoreCase(rs.getString("RECURRINGRESTRUCTURE"));

            List<String> restrictedList = new ArrayList<>();
            try {
                String json = rs.getString("RESTRICTEDSTOCKS");
                if (json != null && !json.isBlank()) {
                    restrictedList = objectMapper.readValue(json, new TypeReference<List<String>>() {});
                }
            } catch (Exception e) {
                log.warn("Error parsing RESTRICTEDSTOCKS for QuoteID: " + rs.getString("QUOTEID"), e);
            }

            return Quote.builder()
                    .quoteId(rs.getString("QUOTEID"))
                    .custodyCd(rs.getString("CUSTODYCD"))
                    .acctNo(rs.getString("ACCTNO"))
                    .custId(rs.getString("CUSTID"))
                    .acctType(rs.getString("ACCTTYPE"))

                    .investAmount(rs.getBigDecimal("INVESTAMOUNT"))
                    .topUpAmount(rs.getBigDecimal("TOPUPAMOUNT"))

                    .portfolioId(rs.getString("PORTFOLIOID"))
                    .restrictedStocks(restrictedList)
                    .oddLotAllow(oddLot)

                    .investCycle(rs.getString("INVESTCYCLE"))
                    .investDay(rs.getString("INVESTDAY"))
                    .orderTime(rs.getString("ORDERTIME"))

                    .recurringRestructure(recurring)
                    .restructureCycle(rs.getString("RESTRUCTURECYCLE"))
                    .restructureDay(rs.getString("RESTRUCTUREDAY"))
                    .restructureTime(rs.getString("RESTRUCTURETIME"))

                    .createDate(rs.getString("CREATEDATE"))
                    .orderStartDate(rs.getString("ORDERSTARTDATE"))
                    .ipAddress(rs.getString("IPADDRESS"))
                    .otauthType(rs.getString("OTAUTHTYPE"))
                    .deviceType(rs.getString("DEVICETYPE"))
                    .deviceId(rs.getString("DEVICEID"))

                    .status(rs.getString("STATUS"))
                    .subStatus(rs.getString("SUBSTATUS"))
                    .activationCount(rs.getLong("ACTIVATIONCOUNT"))
                    .expectedNextDate(rs.getString("EXPECTEDNEXTDATE"))
                    .nextProcessDate(rs.getString("NEXTPROCESSDATE"))

                    .errCode(rs.getString("ERRCODE"))
                    .errMsg(rs.getString("ERRMSG"))
                    .classcd(rs.getString("CLASSCD"))
                    .build();
        }
    };

    // =================================================================================
    // 5. HELPERS
    // =================================================================================

    private boolean isNewDay(LocalDate sys, LocalDate prev) {
        return sys.isAfter(prev);
    }

    private boolean isNewWeek(LocalDate sys, LocalDate prev) {
        WeekFields wf = WeekFields.ISO;
        return sys.get(wf.weekOfWeekBasedYear()) > prev.get(wf.weekOfWeekBasedYear());
    }

    private boolean isNewMonth(LocalDate sys, LocalDate prev) {
        return YearMonth.from(sys).isAfter(YearMonth.from(prev));
    }

    private Integer safeInt(String s) {
        try {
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
            if (vn >= 2 && vn <= 8) return DayOfWeek.of(vn == 8 ? 7 : vn - 1);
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

    private String convertListToJson(List<String> list) {
        try { return list == null ? "[]" : objectMapper.writeValueAsString(list); }
        catch (Exception e) { return "[]"; }
    }

    private String boolToYN(boolean val) { return val ? "Y" : "N"; }
}