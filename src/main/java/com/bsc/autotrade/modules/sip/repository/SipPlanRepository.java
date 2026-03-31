package com.bsc.autotrade.modules.sip.repository;


import com.bsc.autotrade.infrastructure.cache.ICache;
import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.constant.Enum.OrderType;
import com.bsc.autotrade.model.PageResult;
import com.bsc.autotrade.model.Quote;
import com.bsc.autotrade.utility.DateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;

import static com.bsc.autotrade.utility.DateTime.normalizeTime;

@Repository
@Slf4j
public class SipPlanRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    @Qualifier("orderCache")
    ICache orderCache;

    @Value("${days.back.orderhist}")
    private int daysBack;

    public void save(Quote quote) {
        String sql = """
                    INSERT INTO SIP (
                        QUOTEID, CUSTODYCD, ACCTNO, CUSTID, ACCTTYPE,  CLASSCD, SYMBOL, INVESTAMOUNT, 
                        STATUS, SUBSTATUS, INVESTCYCLE, INVESTDAY, ORDERTIME, CREATEDATE, IPADDRESS, OTAUTHTYPE, DEVICETYPE, DEVICEID, ODDLOTALLOW
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?
                    )
                """;
        jdbcTemplate.update(sql,
                quote.getQuoteId(),
                quote.getCustodyCd(),
                quote.getAcctNo(),
                quote.getCustId(),
                quote.getAcctType(),
                quote.getClasscd(),
                quote.getSymbol(),
                quote.getInvestAmount(),
                quote.getStatus(),
                quote.getSubStatus(),
                quote.getInvestCycle(),
                quote.getInvestDay(),
                quote.getOrderTime(),
                quote.getCreateDate(),
                quote.getIpAddress(),
                quote.getOtauthType(),
                quote.getDeviceType(),
                quote.getDeviceId(),
                quote.isOddLotAllow()

        );
    }

    public void updateByQuoteId(Quote quote) {
        String sql = """
                    UPDATE SIP SET
                        CUSTODYCD = ?, 
                        ACCTNO = ?,
                        CUSTID = ?,
                        ACCTTYPE = ?,
                        CLASSCD = ?,
                        SYMBOL = ?, 
                        INVESTAMOUNT = ?, 
                        STATUS = ?,
                        SUBSTATUS = ?,
                        INVESTCYCLE = ?, 
                        INVESTDAY = ?, 
                        ORDERTIME = ?,
                        LASTCHANGE = ?,
                        CREATEDATE = ?,
                        NEXTPROCESSDATE = ?,
                        EXPECTEDNEXTDATE = ?,
                        ACTIVATIONCOUNT = ?,
                        ODDLOTALLOW = ?
                    WHERE QUOTEID = ?
                """;
        jdbcTemplate.update(sql,
                quote.getCustodyCd(),
                quote.getAcctNo(),
                quote.getCustId(),
                quote.getAcctType(),
                quote.getClasscd(),
                quote.getSymbol(),
                quote.getInvestAmount(),
                quote.getStatus(),
                quote.getSubStatus(),
                quote.getInvestCycle(),
                quote.getInvestDay(),
                quote.getOrderTime(),
                new java.sql.Timestamp(new java.util.Date().getTime()),
                quote.getCreateDate(),
                quote.getNextProcessDate(),
                quote.getExpectedNextDate(),
                quote.getActivationCount(),
                quote.isOddLotAllow(),
                quote.getQuoteId()  // WHERE
        );
    }

    public void deleteByQuoteId(String quoteId) {
        String backupSql =
                "INSERT INTO SIP_BK " +
                        "SELECT a.*, SYSDATE AS BK_TIME" +
                        "  FROM SIP a " +
                        " WHERE a.QUOTEID = ?";

        jdbcTemplate.update(backupSql, quoteId);

        String updateStatusSql =
                "UPDATE SIP_BK " +
                        "SET STATUS = 'C' " +
                        "WHERE QUOTEID = ? ";
        jdbcTemplate.update(updateStatusSql, quoteId);

        String deleteSql = "DELETE FROM SIP WHERE QUOTEID = ?";
        jdbcTemplate.update(deleteSql, quoteId);
    }

    public List<Quote> findAll() {
        String sql = "SELECT * FROM SIP";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            return Quote.builder()
                    .quoteId(rs.getString("QUOTEID"))
                    .custodyCd(rs.getString("CUSTODYCD"))
                    .acctNo(rs.getString("ACCTNO"))
                    .custId(rs.getString("CUSTID"))
                    .acctType(rs.getString("ACCTTYPE"))
                    .classcd(rs.getString("CLASSCD"))
                    .symbol(rs.getString("SYMBOL"))
                    .investAmount(rs.getBigDecimal("INVESTAMOUNT"))
                    .status(rs.getString("STATUS"))
                    .subStatus(rs.getString("SUBSTATUS"))
                    .investCycle(rs.getString("INVESTCYCLE"))
                    .investDay(rs.getString("INVESTDAY"))
                    .orderTime(rs.getString("ORDERTIME"))
                    .createDate(rs.getString("CREATEDATE"))
                    .lastChange(rs.getString("LASTCHANGE"))
                    .nextProcessDate(rs.getString("NEXTPROCESSDATE"))
                    .expectedNextDate(rs.getString("EXPECTEDNEXTDATE"))
                    .activationCount(rs.getLong("ACTIVATIONCOUNT"))
                    .ipAddress(rs.getString("IPADDRESS"))
                    .otauthType(rs.getString("OTAUTHTYPE"))
                    .deviceType(rs.getString("DEVICETYPE"))
                    .deviceId(rs.getString("DEVICEID"))
                    .oddLotAllow(rs.getBoolean("ODDLOTALLOW"))
                    .build();
        });
    }

    public List<Quote> findByAcctNos(List<String> acctNos) {
        if (acctNos == null || acctNos.isEmpty()) return new ArrayList<>();
        String inClause = String.join(",", Collections.nCopies(acctNos.size(), "?"));
        String sql = "SELECT * FROM SIP WHERE ACCTNO IN (" + inClause + ") ORDER BY CREATEDATE";
        return jdbcTemplate.query(sql, acctNos.toArray(), (rs, rowNum) -> {
            return Quote.builder()
                    .quoteId(rs.getString("QUOTEID"))
                    .custodyCd(rs.getString("CUSTODYCD"))
                    .acctNo(rs.getString("ACCTNO"))
                    .custId(rs.getString("CUSTID"))
                    .acctType(rs.getString("ACCTTYPE"))
                    .classcd(rs.getString("CLASSCD"))
                    .symbol(rs.getString("SYMBOL"))
                    .investAmount(rs.getBigDecimal("INVESTAMOUNT"))
                    .status(rs.getString("STATUS"))
                    .subStatus(rs.getString("SUBSTATUS"))
                    .investCycle(rs.getString("INVESTCYCLE"))
                    .investDay(rs.getString("INVESTDAY"))
                    .orderTime(rs.getString("ORDERTIME"))
                    .createDate(rs.getString("CREATEDATE"))
                    .lastChange(rs.getString("LASTCHANGE"))
                    .nextProcessDate(rs.getString("NEXTPROCESSDATE"))
                    .expectedNextDate(rs.getString("EXPECTEDNEXTDATE"))
                    .activationCount(rs.getLong("ACTIVATIONCOUNT"))
                    .ipAddress(rs.getString("IPADDRESS"))
                    .otauthType(rs.getString("OTAUTHTYPE"))
                    .deviceType(rs.getString("DEVICETYPE"))
                    .deviceId(rs.getString("DEVICEID"))
                    .oddLotAllow(rs.getBoolean("ODDLOTALLOW"))
                    .build();
        });
    }

    public boolean existsClordId(String clordId) {
        if (clordId == null || clordId.isBlank()) return false;

        Integer cnt = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM ATO_ACTIVE_ORDERS WHERE NEWORDERID = ?",
                Integer.class,
                clordId
        );
        return cnt != null && cnt > 0;
    }

    public Quote findByQuoteId(String quoteId) {
        String sql = """
                    SELECT *
                    FROM SIP
                    WHERE QUOTEID = ?
                """;
        try {
            return jdbcTemplate.queryForObject(sql, new Object[]{quoteId}, (rs, rowNum) -> Quote.builder()
                    .quoteId(rs.getString("QUOTEID"))
                    .custodyCd(rs.getString("CUSTODYCD"))
                    .acctNo(rs.getString("ACCTNO"))
                    .custId(rs.getString("CUSTID"))
                    .acctType(rs.getString("ACCTTYPE"))
                    .classcd(rs.getString("CLASSCD"))
                    .symbol(rs.getString("SYMBOL"))
                    .investAmount(rs.getBigDecimal("INVESTAMOUNT"))
                    .status(rs.getString("STATUS"))
                    .subStatus(rs.getString("SUBSTATUS"))
                    .investCycle(rs.getString("INVESTCYCLE"))
                    .investDay(rs.getString("INVESTDAY"))
                    .orderTime(rs.getString("ORDERTIME")) // nếu là String dạng HH:mm
                    .createDate(rs.getString("CREATEDATE"))
                    .lastChange(rs.getString("LASTCHANGE"))
                    .nextProcessDate(rs.getString("NEXTPROCESSDATE"))
                    .expectedNextDate(rs.getString("EXPECTEDNEXTDATE"))
                    .activationCount(rs.getLong("ACTIVATIONCOUNT"))
                    .ipAddress(rs.getString("IPADDRESS"))
                    .otauthType(rs.getString("OTAUTHTYPE"))
                    .deviceType(rs.getString("DEVICETYPE"))
                    .deviceId(rs.getString("DEVICEID"))
                    .oddLotAllow(rs.getBoolean("ODDLOTALLOW"))
                    .build()
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public List<Quote> findByAcctno(String acctno) {
        String sql = """
                    SELECT *
                    FROM SIP
                    WHERE ACCTNO = ?
                    ORDER BY CREATEDATE
                """;

        return jdbcTemplate.query(sql, new Object[]{acctno}, (rs, rowNum) -> Quote.builder()
                .quoteId(rs.getString("QUOTEID"))
                .custodyCd(rs.getString("CUSTODYCD"))
                .acctNo(rs.getString("ACCTNO"))
                .custId(rs.getString("CUSTID"))
                .acctType(rs.getString("ACCTTYPE"))
                .classcd(rs.getString("CLASSCD"))
                .symbol(rs.getString("SYMBOL"))
                .investAmount(rs.getBigDecimal("INVESTAMOUNT"))
                .status(rs.getString("STATUS"))
                .subStatus(rs.getString("SUBSTATUS"))
                .investCycle(rs.getString("INVESTCYCLE"))
                .investDay(rs.getString("INVESTDAY"))
                .orderTime(rs.getString("ORDERTIME"))
                .createDate(rs.getString("CREATEDATE"))
                .lastChange(rs.getString("LASTCHANGE"))
                .nextProcessDate(rs.getString("NEXTPROCESSDATE"))
                .expectedNextDate(rs.getString("EXPECTEDNEXTDATE"))
                .activationCount(rs.getLong("ACTIVATIONCOUNT"))
                .errCode(rs.getString("ERRORCODE"))
                .errMsg(rs.getString("ERRORMSG"))
                .ipAddress(rs.getString("IPADDRESS"))
                .otauthType(rs.getString("OTAUTHTYPE"))
                .deviceType(rs.getString("DEVICETYPE"))
                .deviceId(rs.getString("DEVICEID"))
                .oddLotAllow(rs.getBoolean("ODDLOTALLOW"))
                .build()
        );
    }

    public List<Quote> getQuotebyAccto(String acctno) {
        // 1) Core SIP query: only lấy metadata của quote
        String sql = """
                    SELECT *
                    FROM SIP
                    WHERE ACCTNO = ?
                    ORDER BY CREATEDATE
                """;

        return jdbcTemplate.query(sql, new Object[]{acctno}, (rs, rowNum) -> {
            // Pull quoteId để drive pipeline
            String quoteId = rs.getString("QUOTEID");

            // 2) Stage 1: get fakeOrderIds từ ATO_ACTIVE_ORDERS
            String activeSql = """
                        SELECT ORDERID
                        FROM ATO_ACTIVE_ORDERS
                        WHERE QUOTEID = ?
                        ORDER BY ACTIVETIME DESC
                    """;
            List<String> fakeOrderIds = jdbcTemplate.queryForList(
                    activeSql,
                    new Object[]{quoteId},
                    String.class
            );

            // 3) Stage 2: nếu có fakeOrderIds, batch-fetch real orderId từ ODMast
            List<String> orderList = Collections.emptyList();
            if (!fakeOrderIds.isEmpty()) {
                // Build dynamic placeholders "?, ?, …"
                LocalDate toLocalDate = DateTime.systemDate;
                LocalDate fromLocalDate = toLocalDate.minusDays(daysBack);

                Date sqlToDate = Date.valueOf(toLocalDate);
                Date sqlFromDate = Date.valueOf(fromLocalDate);

                String inClause = fakeOrderIds.stream()
                        .map(id -> "?")
                        .collect(Collectors.joining(","));

                String realSql =
                        "SELECT ORDERID FROM odmast     WHERE OMSORDERID IN (" + inClause + ") AND TXDATE BETWEEN ? AND ? " +
                                "UNION ALL " +
                                "SELECT ORDERID FROM odmasthist WHERE OMSORDERID IN (" + inClause + ") AND TXDATE BETWEEN ? AND ?";

                // params: fakeOrderIds + fromDate + toDate + fakeOrderIds + fromDate + toDate
                List<Object> realParams = new ArrayList<>();
                realParams.addAll(fakeOrderIds);
                realParams.add(sqlFromDate);
                realParams.add(sqlToDate);
                realParams.addAll(fakeOrderIds);
                realParams.add(sqlFromDate);
                realParams.add(sqlToDate);

                orderList = jdbcTemplate.queryForList(
                        realSql,
                        realParams.toArray(),
                        String.class
                );
            }

            // 4) Build Quote với full pipeline kết quả
            return Quote.builder()
                    .quoteId(quoteId)
                    .custodyCd(rs.getString("CUSTODYCD"))
                    .acctNo(rs.getString("ACCTNO"))
                    .acctType(rs.getString("ACCTTYPE"))
                    .classcd(rs.getString("CLASSCD"))
                    .symbol(rs.getString("SYMBOL"))
                    .investAmount(rs.getBigDecimal("INVESTAMOUNT"))
                    .status(rs.getString("STATUS"))
                    .subStatus(rs.getString("SUBSTATUS"))
                    .investCycle(rs.getString("INVESTCYCLE"))
                    .investDay(rs.getString("INVESTDAY"))
                    .orderTime(rs.getString("ORDERTIME"))
                    .createDate(rs.getString("CREATEDATE"))
                    .lastChange(rs.getString("LASTCHANGE"))
                    .nextProcessDate(rs.getString("NEXTPROCESSDATE"))
                    .expectedNextDate(rs.getString("EXPECTEDNEXTDATE"))
                    .activationCount(rs.getLong("ACTIVATIONCOUNT"))
                    //.orderList(orderList)
                    .errCode(rs.getString("ERRORCODE"))
                    .errMsg(rs.getString("ERRORMSG"))
                    .ipAddress(rs.getString("IPADDRESS"))
                    .otauthType(rs.getString("OTAUTHTYPE"))
                    .deviceType(rs.getString("DEVICETYPE"))
                    .deviceId(rs.getString("DEVICEID"))
                    .oddLotAllow(rs.getBoolean("ODDLOTALLOW"))
                    .build();
        });
    }


    public void initData() {
        log.info("Init Autotrade order from DB");
        List<Quote> quotes = findAll();
        Map<String, Map<String, Quote>> scheduleMap = new HashMap<>();
        for (Quote quote : quotes) {
            String cycle = quote.getInvestCycle().toLowerCase(); // daily / weekly / monthly
            String time = normalizeTime(quote.getOrderTime()); // ví dụ: 09:20
            String key = "";

            if ("daily".equalsIgnoreCase(cycle)) {
                key = "daily__" + time;

            } else if ("weekly".equalsIgnoreCase(cycle)) {
                String dayOfWeek = quote.getInvestDay().toLowerCase(); // e.g., wednesday
                key = "weekly_" + dayOfWeek + "_" + time;

            } else if ("monthly".equalsIgnoreCase(cycle)) {
                key = "monthly_" + quote.getInvestDay() + "_" + time;
            }

            if (!key.isEmpty()) {
                scheduleMap.computeIfAbsent(key, k -> new HashMap<>())
                        .put(quote.getQuoteId(), quote);
            }
        }
        orderCache.putAllOrderMapByTime(OrderType.SIP, scheduleMap);

        log.info("Init Autotrade done with " + quotes.size() + " record(s), grouped into " + scheduleMap.size() + " time slot(s)");

    }

    public void processUpdateDataAffterCwd() {
        // systemDate = ngày làm việc kế tiếp đã được tính sẵn
        LocalDate systemDate = DateTime.systemDate;

        // prevWorkDate = ngày làm việc hiện tại (không nên dùng LocalDate.now nếu server lệch TZ)
        LocalDate prevWorkDate = LocalDate.now();

        // 1) DAILY: chỉ reset khi đã sang ngày làm việc mới
        if (isNewDay(systemDate, prevWorkDate)) {
            resetDaily();
        }

        // 2) WEEKLY: sang tuần mới
        if (isNewWeek(systemDate, prevWorkDate)) {
            resetWeekly();
        }

        // 3) MONTHLY: sang tháng mới
        if (isNewMonth(systemDate, prevWorkDate)) {
            resetMonthly();
        }

        log.info("CWD Process: Recalculating expected dates based on new systemDate: {}", systemDate);
        List<Quote> allQuotes = findAll();
        for (Quote quote : allQuotes) {
            if (CommonConstants.OrderStatus.ORDER_STATUS_PENDING.equalsIgnoreCase(quote.getStatus())) {
                LocalDate nextDate = calculateNextActivationDateInternal(quote, systemDate);
                if (nextDate != null) {
                    String nextDateStr = nextDate.toString();
                    jdbcTemplate.update("UPDATE SIP SET EXPECTEDNEXTDATE = ? WHERE QUOTEID = ?",
                            nextDateStr, quote.getQuoteId());
                }
            }
        }
    }

    private LocalDate calculateNextActivationDateInternal(Quote quote, LocalDate baseDate) {
        String cycle = quote.getInvestCycle() != null ? quote.getInvestCycle().toLowerCase() : "";
        LocalDate checkDate = baseDate; // Bắt đầu kiểm tra từ đúng ngày systemDate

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
                    if (checkDate.getDayOfMonth() == Math.min(day != null ? day : 1, checkDate.lengthOfMonth()))
                        match = true;
                    break;
            }
            // Kiểm tra khớp chu kỳ và phải là ngày làm việc (working day)
            if (match && DateTime.isWorkingDay(checkDate)) return checkDate;
            checkDate = checkDate.plusDays(1);
        }
        return null;
    }

    private void resetDaily() {
        String sql = """
                UPDATE SIP
                   SET SUBSTATUS = NULL,
                       ERRORCODE = NULL,
                       ERRORMSG  = NULL
                 WHERE INVESTCYCLE = 'daily'
                """;
        jdbcTemplate.update(sql);
    }

    private void resetWeekly() {
        String sql = """
                UPDATE SIP
                   SET SUBSTATUS = NULL,
                       ERRORCODE = NULL,
                       ERRORMSG  = NULL
                 WHERE INVESTCYCLE = 'weekly'
                """;
        jdbcTemplate.update(sql);
    }

    private void resetMonthly() {
        String sql = """
                UPDATE SIP
                   SET SUBSTATUS = NULL,
                       ERRORCODE = NULL,
                       ERRORMSG  = NULL
                 WHERE INVESTCYCLE = 'monthly'
                """;
        jdbcTemplate.update(sql);
    }

    /**
     * Daily: chỉ coi là “qua ngày” nếu systemDate > prevWorkDate.
     */
    private boolean isNewDay(LocalDate systemDate, LocalDate prevWorkDate) {
        return systemDate.isAfter(prevWorkDate);
    }

    /**
     * Weekly: ISO week (tuần bắt đầu Thứ Hai).
     */
    private boolean isNewWeek(LocalDate systemDate, LocalDate prevWorkDate) {
        WeekFields wf = WeekFields.ISO;
        int sysWeek = systemDate.get(wf.weekOfWeekBasedYear());
        int prevWeek = prevWorkDate.get(wf.weekOfWeekBasedYear());
        int sysYear = systemDate.get(wf.weekBasedYear());
        int prevYear = prevWorkDate.get(wf.weekBasedYear());
        return sysYear > prevYear || (sysYear == prevYear && sysWeek > prevWeek);
    }

    /**
     * Monthly: sang tháng mới.
     */
    private boolean isNewMonth(LocalDate systemDate, LocalDate prevWorkDate) {
        return YearMonth.from(systemDate).isAfter(YearMonth.from(prevWorkDate));
    }

    public void updateExecutionTracking(String quoteId, Long activationCount, String expectedNextDate) {
        String sql = """
                UPDATE SIP 
                SET ACTIVATIONCOUNT = ?, 
                    EXPECTEDNEXTDATE = ?, 
                    LASTCHANGE = SYSDATE 
                WHERE QUOTEID = ?
                """;
        jdbcTemplate.update(sql, activationCount, expectedNextDate, quoteId);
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
}
