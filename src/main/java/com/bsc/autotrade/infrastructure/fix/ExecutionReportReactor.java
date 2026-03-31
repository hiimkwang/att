//package com.bsc.autotrade.infrastructure.fix;
//
//import com.bsc.autotrade.constant.CommonConstants;
//import com.bsc.autotrade.data.SyncOrderDatabase;
//import com.bsc.autotrade.infrastructure.fix.model.ExecutionReportEvent;
//import com.bsc.autotrade.infrastructure.fix.model.OrderCancelRejectEvent;
//import com.bsc.autotrade.model.TradeOrder;
//import com.bsc.autotrade.modules.execution.repository.OrderRepository;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.context.event.EventListener;
//import org.springframework.scheduling.annotation.Async;
//import org.springframework.stereotype.Component;
//import quickfix.field.*;
//import quickfix.fix44.ExecutionReport;
//import quickfix.fix44.OrderCancelReject;
//
//@Slf4j
//@Component
//@RequiredArgsConstructor
//public class ExecutionReportReactor {
//
//    private final SyncOrderDatabase syncOrderDatabase;
//    private final OrderRepository orderRepository;
//
//    // Cấu hình các trạng thái cần bắn thông báo (Filled, Rejected, Canceled...)
//    private static final String NOTIFY_STATUSES = "2,8,4"; // 2=Filled, 8=Rejected, 4=Canceled
//
//    /**
//     * Xử lý bản tin Khớp lệnh / Trạng thái lệnh (MsgType = 8)
//     */
//    @Async("taskExecutor") // Chạy bất đồng bộ để không chặn luồng FIX
//    @EventListener
//    public void onExecReport(ExecutionReportEvent evt) {
//        try {
//            ExecutionReport er = evt.getReport();
//            syncOrderDatabase.processChangeStatusMessage(er);
//        } catch (Exception e) {
//            log.error("[Reactor] Error handling ExecutionReport", e);
//        }
//    }
//
//    /**
//     * Xử lý bản tin Từ chối Hủy lệnh (MsgType = 9)
//     */
//    @Async("taskExecutor")
//    @EventListener
//    public void onCancelReject(OrderCancelRejectEvent evt) {
//        try {
//            OrderCancelReject msg = evt.getMessage();
//
//            // 1. Đồng bộ lỗi vào DB
//            syncOrderDatabase.processChangeStatusMessage(msg);
//
//            // 2. Thông báo lỗi
//            String clOrdId = msg.isSetField(ClOrdID.FIELD) ? msg.getString(ClOrdID.FIELD) : "UNKNOWN";
//            String text = msg.isSetField(Text.FIELD) ? msg.getString(Text.FIELD) : "Unknown Reason";
//
//            log.warn("[Reactor] Cancel Rejected for {}. Reason: {}", clOrdId, text);
//            // notificationService.sendError("Lỗi hủy lệnh", text, accountNo...);
//
//        } catch (Exception e) {
//            log.error("[Reactor] Error handling OrderCancelReject", e);
//        }
//    }
//
//    // ================== HELPERS ==================
//
//    private String formatQty(double qty) {
//        return String.format("%,.0f", qty);
//    }
//
//    private String formatPrice(double price) {
//        return String.format("%,.0f", price); // Hoặc format theo quy tắc sàn
//    }
//
//    private String getStatusString(char status) {
//        return switch (status) {
//            case OrdStatus.NEW -> "Đã đặt lệnh";
//            case OrdStatus.PARTIALLY_FILLED -> "Khớp một phần";
//            case OrdStatus.FILLED -> "Khớp hết";
//            case OrdStatus.CANCELED -> "Đã hủy";
//            case OrdStatus.REJECTED -> "Bị từ chối";
//            case OrdStatus.EXPIRED -> "Hết hạn";
//            default -> "Trạng thái: " + status;
//        };
//    }
//}