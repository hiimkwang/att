package com.bsc.autotrade.api.model.response;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class RetryOrderResponseDetail extends AbstractResponseDetail {
    private String newOrderId;

}
