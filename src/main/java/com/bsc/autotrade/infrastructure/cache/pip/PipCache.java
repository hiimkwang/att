package com.bsc.autotrade.infrastructure.cache.pip;


import com.bsc.autotrade.constant.Enum.OrderType;
import com.bsc.autotrade.infrastructure.cache.ICache;
import com.bsc.autotrade.infrastructure.cache.hazelcast.HazelcastCacheManager;
import com.bsc.autotrade.model.Quote;
import com.hazelcast.map.IMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component("pipCache")
@Slf4j
public class PipCache implements ICache {


    @Autowired
    HazelcastCacheManager hazelcastCacheManager;

    @Override
    public IMap<String, Map<String, Quote>> getOrderMapByType(OrderType orderType) {
        return hazelcastCacheManager.getOrderCache(orderType.name());

    }

    @Override
    public void putOrderMap(OrderType orderType, String key, Quote quote) {
        try {
            IMap<String, Map<String, Quote>> cache = getOrderMapByType(orderType);
            cache.lock(key);
            try {
                Map<String, Quote> orderInfos = cache.getOrDefault(key, new HashMap<String, Quote>());
                orderInfos.put(quote.getQuoteId(), quote);
                cache.put(key, orderInfos);
            } finally {
                cache.unlock(key);
            }
        } catch (Exception e) {
            log.error("Cannot put order with quoteid=" + quote.getQuoteId() + " to cache. Exxception ===>"
                    + e.getMessage(), e);
        }

    }

    @Override
    public void putAllOrderMapBySymbol(OrderType orderType, String symbol, Map<String, Quote> quotes) {

        IMap<String, Map<String, Quote>> cache = getOrderMapByType(orderType);
        cache.lock(symbol);
        try {
            Map<String, Quote> orderInfos = cache.get(symbol);
            if (orderInfos == null) {
                orderInfos = new HashMap<String, Quote>();
            }
            orderInfos.putAll(quotes); // Thêm nhiều báo giá cùng một lúc
            cache.put(symbol, orderInfos);
        } finally {
            cache.unlock(symbol);
        }
    }

    @Override
    public void putAllOrderMapByTime(OrderType orderType, Map<String, Map<String, Quote>> scheduleMap) {
        IMap<String, Map<String, Quote>> cache = getOrderMapByType(orderType);

        for (Map.Entry<String, Map<String, Quote>> entry : scheduleMap.entrySet()) {
            String timeKey = entry.getKey();
            Map<String, Quote> newQuotes = entry.getValue();

            cache.lock(timeKey);
            try {
                Map<String, Quote> existingQuotes = cache.get(timeKey);
                if (existingQuotes == null) {
                    existingQuotes = new HashMap<>();
                }

                // Gộp vào (nếu cùng quoteId sẽ bị ghi đè)
                existingQuotes.putAll(newQuotes);
                cache.put(timeKey, existingQuotes);

            } finally {
                cache.unlock(timeKey);
            }
        }
    }

    @Override
    public void removeOrderMap(OrderType orderType, String symbol, String quoteId) {
        IMap<String, Map<String, Quote>> cache = getOrderMapByType(orderType);
        cache.lock(symbol);
        try {
            Map<String, Quote> orderInfos = cache.get(symbol);
            if (orderInfos != null) {
                orderInfos.remove(quoteId);
                cache.put(symbol, orderInfos); // Cập nhật dữ liệu trong cache
            }

        } finally {
            cache.unlock(symbol);
        }
    }

    @Override
    public void updateOrderCacheStatus(OrderType orderType, String key, String quoteId, String status) {
        IMap<String, Map<String, Quote>> cache = getOrderMapByType(orderType);
        cache.lock(key);
        try {
            Map<String, Quote> orderInfos = cache.get(key);
            if (orderInfos != null) {
                Quote quote = orderInfos.get(quoteId);
                if (quote != null) {
                    // Thay đổi trường status của đối tượng Quote
                    quote.setStatus(status);
                    // Cập nhật dữ liệu trong cache
                    orderInfos.put(quoteId, quote);
                    cache.put(key, orderInfos);
                }
            }
        } finally {
            cache.unlock(key);
        }
    }

    @Override
    public void putMarket(OrderType orderType, String key, Object object) {

    }

    @Override
    public IMap<String, Object> getMarket(OrderType orderType) {
        return null;
    }

    @Override
    public synchronized void removeAllOrderBySymbol(OrderType orderType, String symbol) {
        IMap<String, Map<String, Quote>> cache = getOrderMapByType(orderType);
        cache.lock(symbol);
        try {
            Map<String, Quote> orderInfos = cache.get(symbol);
            if (orderInfos != null) {
                orderInfos.clear(); // Xóa tất cả các giá trị tương ứng với symbol
                cache.put(symbol, orderInfos); // Cập nhật dữ liệu trong cache
            }

        } finally {
            cache.unlock(symbol);
        }
    }

    @Override
    public void clearAllMap() {
        log.info("Clear all order map");
        hazelcastCacheManager.removeCache("STO", false);
        hazelcastCacheManager.removeCache("SEO", false);
        hazelcastCacheManager.removeCache("TPSL", false);

    }

    @Override
    public Quote getQuoteByQuoteId(String quoteId, OrderType orderType, String symbol) {
        Map<String, Quote> orderInfos = getOrderMapByType(orderType).get(symbol);
        if (orderInfos != null) {
            return orderInfos.get(quoteId);
        }
        return null;

    }

}
