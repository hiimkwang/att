package com.bsc.autotrade.modules.pip.service;

import com.bsc.autotrade.infrastructure.integration.CallApiInternalService;
import com.bsc.autotrade.model.portfolio.PortfolioDTO;
import com.bsc.autotrade.model.portfolio.PortfolioItemDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@Slf4j
public class DefaultPortfolioService {

    @Autowired
    private CallApiInternalService callApiInternalService;

    @Value("${app.pip.default.allowed-portfolios:}")
    private String allowedPortfoliosConfig;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String API_GET_ALL = "/api/quanlydanhmuc/autotrading/all-portfolio";
    private static final String API_GET_DETAIL = "/api/quanlydanhmuc/autotrading/portfolio-detail/";

    public List<PortfolioDTO> getDefaultPortfolios() {
        List<PortfolioDTO> portfolios = new ArrayList<>();

        if (allowedPortfoliosConfig == null || allowedPortfoliosConfig.isBlank()) {
            log.warn("No default portfolios configured in application.properties");
            return portfolios;
        }
        List<String> allowedList = Arrays.asList(allowedPortfoliosConfig.split(","));

        try {
            String jsonAll = callApiInternalService.process(API_GET_ALL, "GET", null, null);
            if (jsonAll == null || jsonAll.isBlank()) return portfolios;

            JsonNode rootNode = objectMapper.readTree(jsonAll);
            JsonNode dataNode = rootNode.path("d");

            if (dataNode.isArray()) {
                for (JsonNode node : dataNode) {
                    String name = node.path("tendanhmuc").asText();

                    if (name != null && allowedList.contains(name.trim())) {

                        String id = node.path("id").asText();

                        PortfolioDTO portfolio = PortfolioDTO.builder()
                                .id(id)
                                .name(name)
                                .type("SYSTEM")
                                .build();

                        List<PortfolioItemDTO> items = getPortfolioItems(id);
                        portfolio.setItems(items);

                        portfolios.add(portfolio);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error fetching default portfolios: ", e);
        }

        return portfolios;
    }

    private List<PortfolioItemDTO> getPortfolioItems(String portfolioId) {
        List<PortfolioItemDTO> items = new ArrayList<>();
        try {
            String url = API_GET_DETAIL + portfolioId;

            String jsonDetail = callApiInternalService.process(url, "GET", null, null);

            if (jsonDetail == null || jsonDetail.isBlank()) return items;

            JsonNode rootNode = objectMapper.readTree(jsonDetail);
            JsonNode dataNode = rootNode.path("d");

            if (dataNode.isArray()) {
                for (JsonNode node : dataNode) {
                    String symbol = node.path("symbol").asText(null);
                    if (symbol == null || symbol.isBlank()) continue;

                    PortfolioItemDTO item = new PortfolioItemDTO();
                    item.setSymbol(symbol);

                    if (node.hasNonNull("weighted")) {
                        try {
                            BigDecimal weight = new BigDecimal(node.path("weighted").asText());
                            item.setWeight(weight.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
                        } catch (NumberFormatException e) {
                            log.warn("Invalid weight for {}: {}", symbol, node.path("weighted"));
                            item.setWeight(BigDecimal.ZERO);
                        }
                    } else {
                        item.setWeight(BigDecimal.ZERO);
                    }

                    if (node.hasNonNull("exchange")) {
                        try {
                            item.setExchange(node.path("exchange").asText());
                        } catch (Exception e) {
                            log.warn("Invalid exchange for {}: {}", symbol, node.path("exchange"));
                        }
                    }

                    items.add(item);
                }
            }

        } catch (Exception e) {
            log.error("Error fetching items for portfolio {}: {}", portfolioId, e.getMessage());
        }
        return items;
    }
}