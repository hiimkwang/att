package com.bsc.autotrade.model;

import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Setter
@Getter
@ToString(includeFieldNames = true)
@Builder
@AllArgsConstructor
public class Quote implements Serializable, Cloneable {
    private static final long serialVersionUID = 1L;
    private String quoteId;
    private String custodyCd;       //tai khoan
    private String acctNo;          //tieu khoan
    private String custId;
    private String acctType;
    private String symbol;
    private long qttyAmount;
    private BigDecimal investAmount;
    private BigDecimal topUpAmount;
    private String status;
    private String investCycle;        // Chu kỳ: "daily" (Hàng ngày), "weekly" (Hàng tuần), "monthly" (Hàng tháng)
    private String investDay;           //Ngay dat lenh
    private String orderTime;           //THoi gian day lenh
    private Long activationCount;
    private String expectedNextDate;
    private String clordId;//For use in FIX
    private String side;
    private Long qtty;
    private BigDecimal price;
    private String classcd;
    private String priceType;
    private BigDecimal activePrice;
    private String tradeId;
    private String subStatus;
    private String createDate;
    private String lastChange;
    private String orderStartDate;
    private String nextProcessDate;
    private BigDecimal priceCE;
    private BigDecimal priceFL;
    //private List<String> orderList;
    private String errCode;
    private String errMsg;
    private String ipAddress;
    private String otauthType;
    private String deviceType;
    private String deviceId;
    private boolean isRetry;
    private String orderId;
    private boolean oddLotAllow;
    //DAnh cho PIP
    private String portfolioId;         // Mã danh mục (BSC10 hoặc danh mục tự tạo)
    private String portfolioName;         // Mã danh mục (BSC10 hoặc danh mục tự tạo)
    private List<String> restrictedStocks; // Danh sách chứng khoán hạn chế (FLC, ACB...)
    private boolean recurringRestructure; // Nếu investCycle = "ONCE", có đăng ký tái cơ cấu định kỳ không?
    private String restructureCycle;
    private String restructureDay;
    private String restructureTime;
    private List<String> listSymbol;
    private String pipPlanIdRef;
    private String nextProcessTime;
    private boolean restructureOrder;

    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

}
