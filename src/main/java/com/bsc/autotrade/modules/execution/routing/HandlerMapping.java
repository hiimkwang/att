package com.bsc.autotrade.modules.execution.routing;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class HandlerMapping {
    private final Map<String, IHandlerProcess> handlerMap;

    public HandlerMapping(List<IHandlerProcess> IHandlerProcess) {
        handlerMap = new HashMap<>();
        for (IHandlerProcess iHandlerProcess : IHandlerProcess) {
            RequestHandler requestHandler = iHandlerProcess.getClass().getAnnotation(RequestHandler.class);
            if (requestHandler != null) {
                String key = requestHandler.value();
                handlerMap.put(key, iHandlerProcess);
            }
        }
    }

    public IHandlerProcess getHandler(String key) {
        return handlerMap.get(key);
    }

    public Map<String, IHandlerProcess> getAllHandlerMap() {
        return handlerMap;
    }

}