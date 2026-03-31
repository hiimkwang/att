package com.bsc.autotrade.infrastructure.fix.model;

import lombok.Value;
import quickfix.SessionID;
import quickfix.fix44.OrderCancelReject;

@Value
public class OrderCancelRejectEvent {
    private final OrderCancelReject message;
    private final SessionID sessionID;
}
