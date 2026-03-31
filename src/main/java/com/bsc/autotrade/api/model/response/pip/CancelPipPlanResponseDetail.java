package com.bsc.autotrade.api.model.response.pip;

import com.bsc.autotrade.api.model.response.AbstractResponseDetail;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CancelPipPlanResponseDetail extends AbstractResponseDetail {
    private String quoteId;
    private String status;      // CANCELLED / PAUSED
}