package com.bsc.autotrade.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Setter
@Getter
@ToString
public class TickSize {
    private Long tickSize;
    private String refcode;
    private BigDecimal fromPrice;
    private BigDecimal toPrice;
}
