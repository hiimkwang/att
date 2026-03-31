package com.bsc.autotrade.data;

import com.bsc.autotrade.model.TradeOrder;
import com.bsc.autotrade.modules.execution.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import quickfix.Message;
import quickfix.field.ClOrdID;
import quickfix.field.MsgType;
import quickfix.field.OrigClOrdID;
import quickfix.field.Text;
import quickfix.fix44.ExecutionReport;
import quickfix.fix44.OrderCancelReject;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class SyncOrderDatabase {

    @Autowired
    OrderRepository orderRepository;


    public void processChangeStatusMessage(Message m) {
        try {
            String mt = m.getHeader().getString(MsgType.FIELD);
            if (MsgType.EXECUTION_REPORT.equals(mt)) {
                onER((ExecutionReport) m);
            } else if (MsgType.ORDER_CANCEL_REJECT.equals(mt)) {
                onOCR((OrderCancelReject) m);
            }
        } catch (Exception e) {
            log.warn("[SyncOrderDB] error processing message", e);
        }
    }


    @Transactional
    protected void onER(ExecutionReport er) {
        try {
            String clOrdId = str(er, ClOrdID.FIELD);
            String origClOrdId = str(er, OrigClOrdID.FIELD);

            TradeOrder order = orderRepository.findByClOrdId(clOrdId);

            if (order == null && origClOrdId != null) {
                order = orderRepository.findByClOrdId(origClOrdId);
            }

            if (order != null) {
                boolean changed = order.applyExecutionReport(er);

                if (changed) {
                    order.setLastUpdateTs(System.currentTimeMillis());

                    orderRepository.save(order);

                    if (order.getLastQty() > 0) {
                        updatePlanHoldings(order);
                    }

                    log.info("[SyncOrderDB] Updated Order: {} | OrdStatus: {} | ExecType: {} | LastQty: {} | Symbol: {} | Cum: {} | LeavesQty: {} | LastPrice: {} | Plan: {}",
                            order.getClOrdId(), order.getOrdStatus(), order.getExecType(), order.getLastQty(), order.getSymbol(), order.getCumQty(), order.getLeavesQty(), order.getLastPx(), order.getParentQuoteId());
                }
            } else {
                log.warn("[SyncOrderDB] ER received for unknown order. ClOrdID: {}, Orig: {}", clOrdId, origClOrdId);
            }

        } catch (Exception e) {
            log.error("[SyncOrderDB] Error onER", e);
        }
    }


    private void onOCR(OrderCancelReject ocr) {
        try {
            String clOrdId = str(ocr, ClOrdID.FIELD);
            String origClOrdId = str(ocr, OrigClOrdID.FIELD);
            String text = str(ocr, Text.FIELD);

            String targetId = (origClOrdId != null) ? origClOrdId : clOrdId;

            TradeOrder order = orderRepository.findByClOrdId(targetId);

            if (order != null) {
                order.setText("Cancel Reject: " + text);
                order.setLastUpdateTs(System.currentTimeMillis());
                orderRepository.save(order);

                log.info("[SyncOrderDB] OCR processed for Order: {} | Reason: {}", targetId, text);
            } else {
                log.warn("[SyncOrderDB] OCR for unknown order: {}", targetId);
            }
        } catch (Exception e) {
            log.error("[SyncOrderDB] Error onOCR", e);
        }
    }


    private void updatePlanHoldings(TradeOrder order) {
        try {
            String planId = order.getParentQuoteId();

            if (planId == null && order.getClOrdId() != null && order.getClOrdId().contains("-")) {
                planId = order.getClOrdId().split("-")[0];
            }

            if (planId == null || planId.isEmpty()) {
                return;
            }

            String symbol = order.getSymbol();
            long qty = (long) order.getLastQty();
            BigDecimal px = BigDecimal.valueOf(order.getLastPx());

        } catch (Exception e) {
            log.error("[SyncOrderDB] Failed to update holdings for ClOrdID: " + order.getClOrdId(), e);
        }
    }

    private boolean isRestructureOrder(TradeOrder order) {
        return order.getClOrdId() != null && order.getClOrdId().startsWith("RES");
    }

    // ================= UTILITIES =================
    private static String str(Message m, int tag) {
        try {
            return m.isSetField(tag) ? m.getString(tag) : null;
        } catch (Exception e) {
            return null;
        }
    }
}