package com.bsc.autotrade.api.model.response.pip;

import com.bsc.autotrade.api.model.response.AbstractResponseDetail;
import com.bsc.autotrade.model.Quote;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class GetPipPlansResponseDetail extends AbstractResponseDetail {
    private List<Quote> quotes;
}