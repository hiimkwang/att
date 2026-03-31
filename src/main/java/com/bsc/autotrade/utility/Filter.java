package com.bsc.autotrade.utility;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.bsc.autotrade.protocol.TransLogProtos.TransLog;
@Service
@Slf4j
public class Filter {
    public TransLog filter(TransLog trans) {
        String key = trans.getSymbol();
       /* if (key != null && !key.equalsIgnoreCase("")) {
            if (LocalCache.filterSymbolMap.containsKey(key)) {
                return trans;
            } else {
                return null;
            }

        }*/
        return null;
    }
}
