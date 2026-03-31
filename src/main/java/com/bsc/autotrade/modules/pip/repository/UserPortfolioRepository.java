package com.bsc.autotrade.modules.pip.repository;

import com.bsc.autotrade.api.model.request.pip.CreateUserPortfolioRequestDetail;
import com.bsc.autotrade.model.portfolio.PortfolioDTO;
import com.bsc.autotrade.model.portfolio.PortfolioItemDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
@Slf4j
public class UserPortfolioRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private NamedParameterJdbcTemplate namedJdbcTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void createPortfolio(String portfolioId, CreateUserPortfolioRequestDetail request, List<PortfolioItemDTO> items) throws Exception {
        try {
            String jsonItems = "[]";
            try {
                jsonItems = objectMapper.writeValueAsString(items);
            } catch (JsonProcessingException e) {
                log.error("Error converting portfolio items to JSON", e);
                throw new Exception("Lỗi xử lý dữ liệu danh mục");
            }

            String sql = "INSERT INTO USERPORTFOLIO " +
                    "(PORTFOLIOID, PORTFOLIONAME, CUSTODYCD, ACCTNO, NOTE, PORTFOLIOITEMS, STATUS, CREATEDDATE) " +
                    "VALUES (?, ?, ?, ?, ?, ?, 'ACTIVE', SYSDATE)";

            jdbcTemplate.update(sql,
                    portfolioId,
                    request.getPortfolioName(),
                    request.getCustodyCd(),
                    request.getAcctNo(),
                    request.getNote(),
                    jsonItems
            );

            log.info("Inserted User Portfolio ID: {}", portfolioId);

        } catch (Exception e) {
            log.error("Error creating user portfolio in DB: ", e);
            throw e;
        }
    }

    public String getPortfolioNameById(String id) {
        try {
            String sql = "SELECT PORTFOLIONAME FROM USERPORTFOLIO WHERE PORTFOLIOID = ?";
            return jdbcTemplate.queryForObject(sql, String.class, id);
        } catch (Exception e) {
            return "";
        }
    }

    public boolean deletePortfolio(String portfolioId, String acctNo) {
        String sql = "DELETE FROM USERPORTFOLIO WHERE PORTFOLIOID = ? AND ACCTNO = ?";

        try {
            int rowsAffected = jdbcTemplate.update(sql, portfolioId, acctNo);

            if (rowsAffected > 0) {
                log.info("Permanently Deleted User Portfolio ID: {} for Account: {}", portfolioId, acctNo);
                return true;
            } else {
                log.warn("Portfolio not found or unauthorized deletion attempt. ID: {}, Acct: {}", portfolioId, acctNo);
                return false;
            }
        } catch (Exception e) {
            log.error("Error deleting user portfolio in DB: ", e);
            return false;
        }
    }

    public List<PortfolioDTO> getPortfoliosByAccount(String custodyCd, String acctNo) {
        String sql = "SELECT PORTFOLIOID, PORTFOLIONAME, PORTFOLIOITEMS, NOTE, STATUS " +
                "FROM USERPORTFOLIO " +
                "WHERE CUSTODYCD = ? AND STATUS = 'ACTIVE' " +
                "ORDER BY CREATEDDATE DESC";

        try {
            return jdbcTemplate.query(sql, new Object[]{custodyCd}, new PortfolioRowMapper());
        } catch (Exception e) {
            log.error("Error getting portfolios for custodyCd {}: ", custodyCd, e);
            return new ArrayList<>();
        }
    }

    private class PortfolioRowMapper implements RowMapper<PortfolioDTO> {
        @Override
        public PortfolioDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
            String jsonItems = rs.getString("PORTFOLIOITEMS");
            List<PortfolioItemDTO> items = new ArrayList<>();

            if (jsonItems != null && !jsonItems.isBlank()) {
                try {
                    items = objectMapper.readValue(jsonItems, new TypeReference<List<PortfolioItemDTO>>() {});
                } catch (Exception e) {
                    log.error("Failed to parse portfolio items JSON for ID: " + rs.getString("PORTFOLIOID"), e);
                }
            }

            return PortfolioDTO.builder()
                    .id(rs.getString("PORTFOLIOID"))
                    .name(rs.getString("PORTFOLIONAME"))
                    .type("USER")
                    .items(items)
                    .build();
        }
    }

    public boolean isPortfolioNameExist(String custodyCd, String acctNo, String portfolioName) {
        String sql = "SELECT COUNT(1) FROM USERPORTFOLIO " +
                "WHERE CUSTODYCD = ? AND ACCTNO = ? AND PORTFOLIONAME = ? AND STATUS = 'ACTIVE'";
        try {
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, custodyCd, acctNo, portfolioName);
            return count != null && count > 0;
        } catch (Exception e) {
            log.error("Error checking duplicate portfolio name: ", e);
            return false;
        }
    }

    public String getSequence() {
        try {
            final String getNextSequenceQuery = "SELECT AUTO_TRADE_USER_PORTFOLIO_SEQ.NEXTVAL seq FROM DUAL";
            return namedJdbcTemplate.queryForObject(getNextSequenceQuery, new MapSqlParameterSource(), String.class);
        } catch (Exception ex) {
            log.error("Get next sequence failed: " + ex.getMessage(), ex);
            return null;
        }
    }
}
