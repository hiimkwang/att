package com.bsc.autotrade.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Setter
@Getter
@ToString
public class Instrument {
    private String symbol;
    private String cFICode;
    private String exchange;
    private String board;
    private BigDecimal priceCE;
    private BigDecimal priceFL;
    private BigDecimal priceRF;
    private String halt;
    private BigDecimal fqQtty;

}
