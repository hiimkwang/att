//package com.bsc.autotrade.listener.adapter;
//
//
//import com.bsc.proptrader.cache.LocalCache;
//import com.bsc.proptrader.listener.adapter.model.CSIDXInfo;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.InitializingBean;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Component;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import static com.bsc.proptrader.cache.LocalCache.csidxInfoMap;
//
//@Component
//@Slf4j
//public class CSIDXInfoListener implements InitializingBean {
//
//    @Value("${proptrader.write-file.enable}")
//    private boolean writeFileEnable;
//
//    @Value("${proptrader.write-file.translog.csidxinfo-list}")
//    private String writeFileList;
//
//    public void processCSIDXInfo(CSIDXInfo csidxInfo) {
//        String indexCode = csidxInfo.getIndexCode();
//        String symbol = csidxInfo.getSymbol();
//        if (indexCode != null) {
//            log.debug("=========> Process CSIDXInfo: " + csidxInfo.toString());
//            if (writeFileEnable) {
//                if (writeFileList.contains(indexCode)) {
//                    LocalCache.filterSymbolMap.putIfAbsent(symbol, symbol);
//                    if (csidxInfoMap.containsKey(indexCode)) {
//                        List<String> listCSIDX = csidxInfoMap.get(indexCode);
//                        if (!listCSIDX.contains(symbol)) {
//                            listCSIDX.add(symbol);
//                        }
//                    }
//                }
//            }
//        }
//        log.info("CSIDXInfo list: " +csidxInfoMap.toString());
//    }
//
//    @Override
//    public void afterPropertiesSet() throws Exception {
//        if (writeFileEnable && writeFileList != null && !writeFileList.isEmpty()) {
//            String[] indexValues = writeFileList.split(",");
//            for (String index : indexValues) {
//                String key = index.trim();
//                csidxInfoMap.put(key, new ArrayList<>());
//            }
//        }
//    }
//
//}