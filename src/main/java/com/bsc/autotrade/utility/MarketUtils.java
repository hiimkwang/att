package com.bsc.autotrade.utility;

import com.bsc.autotrade.infrastructure.cache.LocalCache;
import com.bsc.autotrade.model.Instrument;
import com.bsc.autotrade.model.TickSize;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collection;

@Service
@Slf4j
public class MarketUtils {

    public BigDecimal getTickSize(String symbol, BigDecimal currentPrice) {
        try {
            Instrument instrument = LocalCache.instrumentMap.get(symbol);
            if (instrument == null) return new BigDecimal("100");

            String rawExchange = instrument.getExchange();
            String exchangeKey = mapExchangeToCacheKey(rawExchange);

            if (exchangeKey == null) return new BigDecimal("100");

            Collection<TickSize> tickSizes = LocalCache.ticksizeMap.get(exchangeKey);

            if (tickSizes != null && !tickSizes.isEmpty()) {
                for (TickSize ts : tickSizes) {
                    if (currentPrice.compareTo(ts.getFromPrice()) >= 0 &&
                            (ts.getToPrice() == null || currentPrice.compareTo(ts.getToPrice()) < 0)) {
                        return new BigDecimal(ts.getTickSize());
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error getting tick size for symbol: " + symbol, e);
        }
        return new BigDecimal("100");
    }

    private String mapExchangeToCacheKey(String rawExchange) {
        if (rawExchange == null) return "";
        String ex = rawExchange.trim().toUpperCase();
        if ("STO".equals(ex)) return "HSX";   // HOSE
        if ("STX".equals(ex)) return "HNX";   // HNX
        if ("UPX".equals(ex)) return "UPCOM"; // UPCOM
        return ex;
    }


    public long getLotSize(String symbol) {
 //       Instrument instrument = LocalCache.instrumentMap.get(symbol);
//        if (instrument != null && instrument.getLotSize() != null && instrument.getLotSize() > 0) {
//            return instrument.getLotSize();
//        }
        return 100L; // Mặc định chuẩn thị trường hiện tại
    }
}
