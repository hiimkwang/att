package com.bsc.autotrade.modules.execution.routing;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class RouteController {

    @Autowired
    private final HandlerMapping handlerMapping;

    public RouteController(HandlerMapping handlerMapping) {
        this.handlerMapping = handlerMapping;
    }

    public IHandlerProcess getRouteHandler(String key) {
        return handlerMapping.getHandler(key);
    }
}
