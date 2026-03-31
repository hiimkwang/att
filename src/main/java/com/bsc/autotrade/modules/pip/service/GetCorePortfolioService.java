package com.bsc.autotrade.modules.pip.service;

import com.bsc.autotrade.infrastructure.integration.CallApiInternalService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class GetCorePortfolioService {

    @Autowired
    private CallApiInternalService callApiInternalService;

    private static final String API_GET_SECURITIES_PORTFOLIO = "/api/accounts/GetSecuritiesPortfolio";

    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, Long> getCorePortfolio(String accountId) {
        Map<String, Long> portfolioMap = new HashMap<>();

        try {
            String url = API_GET_SECURITIES_PORTFOLIO + "?accountid=" + accountId;

            log.info("Fetching Core Portfolio for account: {}", accountId);

            String jsonResponse = callApiInternalService.process(url, "GET", null, null);

            if (jsonResponse == null || jsonResponse.isBlank()) {
                log.warn("Core Portfolio response is empty for account {}", accountId);
                return portfolioMap;
            }

            JsonNode rootNode = objectMapper.readTree(jsonResponse);
            JsonNode dataNode = rootNode.path("d");

            if (dataNode.isArray()) {
                for (JsonNode node : dataNode) {
                    String symbol = node.path("symbol").asText(null);

                    long tradeQty = node.path("total").asLong(0);

                    if (symbol != null && !symbol.isBlank() && tradeQty > 0) {
                        portfolioMap.merge(symbol.toUpperCase(), tradeQty, Long::sum);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error fetching Core Portfolio for account {}: {}", accountId, e.getMessage(), e);
        }

        return portfolioMap;
    }
}