package com.bsc.autotrade.api.model.response.sip;

import com.bsc.autotrade.api.model.response.AbstractResponseDetail;
import com.bsc.autotrade.model.Quote;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class GetSipCampaignResponseDetail extends AbstractResponseDetail {
    private List<Quote> quotes;

}
