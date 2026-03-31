package com.bsc.autotrade.infrastructure.cache;


import com.bsc.autotrade.data.CommonRepository;
import com.bsc.autotrade.modules.execution.routing.HandlerMapping;
import com.bsc.autotrade.modules.execution.routing.IHandlerProcess;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class InitData implements InitializingBean {
    @Autowired
    CommonRepository commonRepository;

    @Autowired
    HandlerMapping handlerMapping;

    @Autowired
    LocalCache localCache;

    @Override
    public void afterPropertiesSet() throws Exception {
        commonRepository.InitCommonData();

        //Init orders
        for (IHandlerProcess orderHandler : handlerMapping.getAllHandlerMap().values()) {
            orderHandler.initData();
        }
    }
}