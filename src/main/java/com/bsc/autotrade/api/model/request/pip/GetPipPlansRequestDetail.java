package com.bsc.autotrade.api.model.request.pip;

import com.bsc.autotrade.api.model.request.AbstractRequestDetail;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString(includeFieldNames = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class GetPipPlansRequestDetail extends AbstractRequestDetail {
    private String custodyCd;       //tai khoan
    private List<String> acctNos;          //danh sach tieu khoan
}
