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
public class DeleteUserPortfoliosRequestDetail extends AbstractRequestDetail {
    private String acctNo;
    private String custodyCd;
    private String custId;
    private String portfolioId;
}