package com.bsc.autotrade.listener.adapter;


import com.bsc.autotrade.infrastructure.cache.ICache;
import com.bsc.autotrade.constant.Enum.OrderType;
import com.bsc.autotrade.listener.adapter.model.OddLotStockInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class OddLotStockInfoListener {
    @Autowired
    @Qualifier("oddLotStockInfoCache")
    ICache oddLotStockInfoCache;

    public void processOddLotStockInfo(OddLotStockInfo stockInfo) {
        {
            log.debug("Process oddLotStockInfo: " + stockInfo.toString());
            oddLotStockInfoCache.putMarket(OrderType.ODDLOTSTOCKINFO, stockInfo.getSymbol(), stockInfo);
        }
    }

}