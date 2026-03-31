package com.bsc.autotrade.modules.pip.service;

import com.bsc.autotrade.api.factory.EnityFactory;
import com.bsc.autotrade.api.model.RequestWrapper;
import com.bsc.autotrade.api.model.ResponseWrapper;
import com.bsc.autotrade.api.model.request.pip.CancelPipPlanRequestDetail;
import com.bsc.autotrade.api.model.response.pip.CancelPipPlanResponseDetail;
import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.constant.Enum.OrderType;
import com.bsc.autotrade.infrastructure.cache.OrderCache;
import com.bsc.autotrade.model.Quote;
import com.bsc.autotrade.modules.pip.repository.PipPlanRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static com.bsc.autotrade.utility.GenerateData.genKeyCache;

@Service
@Slf4j
public class CancelPipOrderService {
    @Autowired
    private PipPlanRepository pipPlanRepository;

    @Autowired
    EnityFactory enityFactory;

    @Autowired
    OrderCache orderCache;

    public ResponseWrapper process(RequestWrapper request) {
        log.info("process CancelPipOrderService: " + request.toString());
        ResponseWrapper response = null;
        CancelPipPlanRequestDetail detail = (CancelPipPlanRequestDetail) request.getDetail();

        String errorCode = "0";

        Quote quote = pipPlanRepository.findByQuoteId(detail.getQuoteId());
        if (quote!=null){
            // 1.Remove cache
            orderCache.removeOrderMap(OrderType.PIP, genKeyCache(quote.getInvestCycle(), quote.getInvestDay(), quote.getOrderTime()), quote.getQuoteId());
            // 2.persistent to DB
            pipPlanRepository.deleteByQuoteId(quote.getQuoteId());
            response = enityFactory.successedResponseEnity(request.getMsgType());
            CancelPipPlanResponseDetail responseDetail = (CancelPipPlanResponseDetail) response.getDetail();
            responseDetail.setQuoteId(quote.getQuoteId());
            responseDetail.setStatus("C");
        }else {
            enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.BAD_REQUEST, CommonConstants.ErrorMessages.BAD_REQUEST, "");
            log.error("Error cencel order, quoteid: " + detail.getQuoteId() + ". DB issue, errorCode: "
                    + errorCode);

        }
        return response;
    }
}
