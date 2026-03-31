package com.bsc.autotrade.thread;

import com.bsc.autotrade.listener.adapter.*;
import com.bsc.autotrade.listener.adapter.model.*;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;


@Component
@Log4j2
public class MarketQueue {
    private ThreadPoolExecutor executor;
    private BlockingQueue<Runnable> eventBlockingQueue;

/*
    @Autowired
    TradeInfoListener tradeInfoListener;
*/

    @Autowired
    StockInfoListener stockInfoListener;

    @Autowired
    OddLotStockInfoListener oddLotStockInfoListener;

    @Autowired
    MarketInfoListener marketInfoListener;

   /* @Autowired
    CSIDXInfoListener csidxInfoListener;*/
    /*
     * @Value("${event.queue.corePoolSize}") private int corePoolSize;
     *
     * @Value("${event.queue.maxPoolSize}") private int maxPoolSize;
     *
     * @Value("${event.queue.queueCapacity}") private int queueCapacity;
     *
     * @Value("${event.queue.keepAliveTime}") private long keepAliveTime;
     */
    public MarketQueue() {
        int corePoolSize = 100;
        int maxPoolSize = 100000;
        int queueCapacity = 1000000;
        long keepAliveTime = 0L;
        eventBlockingQueue = new LinkedBlockingQueue<>(queueCapacity);
        executor = new ThreadPoolExecutor(corePoolSize, maxPoolSize, keepAliveTime, TimeUnit.MILLISECONDS, eventBlockingQueue);

    }

    public void addToQueue(IEvent event) {
        executor.execute(() -> processMarket(event));
    }

    private void processMarket(IEvent event) {

        try {
            if (event != null && event instanceof TradeInfo) {
//                tradeInfoListener.processTradeInfo((TradeInfo) event);
            } else if (event != null && event instanceof StockInfo) {
                stockInfoListener.processStockInfo((StockInfo) event);
            } else if (event != null && event instanceof OddLotStockInfo) {
                //oddLotStockInfoListener.processOddLotStockInfo((OddLotStockInfo) event);
            } else if (event != null && event instanceof MarketInfo) {
                marketInfoListener.processMarketInfo((MarketInfo) event);
            } else if (event != null && event instanceof CSIDXInfo) {
//                csidxInfoListener.processCSIDXInfo((CSIDXInfo) event);
            } else {
                log.debug("No handler to processMarket.");
            }
        } catch (Exception e) {
            log.info("processEvent Error ==>" + e);
        }

    }
}