package com.bsc.autotrade.api.model.response.sip;

import com.bsc.autotrade.api.model.response.AbstractResponseDetail;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SipResponseDetail extends AbstractResponseDetail {
    private String quoteId;

}
