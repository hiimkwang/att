package com.bsc.autotrade.infrastructure.fix.model;

import com.bsc.autotrade.model.TradeOrder;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class OrderAsyncErrorEvent extends ApplicationEvent {


    public enum ErrorType {
        SEND_FAILURE, // Lỗi Socket/Session (Chưa lên sàn)
        TIMEOUT,      // Lỗi chờ phản hồi (Có thể đã lên sàn)
        REJECTED      // Sàn từ chối (Đã lên sàn và bị đuổi về)
    }

    private final TradeOrder tradeOrder;
    private final String reason;
    private final ErrorType errorType;

    public OrderAsyncErrorEvent(Object source, TradeOrder tradeOrder, String reason, ErrorType errorType) {
        super(source);
        this.tradeOrder = tradeOrder;
        this.reason = reason;
        this.errorType = errorType;
    }
}