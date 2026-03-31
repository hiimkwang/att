package com.bsc.autotrade.modules.pip.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestructureHistoryEntity {
    private String historyId;      // ID dòng lịch sử
    private String planId;         // ID Plan
    private String custodyCd;
    private String acctNo;
    private String symbol;         // Mã CK
    private String orderId;        // Số hiệu lệnh (OrderId)
    private String clOrdId;        // Số hiệu lệnh (OrderId)
    private String side;           // Mua/Bán (BUY/SELL)
    private String executionDate;  // Ngày kích hoạt
    private long quantity;         // Khối lượng
    private BigDecimal price;      // Giá đặt
    private String status;         // Trạng thái (SENT, PENDING...)
    private String description;    // Nguyên nhân/Thông báo lỗi
    private long matchedQty;      // Khối lượng khớp
    private BigDecimal matchedPrice; // Giá khớp
}