package com.bsc.autotrade.model.portfolio;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public class PortfolioItemDTO {
    private String symbol;
    private BigDecimal weight;      // Tỷ trọng (Ví dụ: 0.1 cho 10%)
    private String exchange; // Sàn
}