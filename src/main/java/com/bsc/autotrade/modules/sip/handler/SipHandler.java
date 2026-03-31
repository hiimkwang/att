package com.bsc.autotrade.modules.sip.handler;

import com.bsc.autotrade.api.factory.EnityFactory;
import com.bsc.autotrade.api.model.RequestWrapper;
import com.bsc.autotrade.api.model.ValidationResult;
import com.bsc.autotrade.api.model.WrapperEnity;
import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.constant.Enum.OrderType;
import com.bsc.autotrade.modules.sip.service.SipService;
import com.bsc.autotrade.modules.execution.repository.OrderRepository;
import com.bsc.autotrade.modules.execution.routing.IHandlerProcess;
import com.bsc.autotrade.modules.execution.routing.RequestHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequestHandler(CommonConstants.DetailTypes.SIP)
public class SipHandler implements IHandlerProcess {
    @Autowired
    EnityFactory enityFactory;

    @Autowired
    OrderRepository orderRepository;

    @Override
    public void initData() {
        orderRepository.initOrder(OrderType.SIP);
    }

    @Autowired
    SipService sipService;

    @Override
    public WrapperEnity processRequest(WrapperEnity enity) {
        RequestWrapper request = enity.getRequest();
        enity.setResponse(sipService.process(request));
        return enity;
    }

    @Override
    public ValidationResult validateOrder(RequestWrapper request, boolean checkFlag) {
        return null;
    }


}
