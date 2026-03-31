package com.bsc.autotrade.listener.adapter;

import com.bsc.autotrade.listener.adapter.model.MarketInfo;
import com.bsc.autotrade.data.SyncMarketInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.bsc.autotrade.constant.CommonConstants.*;
import static com.bsc.autotrade.infrastructure.cache.LocalCache.sessionMap;

@Component
@Slf4j
public class MarketInfoListener {

    @Autowired
    SyncMarketInfo syncMarketInfo;

    public void processMarketInfo(MarketInfo marketInfo) {
        if (marketInfo == null || marketInfo.getMarketcode() == null || marketInfo.getMarketstatus() == null) {
            return;
        }

        String marketCode = marketInfo.getMarketcode();
        String marketStatus = marketInfo.getMarketstatus();

        if (marketCode.equalsIgnoreCase(EXCHANGE_HOSE) ||
                marketCode.equalsIgnoreCase(EXCHANGE_HNX) ||
                marketCode.equalsIgnoreCase(EXCHANGE_UPCOM) ||
                marketCode.equalsIgnoreCase(EXCHANGE_STO) ||
                marketCode.equalsIgnoreCase(EXCHANGE_STX) ||
                marketCode.equalsIgnoreCase(EXCHANGE_UPX)) {

            String currentStatus = sessionMap.get(marketCode);

            if (!marketStatus.equalsIgnoreCase(currentStatus)) {
                log.info("Market Status Changed =========================> EXCHANGE: {}", marketCode);
                log.info("Old session: [{}] ---> New session: [{}]", currentStatus, marketStatus);
                sessionMap.put(marketCode, marketStatus);
                syncMarketInfo.process(marketInfo);
            }
        }
    }
}