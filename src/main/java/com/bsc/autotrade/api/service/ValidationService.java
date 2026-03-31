package com.bsc.autotrade.api.service;

import com.bsc.autotrade.api.model.ValidationResult;
import com.bsc.autotrade.infrastructure.cache.ICache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.List;


@Slf4j
@Component
public class ValidationService {

    @Autowired
    @Qualifier("orderCache")
    ICache orderCache;


    public  ValidationResult sessionValidator(String exchange, List<String> validSessions) {
       /* ValidationResult result = new ValidationResult();
        String session = (String) marketInfoCache.get("", exchange, true);
        boolean isactive = false;

        if (validSessions == null) {
            validSessions = new ArrayList<>();
        }

        // chi dat trong phien lien tuc
        if ((exchange != null && exchange.equalsIgnoreCase(CommonConstants.MarketCode.HOSE))
                && validSessions.contains(session)) {
            isactive = true;
        } else if ((exchange != null && exchange.equalsIgnoreCase(CommonConstants.MarketCode.HNX))
                && validSessions.contains(session)) {
            isactive = true;
        }  else if ((exchange != null && exchange.equalsIgnoreCase(CommonConstants.MarketCode.UPCOM))
                && validSessions.contains(session)) {
            isactive = true;
        }
        if (!isactive) {
            String logData = "Wrong Session. Exchange: " + exchange + ". Session: " + session;
            log.warn(logData);
            result.setEc(CommonConstants.ErrorCodes.INVALID_SESSION);
            result.setEm(logData);
        }

        return result;*/
        return null;
    }


    public ValidationResult dbValidator(String classcd, String symbol, String accountId){
        ValidationResult result = new ValidationResult();
        /*Map<Object, Object> keyValues = orderCache.getAllKeyValues(getCacheFromClassCD(classcd));
        for (Map.Entry<Object, Object> entry : keyValues.entrySet()) {
            Quote quote = (Quote) entry.getValue();
            if(quote.getSymbol().equalsIgnoreCase(symbol) && quote.getAccountId().equalsIgnoreCase(accountId)){
                result.setEc(CommonConstants.ErrorCodes.DUPLICATE_REQUEST);
                result.setEm(CommonConstants.ErrorMessages.DUPLICATE_REQUEST+" ["+symbol+"]");
                return result;
            }
        }*/
        return result;
    }

  /*  public static ValidationResult symbolValidator(String symbol) {
        ValidationResult result = new ValidationResult();
        Instrument instrument = LocalCache.instrumentMap.get(symbol);
        String logData = "";
        if (instrument == null) {
            result.setEc(ErrorCodes.INVALID_SYMBOL);
            logData = "Invalid symbol, do not have instrument with symbol: " + symbol;
            log.warn(logData);
            result.setEm(logData);
        } else {
            String halt = instrument.getHalt();
            if (!"N".equalsIgnoreCase(halt)) {
                result.setEc(ErrorCodes.HALT_SYMBOL);
                logData = "Halt symbol! Symbol: " + symbol;
                log.warn(logData);
                result.setEm(logData);
            }
        }
        return result;
    }*/

}
