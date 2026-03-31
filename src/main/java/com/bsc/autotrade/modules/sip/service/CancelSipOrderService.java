package com.bsc.autotrade.modules.sip.service;

import com.bsc.autotrade.api.factory.EnityFactory;
import com.bsc.autotrade.api.model.RequestWrapper;
import com.bsc.autotrade.api.model.ResponseWrapper;
import com.bsc.autotrade.api.model.request.sip.CancelSipOrderRequestDetail;
import com.bsc.autotrade.api.model.response.sip.CancelSipOrderResponseDetail;
import com.bsc.autotrade.infrastructure.cache.OrderCache;
import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.constant.Enum.OrderType;
import com.bsc.autotrade.model.Quote;
import com.bsc.autotrade.modules.sip.repository.SipPlanRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static com.bsc.autotrade.utility.GenerateData.genKeyCache;

@Service
@Slf4j
public class CancelSipOrderService {
    @Autowired
    private SipPlanRepository sipPlanRepository;

    @Autowired
    EnityFactory enityFactory;

    @Autowired
    OrderCache orderCache;

    public ResponseWrapper process(RequestWrapper request) {
        log.info("process CancelPipOrderService: " + request.toString());
        ResponseWrapper response = null;
        CancelSipOrderRequestDetail detail = (CancelSipOrderRequestDetail) request.getDetail();

        String errorCode = "0";

        Quote quote = sipPlanRepository.findByQuoteId(detail.getQuoteId());
        if (quote!=null){
            // 1.Remove cache
            orderCache.removeOrderMap(OrderType.SIP, genKeyCache(quote.getInvestCycle(), quote.getInvestDay(), quote.getOrderTime()), quote.getQuoteId());
            // 2.persistent to DB
            sipPlanRepository.deleteByQuoteId(quote.getQuoteId());
            response = enityFactory.successedResponseEnity(request.getMsgType());
            CancelSipOrderResponseDetail responseDetail = (CancelSipOrderResponseDetail) response.getDetail();
            responseDetail.setQuoteId(quote.getQuoteId());
        }else {
            enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.BAD_REQUEST, CommonConstants.ErrorMessages.BAD_REQUEST, "");
            log.error("Error cencel order, quoteid: " + detail.getQuoteId() + ". DB issue, errorCode: "
                    + errorCode);

        }
        return response;
    }
}
