package com.bsc.autotrade.api.model.request.sip;

import com.bsc.autotrade.api.model.request.AbstractRequestDetail;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Setter
@Getter
@ToString(includeFieldNames = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SipRequestDetail extends AbstractRequestDetail {
    private String quoteId;
    private String custodyCd;       //tai khoan
    private String acctNo;          //tieu khoan
    private String custId;
    private String acctType;
    private String symbol;
    private String action;
    private BigDecimal investAmount;
    private boolean oddLotAllow;
    private String investCycle ;        // Chu kỳ: "daily" (Hàng ngày), "weekly" (Hàng tuần), "monthly" (Hàng tháng)
    private String investDay;           //Ngay dat lenh
    private String orderTime;           //THoi gian day lenh
    private String createDate;
    private String ipAddress;
    private String otauthType;
    private String deviceType;
    private String deviceId;
}