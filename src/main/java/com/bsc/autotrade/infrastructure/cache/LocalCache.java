package com.bsc.autotrade.infrastructure.cache;


import com.bsc.autotrade.model.Instrument;
import com.bsc.autotrade.model.Quote;
import com.bsc.autotrade.model.TickSize;
import org.apache.commons.collections4.MultiValuedMap;
import org.apache.commons.collections4.multimap.ArrayListValuedHashMap;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;



@Component
public class LocalCache {
    public static Map<String, Instrument> instrumentMap = new HashMap<String, Instrument>();
    public static MultiValuedMap<String, TickSize> ticksizeMap = new ArrayListValuedHashMap<String, TickSize>();
    public static Map<String, Long> maxQttyMap = new HashMap<String, Long>();
    public static Map<String, String> sessionMap = new HashMap<>();


    public static String HSXSession = "BOPN";
    public static String HNXSession = "BCNT";
    public static String UPCOMSession = "BCNT";

    public static void clearLocalCache() {
        instrumentMap.clear();
        ticksizeMap.clear();
        maxQttyMap.clear();
    }



}
