package com.bsc.autotrade.modules.execution.routing;

import com.bsc.autotrade.api.model.RequestWrapper;
import com.bsc.autotrade.api.model.ValidationResult;
import com.bsc.autotrade.api.model.WrapperEnity;

public interface IHandlerProcess {
    void initData();
    WrapperEnity processRequest(WrapperEnity enity);
    ValidationResult validateOrder(RequestWrapper request, boolean checkFlag);

}
