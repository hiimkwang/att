package com.bsc.autotrade.modules.sip.service;

import com.bsc.autotrade.api.factory.EnityFactory;
import com.bsc.autotrade.api.model.RequestWrapper;
import com.bsc.autotrade.api.model.ResponseWrapper;
import com.bsc.autotrade.api.model.request.sip.GetSipPlanRequestDetail;
import com.bsc.autotrade.api.model.response.sip.GetSipCampaignResponseDetail;
import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.model.Quote;
import com.bsc.autotrade.modules.sip.repository.SipPlanRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class GetSipPlanService {
    @Autowired
    private SipPlanRepository sipPlanRepository;

    @Autowired
    EnityFactory enityFactory;

    public ResponseWrapper process(RequestWrapper request) {
        log.info("process GetSipPlanService: " + request.toString());
        ResponseWrapper response = null;
        GetSipPlanRequestDetail detail = (GetSipPlanRequestDetail) request.getDetail();

        String errorCode = "0";

        List<Quote> quotes = sipPlanRepository.findByAcctNos(detail.getAcctNos());

        if (quotes.size() >= 0) {
            response = enityFactory.successedResponseEnity(request.getMsgType());
            GetSipCampaignResponseDetail responseDetail = (GetSipCampaignResponseDetail) response.getDetail();
            responseDetail.setQuotes(quotes);
        } else {
            enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.BAD_REQUEST, CommonConstants.ErrorMessages.BAD_REQUEST, "");
            log.error("Error getData Autotrade order, acctnos: " + detail.getAcctNos().toString() + ". DB issue, errorCode: "
                    + errorCode);

        }
        return response;
    }
}
