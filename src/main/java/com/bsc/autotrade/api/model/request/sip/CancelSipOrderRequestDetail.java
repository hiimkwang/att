package com.bsc.autotrade.api.model.request.sip;

import com.bsc.autotrade.api.model.request.AbstractRequestDetail;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString(includeFieldNames = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CancelSipOrderRequestDetail extends AbstractRequestDetail {
    private String quoteId;
}