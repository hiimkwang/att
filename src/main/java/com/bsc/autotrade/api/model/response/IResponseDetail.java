package com.bsc.autotrade.api.model.response;

import com.bsc.autotrade.api.model.response.pip.*;
import com.bsc.autotrade.api.model.response.sip.CancelSipOrderResponseDetail;
import com.bsc.autotrade.api.model.response.sip.GetSipCampaignResponseDetail;
import com.bsc.autotrade.api.model.response.sip.SipResponseDetail;
import com.bsc.autotrade.constant.CommonConstants;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonSubTypes(value = {
        @JsonSubTypes.Type(value = SipResponseDetail.class, name = CommonConstants.DetailTypes.SIP),
        @JsonSubTypes.Type(value = CancelSipOrderResponseDetail.class, name = CommonConstants.DetailTypes.CANCEL_SIP),
        @JsonSubTypes.Type(value = GetSipCampaignResponseDetail.class, name = CommonConstants.DetailTypes.GET_PLAN_SIP),
        @JsonSubTypes.Type(value = GetOrderHistResponseDetail.class, name = CommonConstants.DetailTypes.GET_ORDER_HIST),
        @JsonSubTypes.Type(value = RetryOrderResponseDetail.class, name = CommonConstants.DetailTypes.RETRY_ORDER),
        @JsonSubTypes.Type(value = PipResponseDetail.class, name = CommonConstants.DetailTypes.PIP),
        @JsonSubTypes.Type(value = GetPipPlansResponseDetail.class, name = CommonConstants.DetailTypes.GET_PLAN_PIP),
        @JsonSubTypes.Type(value = CancelPipPlanResponseDetail.class, name = CommonConstants.DetailTypes.CANCEL_PIP),
        @JsonSubTypes.Type(value = CreateUserPortfolioResponseDetail.class, name = CommonConstants.DetailTypes.CREATE_USER_PORFOLIO),
        @JsonSubTypes.Type(value = GetPortfoliosResponseDetail.class, name = CommonConstants.DetailTypes.GET_USER_PORFOLIO),
        @JsonSubTypes.Type(value = DeleteUserPortfoliosResponseDetail.class, name = CommonConstants.DetailTypes.DELETE_USER_PORFOLIO)
})
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = CommonConstants.Fields.TYPE)
public interface IResponseDetail {
}
