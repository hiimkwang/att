package com.bsc.autotrade.infrastructure.cache;

import com.bsc.autotrade.constant.Enum.OrderType;
import com.bsc.autotrade.model.Quote;
import com.hazelcast.map.IMap;

import java.util.Map;

public interface ICache {

    public IMap<String, Map<String, Quote>> getOrderMapByType(OrderType orderType);
    public void putOrderMap(OrderType orderType, String quoteid, Quote quote);
    public void putAllOrderMapBySymbol(OrderType orderType, String symbol, Map<String, Quote> quotes);
    public void putAllOrderMapByTime(OrderType orderType,  Map<String, Map<String, Quote>> scheduleMap);
    public void removeOrderMap(OrderType orderType, String symbol, String quoteId);
    public void removeAllOrderBySymbol(OrderType orderType, String symbol);
    public Quote getQuoteByQuoteId(String quoteId, OrderType orderType, String symbol);
    public void clearAllMap();
    public void updateOrderCacheStatus(OrderType orderType, String symbol, String quoteId, String status);
    public void putMarket(OrderType orderType, String key, Object object);
    public IMap<String, Object>  getMarket(OrderType orderType);
}
