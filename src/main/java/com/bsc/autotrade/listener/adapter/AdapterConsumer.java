package com.bsc.autotrade.listener.adapter;

import com.bsc.autotrade.listener.adapter.model.*;
import com.bsc.autotrade.protocol.CSIDXInforProtos.CSIDXInfor;
import com.bsc.autotrade.protocol.MarketInforProtos.MarketInfor;
import com.bsc.autotrade.protocol.OddLotStockInforProtos;
import com.bsc.autotrade.protocol.StockInforProtos.StockInfor;
import com.bsc.autotrade.protocol.OddLotStockInforProtos.OddLotStockInfor;
import com.bsc.autotrade.protocol.TransLogProtos.TransLog;
import com.bsc.autotrade.thread.MarketQueue;
import com.bsc.autotrade.utility.Filter;
import com.bsc.autotrade.utility.SerializeUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.activemq.command.ActiveMQTextMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AdapterConsumer {

    @Autowired
    MarketQueue marketQueue;

    @JmsListener(destination = "${spring.activemq.queuename}", containerFactory = "jmsListenerContainerFactory")
    public void processAdapterMessage(Object message) {
        try {
            if (message instanceof ActiveMQTextMessage) {
                ActiveMQTextMessage textMessage = (ActiveMQTextMessage) message;
                try {
                    log.debug(textMessage.getText());
                    Object exchangeData = SerializeUtils.Deserialize(textMessage.getText());
                    if (exchangeData == null || exchangeData.toString().length() == 0) {
                        return;
                    }

                    if (exchangeData instanceof TransLog) {
                        /*TransLog trans = (TransLog) exchangeData;

                        // filter
                        Filter filter = new Filter();
                        trans = filter.filter(trans);
                        if (null != trans) {
                            // convert object
                            TradeInfo tradeinfo = new TradeInfo();
                            //log.debug(" Received info TradeInfo from adapter: " + tradeinfo.toString2(trans));
                            tradeinfo = tradeinfo.copyFromTransLog(trans);
                            marketQueue.addToQueue(tradeinfo);
                        }*/
                    } else if (exchangeData instanceof StockInfor) {
                        StockInfor stock = (StockInfor) exchangeData;
                        StockInfo stockinfo = new StockInfo();
                        stockinfo = stockinfo.copyFromStockInfor(stock);
                        log.debug(" Received info StockInfo from adapter: " + stockinfo.toString2(stock));
                        marketQueue.addToQueue(stockinfo);

                    } else if (exchangeData instanceof OddLotStockInfor) {
                        /*OddLotStockInfor stock = (OddLotStockInfor) exchangeData;
                        OddLotStockInfo oddLotStockInfo = new OddLotStockInfo();
                        oddLotStockInfo = oddLotStockInfo.copyFromOddLotStockInfor(stock);
                        log.debug(" Received info OddLotStockInfo from adapter: " + oddLotStockInfo.toString2(stock));
                        marketQueue.addToQueue(oddLotStockInfo);*/

                    } else if (exchangeData instanceof MarketInfor) {
                        MarketInfor market = (MarketInfor) exchangeData;
                        MarketInfo marketInfo = new MarketInfo();
                        marketInfo = marketInfo.copyFromMarketInfor(market);
                        log.debug(" Received info MarketInfo from adapter: " + marketInfo.toString2(market));
                        marketQueue.addToQueue(marketInfo);

                    } else if (exchangeData instanceof CSIDXInfor) {
                        /*CSIDXInfor market = (CSIDXInfor) exchangeData;
                        CSIDXInfo csidxInfo = new CSIDXInfo();
                        csidxInfo = csidxInfo.copyFromCSIDXInfor(market);
                        log.debug(" Received info CSIDXInfor from adapter: " + csidxInfo.toString());
                        marketQueue.addToQueue(csidxInfo);*/

                    } else {
                        // log.error("Do not support object type");
                    }
                } catch (Exception e) {
                    log.error("ActiveMQTextMessage handling failed", e);
                }
            } else {
                log.debug("Message is not a text message " + message.toString());
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }


}
