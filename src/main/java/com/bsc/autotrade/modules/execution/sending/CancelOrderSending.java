package com.bsc.autotrade.modules.execution.sending;

import com.bsc.autotrade.model.Quote;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CancelOrderSending {
    ObjectMapper mapper = new ObjectMapper();


    public String cancelOrder(Quote quote) {
        try {


        } catch (Exception e) {
            log.error("Exception CancelOrder with quoteid: " + quote.getQuoteId() + "|| Error:" + e.getMessage(), e);
        }
        return "";
    }


}