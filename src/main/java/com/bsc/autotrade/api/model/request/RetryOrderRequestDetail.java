package com.bsc.autotrade.api.model.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString(includeFieldNames = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RetryOrderRequestDetail extends AbstractRequestDetail {
    private String orderId;
}