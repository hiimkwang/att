package com.bsc.autotrade.infrastructure.cache.hazelcast;

import com.bsc.autotrade.model.Quote;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.map.IMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class HazelcastCacheManager {

	@Autowired
	private HazelcastInstance hazelcastInstance;

	public <K, V> void putCache(String cacheName, K key, V value) {
		IMap<K, V> cache = hazelcastInstance.getMap(cacheName);
		cache.put(key, value);
	}

	public <K, V> V getCacheValue(String cacheName, K key) {
		IMap<K, V> cache = hazelcastInstance.getMap(cacheName);
		return cache.get(cache);
	}

	public IMap<String, Map<String, Quote>> getOrderCache(String cacheName) {
		return hazelcastInstance.getMap(cacheName);

	}
	public IMap<String, Object> getMarketCache(String cacheName) {
		return hazelcastInstance.getMap(cacheName);

	}

	public <K> void removeCache(String cacheName, boolean destroy) {
	    IMap<K, ?> cache = hazelcastInstance.getMap(cacheName);
	    if (destroy) {
	        cache.destroy();
	    } else {
	        cache.clear();
	    }
	}

}