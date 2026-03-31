package com.bsc.autotrade.modules.execution.sending;

import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.data.CommonRepository;
import com.bsc.autotrade.infrastructure.cache.LocalCache;
import com.bsc.autotrade.infrastructure.fix.FixApplication;
import com.bsc.autotrade.model.Quote;
import com.bsc.autotrade.model.TradeOrder;
import com.bsc.autotrade.modules.execution.repository.OrderRepository;
import com.bsc.autotrade.modules.pip.model.RestructureHistoryEntity;
import com.bsc.autotrade.utility.DateTime;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;


@Component
@Slf4j
public class NewOrderSending {

    ObjectMapper mapper = new ObjectMapper();


    @Autowired
    CommonRepository commonRepository;

    @Autowired
    OrderRepository orderRepository;


    @Autowired
    FixApplication fixApplication;

    public void placeOrder(Quote quote) {
        Long qttySum = quote.getQtty();

        String board = LocalCache.instrumentMap.get(quote.getSymbol()).getBoard();
        Long lot_qtty = LocalCache.maxQttyMap.get(board);

        if (qttySum <= lot_qtty) {
            sendOrder(quote);
        } else {
            while (qttySum > lot_qtty) {
                Long sendQtty = (long) lot_qtty;
                Long remainQtty = qttySum - lot_qtty;
                qttySum = qttySum - lot_qtty;
                quote.setQtty(sendQtty);
                sendOrder(quote);

                if (remainQtty <= lot_qtty) {
                    quote.setQtty(remainQtty);
                    sendOrder(quote);
                }
            }
        }
    }

    public String sendOrder(Quote quote) {

        try {
            String requestid = commonRepository.GetSequence();
            if (requestid == null || requestid.isEmpty()) {
                long time = System.currentTimeMillis();
                requestid = String.valueOf(time);
                requestid = quote.getClasscd() + requestid;
            }

            requestid = quote.getQuoteId() + "-" + quote.getClasscd() + requestid;
            TradeOrder fixOrder = TradeOrder.generateOrder(quote, requestid);
            orderRepository.saveExecuteOrder(quote, requestid, quote.getQuoteId(), "", "", "N");
            if (quote.isRetry()) {
                orderRepository.updateActiveOrder(CommonConstants.OrderStatus.ORDER_IS_RETRY, null, requestid, null, null, null, quote.getOrderId(), quote.getQuoteId());
            }

            log.info("[ASYNC-SEND] Sending quoteId: {}, clOrdId: {}, Symbol: {}, Side: {}, Price: {}, Qtty: {}",
                    quote.getQuoteId(), requestid, quote.getSymbol(), quote.getSide(), quote.getPrice(), quote.getQtty());

            fixApplication.sendNewOrder(fixOrder, quote.getAcctNo());

            return requestid;
        } catch (Exception e) {
            log.error("[ASYNC-SEND] Failed to send order. QuoteId={}", quote.getQuoteId(), e);
            return null;
        }
    }

}
