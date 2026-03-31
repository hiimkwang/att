package com.bsc.autotrade.api.model.request.pip;

import com.bsc.autotrade.api.model.request.AbstractRequestDetail;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString(includeFieldNames = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CancelPipPlanRequestDetail extends AbstractRequestDetail {
    private String quoteId;      // ID của kế hoạch cần hủy
    private String custodyCd;       //tai khoan
    private String acctNo;          //tieu khoan
    private String custId;
}