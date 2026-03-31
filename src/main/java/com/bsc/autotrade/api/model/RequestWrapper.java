package com.bsc.autotrade.api.model;

import com.bsc.autotrade.api.model.request.GetOrderHistequestDetail;
import com.bsc.autotrade.api.model.request.IRequestDetail;
import com.bsc.autotrade.api.model.request.RetryOrderRequestDetail;
import com.bsc.autotrade.api.model.request.pip.*;
import com.bsc.autotrade.api.model.request.sip.CancelSipOrderRequestDetail;
import com.bsc.autotrade.api.model.request.sip.GetSipPlanRequestDetail;
import com.bsc.autotrade.api.model.request.sip.SipRequestDetail;
import com.bsc.autotrade.constant.CommonConstants;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonSubTypes.Type;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString(includeFieldNames = true)
public class RequestWrapper {
    private String requestId;
    private String msgType;
    @JsonSubTypes(value = {@Type(value = SipRequestDetail.class, name = CommonConstants.DetailTypes.SIP),
            @Type(value = GetSipPlanRequestDetail.class, name = CommonConstants.DetailTypes.GET_PLAN_SIP),
            @Type(value = CancelSipOrderRequestDetail.class, name = CommonConstants.DetailTypes.CANCEL_SIP),

            @Type(value = GetOrderHistequestDetail.class, name = CommonConstants.DetailTypes.GET_ORDER_HIST),
            @Type(value = RetryOrderRequestDetail.class, name = CommonConstants.DetailTypes.RETRY_ORDER),

            @Type(value = PipPlanRequestDetail.class, name = CommonConstants.DetailTypes.PIP),
            @Type(value = GetPipPlansRequestDetail.class, name = CommonConstants.DetailTypes.GET_PLAN_PIP),
            @Type(value = CancelPipPlanRequestDetail.class, name = CommonConstants.DetailTypes.CANCEL_PIP),
            @Type(value = CreateUserPortfolioRequestDetail.class, name = CommonConstants.DetailTypes.CREATE_USER_PORFOLIO),
            @Type(value = GetUserPortfoliosRequestDetail.class, name = CommonConstants.DetailTypes.GET_USER_PORFOLIO),
            @Type(value = DeleteUserPortfoliosRequestDetail.class, name = CommonConstants.DetailTypes.DELETE_USER_PORFOLIO)})
    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXTERNAL_PROPERTY, property = CommonConstants.Fields.TYPE, visible = true)
    private IRequestDetail detail;
}
