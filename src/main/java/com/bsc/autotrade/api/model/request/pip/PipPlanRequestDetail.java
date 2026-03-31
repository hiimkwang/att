package com.bsc.autotrade.api.model.request.pip;

import com.bsc.autotrade.api.model.request.AbstractRequestDetail;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@ToString(includeFieldNames = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PipPlanRequestDetail extends AbstractRequestDetail {
    private String quoteId;
    private String action;
    private String custodyCd;       //tai khoan
    private String acctNo;          //tieu khoan
    private String custId;
    private String acctType;
    private BigDecimal investAmount;
    private BigDecimal topUpAmount;
    private String portfolioId;         // Mã danh mục (BSC10 hoặc danh mục tự tạo)
    private List<String> restrictedStocks; // Danh sách chứng khoán hạn chế (FLC, ACB...)
    private boolean oddLotAllow;
    private String investCycle ;        // Chu kỳ: "weekly" (Hàng tuần), "monthly" (Hàng tháng), "once" (chỉ lần này)
    private String investDay;           //Ngay dat lenh
    private String orderTime;           //THoi gian day lenh
    private boolean recurringRestructure; // Nếu investCycle = "ONCE", có đăng ký tái cơ cấu định kỳ không?
    private String restructureCycle; // Thay cho investCycle trong RestructurePlanEntity
    private String restructureDay;   // Thay cho investDay
    private String restructureTime;  // Thay cho orderTime
    private String createDate;
    private String ipAddress;
    private String otauthType;
    private String deviceType;
    private String deviceId;

    private class RestructurePipRequestDetail {
        private String investCycle ;        // Chu kỳ: "weekly" (Hàng tuần), "monthly" (Hàng tháng), "once" (chỉ lần này)
        private String investDay;           //Ngay dat lenh
        private String orderTime;           //THoi gian day lenh
    }
}