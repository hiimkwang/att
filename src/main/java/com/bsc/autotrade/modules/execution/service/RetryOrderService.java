package com.bsc.autotrade.modules.execution.service;

import com.bsc.autotrade.api.factory.EnityFactory;
import com.bsc.autotrade.api.model.RequestWrapper;
import com.bsc.autotrade.api.model.ResponseWrapper;
import com.bsc.autotrade.api.model.request.RetryOrderRequestDetail;
import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.model.Quote;
import com.bsc.autotrade.model.TradeOrder;
import com.bsc.autotrade.modules.execution.repository.OrderRepository;
import com.bsc.autotrade.modules.sip.repository.SipPlanRepository;
import com.bsc.autotrade.thread.OrderQueue;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

import static com.bsc.autotrade.model.TradeOrder.getOrderSideByEnum;

@Service
@Slf4j
public class RetryOrderService {
    @Autowired
    private OrderRepository orderRepository;

    private

    @Autowired
    EnityFactory enityFactory;
    @Autowired
    OrderQueue orderQueue;
    public ResponseWrapper process(RequestWrapper request) {
        log.info("process RetryOrderService: " + request.toString());
        ResponseWrapper response = null;
        RetryOrderRequestDetail detail = (RetryOrderRequestDetail) request.getDetail();
        String errorCode = "0";

        try {
            TradeOrder orderData = orderRepository.getTradeOrderByOrderId(detail.getOrderId());
            if (orderData != null) {
                activeOrder(orderData);
            }
            response= enityFactory.successedResponseEnity(request.getMsgType());

            return response;
        } catch (Exception e) {
            log.error("Error retryOrder , orderId={}, err={}", detail.getOrderId(), e.getMessage(), e);
            return enityFactory.errorResponseEnity(
                    CommonConstants.ErrorCodes.DB_ISSUE,
                    e.getMessage(),
                    e.getMessage()
            );
        }
    }

    private void activeOrder(TradeOrder orderData) {
        log.info("Retry Order========quoteid:" + orderData.getParentQuoteId()+ "| OldOrderId:" + orderData.getOrderId() + "| qtty:" + orderData.getOrderQty() + "| price:" + orderData.getPrice());
        try {

            Quote newQuote = Quote.builder()
                    .quoteId(orderData.getParentQuoteId())
                    .classcd(orderData.getClassCd())
                    .symbol(orderData.getSymbol())
                    .activePrice(BigDecimal.valueOf(orderData.getPrice()))
                    .side(getOrderSideByEnum(orderData.getSide()))
                    .priceType(CommonConstants.OrderSender.TYPE_LIMIT)
                    .qtty((long) orderData.getOrderQty())
                    .price(BigDecimal.valueOf(orderData.getPrice()))
                    .acctNo(orderData.getAcctNo())
                    .custodyCd(orderData.getCustodyCd())
                    .custId(orderData.getCustId())
                    .isRetry(true)
                    .orderId(orderData.getOrderId())
                    .build();
            orderQueue.addToQueue(newQuote, com.bsc.autotrade.constant.CommonConstants.Action.PLACE_ORDER);
        } catch (Exception e) {
            log.error("Error when retryOrder========quoteid:" + orderData.getParentQuoteId() + ", oldOrderId: "+ orderData.getOrderId()+", " + e);
        }

    }
}
