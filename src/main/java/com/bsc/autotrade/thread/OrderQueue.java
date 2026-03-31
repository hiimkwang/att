package com.bsc.autotrade.thread;

import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.model.Quote;
import com.bsc.autotrade.modules.execution.sending.CancelOrderSending;
import com.bsc.autotrade.modules.execution.sending.NewOrderSending;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;


@Component
@Log4j2
public class OrderQueue {
    private ThreadPoolExecutor executor;
    private BlockingQueue<Runnable> blockingQueueOrder;

    @Autowired
    private NewOrderSending newOrderSending;
    @Autowired
    CancelOrderSending cancelOrderSending;
    public OrderQueue() {
        int corePoolSize = 100;
        int maxPoolSize = 10000;
        int queueCapacity = 100000;
        long keepAliveTime = 0L;
        blockingQueueOrder = new LinkedBlockingQueue<>(queueCapacity);
        executor = new ThreadPoolExecutor(corePoolSize, maxPoolSize, keepAliveTime, TimeUnit.MILLISECONDS, blockingQueueOrder);

    }
    public void addToQueue(Quote quote, String action) {
        executor.execute(() -> processQuote(quote, action));
    }

    private void processQuote(Quote quote, String action) {
        try {
            if (action.equalsIgnoreCase(CommonConstants.Action.PLACE_ORDER)) {
                newOrderSending.placeOrder(quote);
            } else if (action.equalsIgnoreCase(CommonConstants.Action.CANCEL_ORDER)) {
                cancelOrderSending.cancelOrder(quote);
            }
        } catch (Exception e) {
            log.error("process thread Quote Error " + e);
        }
    }
}