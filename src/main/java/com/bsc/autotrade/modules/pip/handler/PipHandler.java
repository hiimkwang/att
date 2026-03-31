package com.bsc.autotrade.modules.pip.handler;

import com.bsc.autotrade.api.model.RequestWrapper;
import com.bsc.autotrade.api.model.ValidationResult;
import com.bsc.autotrade.api.model.WrapperEnity;
import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.constant.Enum.OrderType;
import com.bsc.autotrade.modules.execution.repository.OrderRepository;
import com.bsc.autotrade.modules.execution.routing.IHandlerProcess;
import com.bsc.autotrade.modules.execution.routing.RequestHandler;
import com.bsc.autotrade.modules.execution.service.GetOrderHistService;
import com.bsc.autotrade.modules.pip.service.PipService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequestHandler(CommonConstants.DetailTypes.PIP)
public class PipHandler implements IHandlerProcess {
    @Autowired
    PipService pipService;
    @Autowired
    OrderRepository orderRepository;
    @Override
    public void initData() {
        orderRepository.initOrder(OrderType.PIP);
    }

    @Override
    public WrapperEnity processRequest(WrapperEnity enity) {
        RequestWrapper request = enity.getRequest();
        enity.setResponse(pipService.process(request));
        return enity;
    }

    @Override
    public ValidationResult validateOrder(RequestWrapper request, boolean checkFlag) {
        return null;
    }

}
