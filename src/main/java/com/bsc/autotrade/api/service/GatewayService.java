package com.bsc.autotrade.api.service;

import com.bsc.autotrade.api.model.ResponseWrapper;
import com.bsc.autotrade.api.model.WrapperEnity;
import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.modules.execution.routing.IHandlerProcess;
import com.bsc.autotrade.modules.execution.routing.RouteController;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.bsc.autotrade.api.factory.EnityFactory;
@Service
@Slf4j
public class GatewayService {
    @Autowired
    EnityFactory enityFactory;

    @Autowired
    RouteController routeController;
    public ResponseWrapper process(String request) {

        log.info("Request: " + request.toString());
        WrapperEnity enity = null;
        try {

            enity = enityFactory.receiveRequest(request);
            if (!enity.isError()) {
                processEnity(enity);
            }

        } catch (Exception e) {
            log.error("", e);
            enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.INTERNAL_ERROR, e);
        }

        log.info("Respone: " + enity.getResponse().toString());

        return enity.getResponse();

    }


    private void processEnity(WrapperEnity enity) {
        String msgType = enity.getRequest().getMsgType();
        IHandlerProcess routeHandler = routeController.getRouteHandler(msgType);
        if (routeHandler != null) {
            routeHandler.processRequest(enity);
        } else {
            enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.INVALID_MSGTYPE, CommonConstants.ErrorMessages.INVALID_MSGTYPE, "");
        }
    }
}
