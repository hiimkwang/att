package com.bsc.autotrade.modules.execution.handler;

import com.bsc.autotrade.api.model.RequestWrapper;
import com.bsc.autotrade.api.model.ValidationResult;
import com.bsc.autotrade.api.model.WrapperEnity;
import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.modules.execution.service.GetOrderHistService;
import com.bsc.autotrade.modules.execution.routing.IHandlerProcess;
import com.bsc.autotrade.modules.execution.routing.RequestHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequestHandler(CommonConstants.DetailTypes.GET_ORDER_HIST)
public class GetOrderHistHandler implements IHandlerProcess {
    @Autowired
    GetOrderHistService getOrderHistService;

    @Override
    public void initData() {

    }

    @Override
    public WrapperEnity processRequest(WrapperEnity enity) {
        RequestWrapper request = enity.getRequest();
        enity.setResponse(getOrderHistService.process(request));
        return enity;
    }

    @Override
    public ValidationResult validateOrder(RequestWrapper request, boolean checkFlag) {
        return null;
    }

}
