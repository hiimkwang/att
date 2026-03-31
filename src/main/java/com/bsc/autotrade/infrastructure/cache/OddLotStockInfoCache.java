package com.bsc.autotrade.infrastructure.cache;

import com.bsc.autotrade.infrastructure.cache.hazelcast.HazelcastCacheManager;
import com.bsc.autotrade.constant.Enum.OrderType;
import com.bsc.autotrade.model.Quote;
import com.hazelcast.map.IMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component("oddLotStockInfoCache")
@Slf4j
public class OddLotStockInfoCache implements ICache {

    @Autowired
    HazelcastCacheManager hazelcastCacheManager;


    @Override
    public IMap<String, Map<String, Quote>> getOrderMapByType(OrderType orderType) {
        return null;
    }

    @Override
    public void putOrderMap(OrderType orderType, String quoteid, Quote quote) {

    }

    @Override
    public void putAllOrderMapBySymbol(OrderType orderType, String symbol, Map<String, Quote> quotes) {

    }

    @Override
    public void putAllOrderMapByTime(OrderType orderType, Map<String, Map<String, Quote>> scheduleMap) {

    }

    @Override
    public void removeOrderMap(OrderType orderType, String symbol, String quoteId) {

    }

    @Override
    public void removeAllOrderBySymbol(OrderType orderType, String symbol) {

    }

    @Override
    public Quote getQuoteByQuoteId(String quoteId, OrderType orderType, String symbol) {
        return null;
    }

    @Override
    public void clearAllMap() {
        log.info("ClearAllMap Market");
        hazelcastCacheManager.removeCache(OrderType.ODDLOTSTOCKINFO.name(), false);
    }

    @Override
    public void updateOrderCacheStatus(OrderType orderType, String symbol, String quoteId, String status) {

    }

    @Override
    public void putMarket(OrderType orderType, String key, Object value) {
        if (key == null || key.isEmpty()) return;
        try {
            IMap<String, Object> cache = getMarket(orderType);

            cache.lock(key);
            try {
                cache.put(key, value);
            } finally {
                cache.unlock(key);
            }

        } catch (Exception e) {
            log.error("Cannot put market entry. orderType=" + orderType
                    + ", key=" + key + ". Exception => " + e.getMessage(), e);
        }
    }


    @Override
    public IMap<String, Object> getMarket(OrderType orderType) {
        return hazelcastCacheManager.getMarketCache(orderType.name());
    }

}
