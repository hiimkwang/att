package com.bsc.autotrade.modules.sip.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "AUTO_TRADE_ORDERS")
@Setter
@Getter
public class SipOrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "auto_trade_seq_gen")
    @SequenceGenerator(name = "auto_trade_seq_gen", sequenceName = "AUTO_TRADE_SEQ", allocationSize = 1)
    private Long id;

    @Column(name = "QUOTE_ID")
    private String quoteId;

    @Column(name = "CUSTODY_CD")
    private String custodyCd;

    @Column(name = "ACCT_NO")
    private String acctNo;

    private String symbol;

    @Column(name = "QTTY_AMOUNT")
    private Long qttyAmount;

    @Column(name = "INVEST_AMOUNT")
    private String investAmount;

    private String status;

    @Column(name = "INVEST_CYCLE")
    private String investCycle;

    @Column(name = "INVEST_DAY")
    private String investDay;

    @Column(name = "ORDER_TIME")
    private String orderTime;

    @Column(name = "ACTIVATIONCOUNT")
    private Long activationCount = 0L;

    @Column(name = "NEXT_PROCESS_DATE")
    private String nextProcessDate;

    @Column(name = "EXPECTEDNEXTDATE")
    private String expectedNextDate;
}
//-- Sequence để tạo ID
//CREATE SEQUENCE AUTO_TRADE_SEQ START WITH 1 INCREMENT BY 1;
//
//        -- Bảng
//CREATE TABLE AUTO_TRADE_ORDERS (
//        ID NUMBER PRIMARY KEY,
//        QUOTE_ID VARCHAR2(100),
//CUSTODY_CD VARCHAR2(50),
//ACCT_NO VARCHAR2(50),
//SYMBOL VARCHAR2(20),
//QTTY_AMOUNT NUMBER,
//INVEST_AMOUNT VARCHAR2(100),
//STATUS VARCHAR2(20),
//INVEST_CYCLE VARCHAR2(20),
//INVEST_DAY VARCHAR2(20),
//ORDER_TIME VARCHAR2(20)
//);