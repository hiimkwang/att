package com.bsc.autotrade.modules.execution.repository;

import com.bsc.autotrade.constant.Enum.OrderType;
import com.bsc.autotrade.model.PageResult;
import com.bsc.autotrade.model.Quote;
import com.bsc.autotrade.model.TradeOrder;
import com.bsc.autotrade.modules.pip.model.RestructureHistoryEntity;
import com.bsc.autotrade.modules.pip.repository.PipPlanRepository;
import com.bsc.autotrade.modules.sip.repository.SipPlanRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.bsc.autotrade.constant.CommonConstants.ORDER_SIDE_BUY;
import static com.bsc.autotrade.constant.CommonConstants.ORDER_SIDE_SELL;

@Repository
@Slf4j
public class OrderRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private NamedParameterJdbcTemplate namedJdbcTemplate;

    @Autowired
    SipPlanRepository sipPlanRepository;

    @Autowired
    PipPlanRepository pipPlanRepository;

    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
    private final RowMapper<TradeOrder> tradeOrderMapper = new RowMapper<TradeOrder>() {
        @Override
        public TradeOrder mapRow(ResultSet rs, int rowNum) throws SQLException {
            TradeOrder order = new TradeOrder();
            order.setClOrdId(rs.getString("CLORDID"));
            order.setOrderId(rs.getString("ORDERID"));
            order.setOrigClOrdId(rs.getString("ORIGCLORDID"));
            order.setClassCd(rs.getString("ORDERTYPE"));

            Timestamp ts = rs.getTimestamp("ACTIVETIME");
            if (ts != null) {
                order.setActiveTime(SDF.format(ts));
            } else {
                order.setActiveTime(rs.getString("TRANSACTTIME"));
            }

            order.setParentQuoteId(rs.getString("QUOTEID"));

            order.setSymbol(rs.getString("SYMBOL"));

            String sideStr = rs.getString("SIDE");
            if (ORDER_SIDE_BUY.equals(sideStr)) order.setSide(TradeOrder.OrderSide.BUY);
            else if (ORDER_SIDE_SELL.equals(sideStr)) order.setSide(TradeOrder.OrderSide.SELL);

            order.setOrderQty(rs.getInt("QTTY"));
            order.setPrice(rs.getDouble("PRICE"));
            order.setCustodyCd(rs.getString("CUSTODYCD"));
            order.setAcctNo(rs.getString("ACCTNO"));
            order.setCustId(rs.getString("CUSTID"));
            order.setExchange(rs.getString("EXCHANGE"));

            // Map FIX Status (char)
            String statusStr = rs.getString("STATUS");
            if (statusStr != null && !statusStr.isEmpty()) {
                order.setOrdStatus(statusStr.charAt(0));
            } else {
                order.setOrdStatus(' ');
            }

            String execTypeStr = rs.getString("EXECTYPE");
            if (execTypeStr != null && !execTypeStr.isEmpty()) {
                order.setExecType(execTypeStr.charAt(0));
            } else {
                order.setExecType(' ');
            }

            if (execTypeStr != null && !execTypeStr.isEmpty()) order.setExecType(execTypeStr.charAt(0));

            order.setCumQty(rs.getDouble("CUMQTY"));
            order.setLeavesQty(rs.getDouble("LEAVESQTY"));
            order.setLastQty(rs.getDouble("LASTQTY"));
            order.setLastPx(rs.getDouble("LASTPX"));
            order.setAvgPx(rs.getDouble("AVGPX"));
            order.setText(rs.getString("ERRORMSG"));

            order.setTransactTime(rs.getString("TRANSACTTIME"));
            order.setLastUpdateTs(rs.getLong("LASTCHANGE"));

            return order;
        }
    };

    public TradeOrder findByClOrdId(String clOrdId) {
        String sql = "SELECT * FROM ATO_ACTIVE_ORDERS WHERE CLORDID = :id";
        try {
            return namedJdbcTemplate.queryForObject(sql, new MapSqlParameterSource("id", clOrdId), tradeOrderMapper);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public TradeOrder getTradeOrderByOrderId(String orderId) {
        String sql = "SELECT * FROM ATO_ACTIVE_ORDERS WHERE ORDERID = :orderId";
        try {
            MapSqlParameterSource params = new MapSqlParameterSource("orderId", orderId);
            return namedJdbcTemplate.queryForObject(sql, params, tradeOrderMapper);
        } catch (EmptyResultDataAccessException e) {
            return null;
        } catch (Exception e) {
            log.error("Error getTradeOrderByOrderId: " + orderId, e);
            return null;
        }
    }


    public void save(TradeOrder order) {
        if (exists(order.getClOrdId())) {
            updateTradeOrder(order);
        } else {
            insertTradeOrder(order);
        }
    }

    private boolean exists(String clOrdId) {
        String sql = "SELECT COUNT(1) FROM ATO_ACTIVE_ORDERS WHERE CLORDID = :id";
        Integer count = namedJdbcTemplate.queryForObject(sql, new MapSqlParameterSource("id", clOrdId), Integer.class);
        return count != null && count > 0;
    }

    private void insertTradeOrder(TradeOrder o) {
        String sql = """
                    INSERT INTO ATO_ACTIVE_ORDERS (
                        CLORDID, ORDERID, ORIGCLORDID, PARENTNO, 
                        SYMBOL, SIDE, ORDERTYPE, PRICE, QTTY, 
                        CUSTODYCD, ACCTNO, EXCHANGE, 
                        STATUS, EXECTYPE, CUMQTY, LEAVESQTY, 
                        LASTQTY, LASTPX, AVGPX, ERRORMSG, TRANSACTTIME,
                        CREATEDDATE, LASTCHANGE
                    ) VALUES (
                        :clOrdId, :orderId, :origClOrdId, :parentQuoteId,
                        :symbol, :side, :ordType, :price, :qty,
                        :custodyCd, :acctNo, :exchange,
                        :status, :execType, :cumQty, :leavesQty,
                        :lastQty, :lastPx, :avgPx, :text, :transactTime,
                        :createdTs, :lastUpdateTs
                    )
                """;
        namedJdbcTemplate.update(sql, buildParams(o));
    }

    private void updateTradeOrder(TradeOrder o) {
        String sql = """
                    UPDATE ATO_ACTIVE_ORDERS SET
                        ORDERID = :orderId,
                        STATUS = :status,
                        EXECTYPE = :execType,
                        CUMQTY = :cumQty,
                        LEAVESQTY = :leavesQty,
                        LASTQTY = :lastQty,
                        LASTPX = :lastPx,
                        AVGPX = :avgPx,
                        ERRORMSG = :text,
                        TRANSACTTIME = :transactTime,
                        LASTCHANGE = :lastUpdateTs
                    WHERE CLORDID = :clOrdId
                """;
        namedJdbcTemplate.update(sql, buildParams(o));
    }

    private MapSqlParameterSource buildParams(TradeOrder o) {
        MapSqlParameterSource p = new MapSqlParameterSource();
        p.addValue("clOrdId", o.getClOrdId());
        p.addValue("orderId", o.getOrderId());
        p.addValue("origClOrdId", o.getOrigClOrdId());
        p.addValue("parentQuoteId", o.getParentQuoteId());
        p.addValue("symbol", o.getSymbol());

        // Convert Enum -> String DB
        String sideStr = (o.getSide() == TradeOrder.OrderSide.BUY) ? "1" : "2";
        p.addValue("side", sideStr);

        String typeStr = (o.getOrdType() == TradeOrder.OrderType.MARKET) ? "1" : "2"; // 1=Market, 2=Limit
        p.addValue("ordType", typeStr);

        p.addValue("price", o.getPrice());
        p.addValue("qty", o.getOrderQty());
        p.addValue("custodyCd", o.getCustodyCd());
        p.addValue("acctNo", o.getAcctNo());
        p.addValue("custId", o.getCustId());
        p.addValue("exchange", o.getExchange());

        // Convert char -> String
        p.addValue("status", String.valueOf(o.getOrdStatus()));
        p.addValue("execType", String.valueOf(o.getExecType()));

        p.addValue("cumQty", o.getCumQty());
        p.addValue("leavesQty", o.getLeavesQty());
        p.addValue("lastQty", o.getLastQty());
        p.addValue("lastPx", o.getLastPx());
        p.addValue("avgPx", o.getAvgPx());
        p.addValue("text", o.getText());
        p.addValue("transactTime", o.getTransactTime());

        p.addValue("createdTs", System.currentTimeMillis());
        p.addValue("lastUpdateTs", System.currentTimeMillis());

        return p;
    }

    public PageResult<TradeOrder> getTradeOrderHistory(String parentQuoteId, String classCd, int page, int size) {
        try {
            MapSqlParameterSource params = new MapSqlParameterSource();
            params.addValue("quoteId", parentQuoteId);
            params.addValue("classCd", classCd);

            String countSql = "SELECT COUNT(1) FROM ATO_ACTIVE_ORDERS WHERE QUOTEID = :quoteId AND ORDERTYPE = :classCd";

            Integer total = namedJdbcTemplate.queryForObject(countSql, params, Integer.class);

            if (total == null || total == 0) {
                return PageResult.<TradeOrder>builder()
                        .items(Collections.emptyList())
                        .total(0)
                        .page(page)
                        .size(size)
                        .build();
            }


            int offset = (page - 1) * size;

            String dataSql = """
                        SELECT * FROM ATO_ACTIVE_ORDERS 
                        WHERE QUOTEID = :quoteId AND ORDERTYPE = :classCd
                        ORDER BY SYMBOL ASC, CREATEDDATE DESC 
                        OFFSET :offset ROWS FETCH NEXT :limit ROWS ONLY
                    """;

            params.addValue("offset", offset);
            params.addValue("limit", size);

            List<TradeOrder> items = namedJdbcTemplate.query(dataSql, params, tradeOrderMapper);

            return PageResult.<TradeOrder>builder()
                    .items(items)
                    .total(total)
                    .page(page)
                    .size(size)
                    .build();

        } catch (Exception e) {
            log.error("Error getTradeOrderHistory for ParentID: " + parentQuoteId + ", ClassCd: " + classCd, e);

            return PageResult.<TradeOrder>builder()
                    .items(Collections.emptyList())
                    .total(0)
                    .page(page)
                    .size(size)
                    .build();
        }
    }

    public void saveExecuteOrder(Quote quote, String requestid, String subQuoteid, String errorcode, String orderid,
                                 String activeType) {
        String sql = "INSERT INTO ATO_ACTIVE_ORDERS(REQUESTID, CLORDID, QUOTEID, SUBQUOTEID, ORDERID, ORDERTYPE,ERRORCODE, ACTIVETYPE, PARENTNO, ACTIVETIME, SYMBOL, QTTY, PRICE, CUSTID, ACCTNO, CUSTODYCD, SIDE) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try {
            jdbcTemplate.update(sql,
                    new Object[]{requestid, requestid, quote.getQuoteId(), subQuoteid, orderid, quote.getClasscd(), errorcode,
                            activeType, quote.getTradeId(), new java.sql.Timestamp(new java.util.Date().getTime()), quote.getSymbol(), quote.getQtty(), quote.getPrice(), quote.getCustId(), quote.getAcctNo(), quote.getCustodyCd(), quote.getSide()});
            log.info("SaveExcecuteOrder: " + "ClordId: " + requestid + "; Quote: "
                    + quote.toString());
        } catch (Exception ex) {
            log.error("SaveExcecuteOrder: " + quote.getQuoteId() + "; Exception: " + ex.getMessage(), ex);
        }
    }

    public void updateOrderStatus(String quoteId, String status, String tableName, String errorCode) {
        try {
            String updateMainSql = "UPDATE " + tableName + " SET STATUS = ?, ERRORCODE = ? WHERE QUOTEID = ?";
            int updated = jdbcTemplate.update(updateMainSql, status, errorCode, quoteId);
            log.info("Updated {} record(s) in {} with QUOTEID: {}, STATUS: {}, ERRORCODE: {}", updated, tableName, quoteId, status, errorCode);
        } catch (Exception e) {
            log.error("Error updating status for QUOTEID: {} || {}", quoteId, e.getMessage(), e);
        }
    }

    public void updateSubOrderStatus(String quoteId, String status, String tableName, String errorCode, String errorMsg) {
        try {
            String updateMainSql = "UPDATE " + tableName + " SET SUBSTATUS = ?, ERRORCODE = ?, ERRORMSG = ? WHERE QUOTEID = ?";
            int updated = jdbcTemplate.update(updateMainSql, status, errorCode, errorMsg, quoteId);
            log.info("Updated {} record(s) in {} with QUOTEID: {}, STATUS: {}, ERRORCODE: {}", updated, tableName, quoteId, status, errorCode, errorMsg);
        } catch (Exception e) {
            log.error("Error updating status for QUOTEID: {} || {}", quoteId, e.getMessage(), e);
        }
    }


    public int updateActiveOrder(String status, String orderId, String newOrderId, String errorCode, String errorMsg, String requestId, String whereOrderId, String quoteId) {
        StringBuilder sql = new StringBuilder("UPDATE ATO_ACTIVE_ORDERS SET ");
        List<Object> params = new ArrayList<>();
        int setCount = 0;

        if (status != null) {
            if (setCount++ > 0) sql.append(", ");
            sql.append("STATUS = ?");
            params.add(status);
        }
        if (orderId != null) {
            if (setCount++ > 0) sql.append(", ");
            sql.append("ORDERID = ?");
            params.add(orderId);
        }
        if (newOrderId != null) {
            if (setCount++ > 0) sql.append(", ");
            sql.append("NEWORDERID = ?");
            params.add(newOrderId);
        }
        if (errorMsg != null) {
            if (setCount++ > 0) sql.append(", ");
            sql.append("ERRORMSG = ?");
            params.add(errorMsg);
        }
        if (errorCode != null) {
            if (setCount++ > 0) sql.append(", ");
            sql.append("ERRORCODE = ?");
            params.add(errorCode);
        }

        if (setCount == 0) throw new IllegalArgumentException("Không có cột nào được cập nhật.");

        if (hasText(requestId)) {
            sql.append(" WHERE REQUESTID = ?");
            params.add(requestId);
        } else if (hasText(whereOrderId) && hasText(quoteId)) {
            sql.append(" WHERE ORDERID = ? AND QUOTEID = ?");
            params.add(whereOrderId);
            params.add(quoteId);
        } else throw new IllegalArgumentException("Cần cung cấp requestId hoặc (orderId & quoteId).");

        return jdbcTemplate.update(sql.toString(), params.toArray());
    }

    private boolean hasText(String s) {
        return s != null && !s.isBlank();
    }

    public String getOrderidFromClordId(String clordId) {
        try {
            final String query = "SELECT ORDERID FROM ATO_ACTIVE_ORDERS WHERE REQUESTID = ?";
            return jdbcTemplate.queryForObject(query, new Object[]{clordId}, String.class);
        } catch (Exception ex) {
            return null;
        }
    }

    private final RowMapper<RestructureHistoryEntity> rowMapper = (rs, rowNum) -> {
        String sideStr = rs.getString("SIDE");
        TradeOrder.OrderSide mappedSide = TradeOrder.OrderSide.BUY;

        if (ORDER_SIDE_BUY.equals(sideStr)) {
            mappedSide = TradeOrder.OrderSide.BUY;
        } else if (ORDER_SIDE_SELL.equals(sideStr)) {
            mappedSide = TradeOrder.OrderSide.SELL;
        }

        return RestructureHistoryEntity.builder()
                .orderId(rs.getString("ORDERID"))
                .planId(rs.getString("QUOTEID"))
                .symbol(rs.getString("SYMBOL"))

                .side(mappedSide.toString())

                .quantity(rs.getLong("QTTY"))
                .price(rs.getBigDecimal("PRICE"))
                .status(rs.getString("STATUS"))
                .executionDate(rs.getString("ACTIVETIME_STR"))
                .description(rs.getString("ERRORMSG"))
                .build();
    };

    public List<RestructureHistoryEntity> findByPlanId(String planId, String fromDate, String toDate) {
        try {
            String sql = """
                        SELECT 
                            ORDERID, QUOTEID, SYMBOL, SIDE, QTTY, PRICE, STATUS, ERRORMSG,
                            TO_CHAR(ACTIVETIME, 'DD/MM/YYYY HH24:MI:SS') AS ACTIVETIME_STR 
                        FROM ATO_ACTIVE_ORDERS 
                        WHERE QUOTEID = :planId 
                          AND ORDERTYPE = 'RESTRUCTURE'
                          AND ACTIVETIME >= TO_DATE(:fromDate, 'DD/MM/YYYY HH24:MI:SS') 
                          AND ACTIVETIME <= TO_DATE(:toDate, 'DD/MM/YYYY HH24:MI:SS')
                        ORDER BY ACTIVETIME DESC
                    """;

            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("planId", planId)
                    .addValue("fromDate", fromDate + " 00:00:00")
                    .addValue("toDate", toDate + " 23:59:59");

            return namedJdbcTemplate.query(sql, params, rowMapper);
        } catch (Exception e) {
            log.error("Error finding restructure history", e);
            return Collections.emptyList();
        }
    }


    public void initOrder(OrderType orderType) {
        switch (orderType) {
            case SIP:
                sipPlanRepository.initData();
                break;
            case PIP:
                pipPlanRepository.initData();
                break;
            default:
                break;
        }
    }
}