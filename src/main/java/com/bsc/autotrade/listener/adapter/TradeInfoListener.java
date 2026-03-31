//package com.bsc.autotrade.listener.adapter;
//
//
//import com.bsc.autotrade.cache.ICache;
//import com.bsc.autotrade.listener.adapter.model.TradeInfo;
//import com.bsc.autotrade.utility.GeneralCSV;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Component;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.LocalTime;
//import java.time.ZoneId;
//import java.time.format.DateTimeFormatter;
//import java.util.List;
//import java.util.Map;
//
//
//@Component
//@Slf4j
//public class TradeInfoListener {
//
//    @Autowired
//    @Qualifier("tradeInfoCache")
//    ICache tradeInfoCache;
//
//    @Autowired
//    GeneralCSV saveDataToCSV;
//    public static long deltaTime; // mili seconds
//    public static long gapTime;
//
//    @Value("${proptrader.write-file.enable}")
//    private boolean writeFileEnable;
//
//
//    @Value("${translog.delta.time}")
//    public void setDeltaTime(long value) {
//        deltaTime = value;
//    }
//
//    @Value("${translog.gap.time}")
//    public void setGapTime(long value) {
//        gapTime = value;
//    }
//
//
//    public void processTradeInfo(TradeInfo tradeInfo) {
//        log.debug("Process tradeInfo: " + tradeInfo.toString());
//        String symbol = tradeInfo.getSymbol();
//        tradeInfoCache.save("", symbol, tradeInfo, 0, true);
//        if (writeFileEnable) {
//            for (Map.Entry<String, List<String>> entry : csidxInfoMap.entrySet()) {
//                List<String> stockList = entry.getValue();
//                if (stockList.contains(symbol)) {
//                    saveDataToCSV.writeTransLog(tradeInfo, entry.getKey());
//                }
//            }
//        }
//
//        /*if (isOnTime(tradeInfo)) {
//            tradeInfoCache.save(symbol, tradeInfo);
//        } else {
//            log.warn("The trade info symbol " + tradeInfo.getSymbol()
//                    + " message has been rejected because out of time to process! Time msg: "
//                    + tradeInfo.getTradingdate() + " - " + tradeInfo.getFormattedtime());
//        }*/
//
//    }
//
//    private boolean isOnTime(TradeInfo tradeinfo) {
//        LocalDateTime dateOfSys = LocalDateTime.now();
//        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
//        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
//
//        String msgDay = tradeinfo.getTradingdate();
//        String msgTime = tradeinfo.getFormattedtime();
//
//        try {
//            LocalDate msgLocalDate = LocalDate.parse(msgDay, dateFormatter);
//            LocalTime msgLocalTime = LocalTime.parse(msgTime, timeFormatter);
//            LocalDateTime dateOfMsg = LocalDateTime.of(msgLocalDate, msgLocalTime);
//
//            long longTimeSys = dateOfSys.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
//            long longTimeMsg = dateOfMsg.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
//            // log.info("longTimeSys: " + longTimeSys + "|| longTimeMsg: " + longTimeMsg +
//            // "LocalCache.deltaTime: "+ deltaTime + "LocalCache.gapTime: " + gapTime);
//
//            if (longTimeSys - deltaTime - longTimeMsg <= gapTime) {
//                return true;
//            } else {
//                return false;
//            }
//
//        } catch (Exception e) {
//            log.error(e.getMessage(), e);
//            return false;
//        }
//    }
//}