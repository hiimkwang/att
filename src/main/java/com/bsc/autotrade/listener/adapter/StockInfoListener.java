package com.bsc.autotrade.listener.adapter;


import com.bsc.autotrade.infrastructure.cache.ICache;
import com.bsc.autotrade.constant.Enum.OrderType;
import com.bsc.autotrade.listener.adapter.model.StockInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class StockInfoListener {
    @Autowired
    @Qualifier("stockInfoCache")
    ICache stockInfoCache;

    public void processStockInfo(StockInfo stockInfo) {
        {
            log.debug("Process stockInfo: " + stockInfo.toString());
            stockInfoCache.putMarket(OrderType.STOCKINFO, stockInfo.getSymbol(), stockInfo);
        }
    }

}