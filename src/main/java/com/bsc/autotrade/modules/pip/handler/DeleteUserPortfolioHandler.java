package com.bsc.autotrade.modules.pip.handler;

import com.bsc.autotrade.api.model.RequestWrapper;
import com.bsc.autotrade.api.model.ValidationResult;
import com.bsc.autotrade.api.model.WrapperEnity;
import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.modules.execution.routing.IHandlerProcess;
import com.bsc.autotrade.modules.execution.routing.RequestHandler;
import com.bsc.autotrade.modules.pip.service.CreateUserPortfolioService;
import com.bsc.autotrade.modules.pip.service.DeleteUserPortfoliosService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequestHandler(CommonConstants.DetailTypes.DELETE_USER_PORFOLIO)
public class DeleteUserPortfolioHandler implements IHandlerProcess {
    @Autowired
    DeleteUserPortfoliosService deleteUserPortfoliosService;

    @Override
    public void initData() {

    }

    @Override
    public WrapperEnity processRequest(WrapperEnity enity) {
        RequestWrapper request = enity.getRequest();
        enity.setResponse(deleteUserPortfoliosService.process(request));
        return enity;
    }

    @Override
    public ValidationResult validateOrder(RequestWrapper request, boolean checkFlag) {
        return null;
    }

}
