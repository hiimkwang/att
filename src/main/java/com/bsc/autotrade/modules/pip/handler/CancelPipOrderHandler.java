package com.bsc.autotrade.modules.pip.handler;

import com.bsc.autotrade.api.factory.EnityFactory;
import com.bsc.autotrade.api.model.RequestWrapper;
import com.bsc.autotrade.api.model.ValidationResult;
import com.bsc.autotrade.api.model.WrapperEnity;
import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.infrastructure.cache.ICache;
import com.bsc.autotrade.modules.execution.routing.IHandlerProcess;
import com.bsc.autotrade.modules.execution.routing.RequestHandler;
import com.bsc.autotrade.modules.pip.service.CancelPipOrderService;
import com.bsc.autotrade.modules.sip.service.CancelSipOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;


@Component
@Slf4j
@RequestHandler(CommonConstants.DetailTypes.CANCEL_PIP)
public class CancelPipOrderHandler implements IHandlerProcess {
    @Autowired
    EnityFactory enityFactory;
    @Autowired
    @Qualifier("orderCache")
    ICache orderCache;

    @Autowired
    CancelPipOrderService cancelPipOrderService;

    @Override
    public void initData() {

    }

    @Override
    public WrapperEnity processRequest(WrapperEnity enity) {
        RequestWrapper request = enity.getRequest();
        enity.setResponse(cancelPipOrderService.process(request));
        return enity;
    }


    @Override
    public ValidationResult validateOrder(RequestWrapper request, boolean checkFlag) {
        return new ValidationResult();
    }


}
