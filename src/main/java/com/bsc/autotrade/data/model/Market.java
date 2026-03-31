package com.bsc.autotrade.data.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Setter
@Getter
public class Market {
    static final long serialVersionUID = 1L; //assign a long value

    private String symbol;
    private String cFICode;
    private String exchange;
    private String board;
    private BigDecimal priceCE;
    private BigDecimal priceFL;
    private BigDecimal priceRF;
    private String halt;
    private BigDecimal latestPrice;
    private Date date;
}
