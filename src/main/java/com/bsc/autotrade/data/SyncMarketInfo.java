package com.bsc.autotrade.data;

import com.bsc.autotrade.listener.adapter.model.MarketInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SyncMarketInfo {

    @Autowired
    private JdbcTemplate jdbcTemplate;


    private static final String TABLE_NAME = "MARKET_INFO";

    public void process(MarketInfo marketInfo) {
        if (marketInfo == null || marketInfo.getMarketcode() == null) return;

        String exchange = marketInfo.getMarketcode();
        String sessionEx = marketInfo.getMarketstatus();

        try {
            String updateSql = "UPDATE " + TABLE_NAME + " SET SESSIONEX = ?, LASTUPDATE = SYSDATE WHERE EXCHANGE = ?";
            int rowsAffected = jdbcTemplate.update(updateSql, sessionEx, exchange);

            if (rowsAffected == 0) {
                String insertSql = "INSERT INTO " + TABLE_NAME + " (EXCHANGE, SESSIONEX, LASTUPDATE) VALUES (?, ?, SYSDATE)";
                jdbcTemplate.update(insertSql, exchange, sessionEx);
            } else {
                log.debug("Đã cập nhật cờ phiên trong DB: Sàn={}, Phiên={}", exchange, sessionEx);
            }
        } catch (Exception e) {
            log.error("Lỗi khi lưu cờ phiên xuống DB cho sàn " + exchange, e);
        }
    }
}
