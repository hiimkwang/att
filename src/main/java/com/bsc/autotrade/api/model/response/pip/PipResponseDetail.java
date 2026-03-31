package com.bsc.autotrade.api.model.response.pip;

import com.bsc.autotrade.api.model.response.AbstractResponseDetail;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class PipResponseDetail extends AbstractResponseDetail {
    private String quoteId;

}
