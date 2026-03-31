package com.bsc.autotrade.common;

import com.bsc.autotrade.data.CommonRepository;
import com.bsc.autotrade.infrastructure.cache.ICache;
import com.bsc.autotrade.infrastructure.cache.LocalCache;
import com.bsc.autotrade.modules.execution.routing.HandlerMapping;
import com.bsc.autotrade.modules.execution.routing.IHandlerProcess;
import com.bsc.autotrade.modules.pip.repository.PipPlanRepository;
import com.bsc.autotrade.modules.sip.repository.SipPlanRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CwdProcessor {

    @Autowired
    @Qualifier("stockInfoCache")
    ICache stockInfoCache;

    @Autowired
    @Qualifier("orderCache")
    ICache orderCache;

    @Autowired
    HandlerMapping handlerMapping;

    @Autowired
    SipPlanRepository sipPlanRepository;

    @Autowired
    PipPlanRepository pipPlanRepository;


    @Autowired
    CommonRepository commonRepository;

    public void processCWD() {
        log.info("==================================================================");
        log.info("Process CWD");
        log.info("==================================================================");

        log.info("Clear cache data: Local cache, Order cache (CacheImpl)");
        LocalCache.clearLocalCache();
        orderCache.clearAllMap();
        stockInfoCache.clearAllMap();

//        log.info("Init session for all exchange");
        /*commonRepository.UpdateSession(CommonConstants.EXCHANGE_HNX, CommonConstants.BEFOR_CNT_EX_CODE);
        commonRepository.UpdateSession(CommonConstants.EXCHANGE_UPCOM, CommonConstants.BEFOR_CNT_EX_CODE);
        commonRepository.UpdateSession(CommonConstants.EXCHANGE_HSX, CommonConstants.BEFOR_OPEN_EX_CODE);*/

        log.info("Init common data cache");
        commonRepository.InitCommonData();


        log.info("Process order table after CWD");
        sipPlanRepository.processUpdateDataAffterCwd();
        pipPlanRepository.processUpdateDataAffterCwd();

        log.info("Init order from DB");
        for (IHandlerProcess orderHandler : handlerMapping.getAllHandlerMap().values()) {
            orderHandler.initData();
        }
        log.info("==================================================================");
        log.info("Finish Process CWD");
        log.info("==================================================================");
    }

}
