package com.bsc.autotrade.api.model.request.pip;

import com.bsc.autotrade.api.model.request.AbstractRequestDetail;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Setter
@Getter
@ToString(includeFieldNames = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateUserPortfolioRequestDetail extends AbstractRequestDetail {
    private String portfolioName;   // Tên danh mục tự đặt
    private List<String> symbols;   // Danh sách mã chứng khoán (Hệ thống tự chia đều tỷ trọng)
    private String note;            // Ghi chú (nếu có)
    private String custodyCd;       //tai khoan
    private String acctNo;          //tieu khoan
    private String custId;
}
