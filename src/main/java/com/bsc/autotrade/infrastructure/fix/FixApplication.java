package com.bsc.autotrade.infrastructure.fix;

import com.bsc.autotrade.data.SyncOrderDatabase;
import com.bsc.autotrade.infrastructure.fix.model.*;
import com.bsc.autotrade.model.TradeOrder;
import com.bsc.autotrade.model.TradeOrder.OrderSide;
import com.bsc.autotrade.model.TradeOrder.OrderTIF;
import com.bsc.autotrade.model.TradeOrder.OrderType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import quickfix.*;
import quickfix.field.*;
import quickfix.fix44.*;
import quickfix.fix44.Message;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Component
public class FixApplication implements Application, InitializingBean {

    private final DefaultMessageFactory messageFactory = new DefaultMessageFactory();

    @Autowired
    private ApplicationEventPublisher publisher;

    @Autowired
    private SyncOrderDatabase syncOrderDatabase;

    private final Map<String, SessionID> sessionMap = new ConcurrentHashMap<>();
    private final List<SessionID> activeSessions = new CopyOnWriteArrayList<>();

    private final AtomicBoolean isAvailable = new AtomicBoolean(true);

    private final ConcurrentMap<String, PendingRequest> pendingRequests = new ConcurrentHashMap<>();

    @Value("${engine.fix.clientId:BSC}")
    private String clientId;

    @Value("${engine.fix.via:F}")
    private String via;

    @Value("${engine.fix.ack.timeout.ms:5000}")
    private long ackTimeoutMs;

    private final Executor inboundExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "fix-inbound-serial");
        t.setDaemon(true);
        return t;
    });

    private final ScheduledExecutorService watchdogExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "fix-watchdog");
        t.setDaemon(true);
        return t;
    });

    @Data
    @AllArgsConstructor
    private static class PendingRequest {
        String clOrdId;
        long sentTime;
        TradeOrder orderContext;
        String msgType; // NEW, CANCEL, REPLACE
    }

    @Override
    public void afterPropertiesSet() {
        watchdogExecutor.scheduleAtFixedRate(this::checkTimeouts, 1000, 1000, TimeUnit.MILLISECONDS);
        log.info("FIX Watchdog started. Timeout threshold: {}ms", ackTimeoutMs);
    }

    // ================== QUICKFIX APPLICATION CALLBACKS ==================

    @Override
    public void onCreate(SessionID sessionID) {
        log.info("Session created: {}", sessionID);
    }

    @Override
    public void onLogon(SessionID sessionID) {
        log.info("FIX Logon: {}", sessionID);
        activeSessions.add(sessionID);
        sessionMap.put("HOSE", sessionID);
        sessionMap.put("HNX", sessionID);
        sessionMap.put("UPCOM", sessionID);
    }

    @Override
    public void onLogout(SessionID sessionID) {
        log.warn("FIX Logout: {}", sessionID);
        activeSessions.remove(sessionID);
        sessionMap.values().removeIf(id -> id.equals(sessionID));
    }

    @Override
    public void toAdmin(quickfix.Message message, SessionID sessionID) {}

    @Override
    public void fromAdmin(quickfix.Message message, SessionID sessionID) throws FieldNotFound, IncorrectDataFormat, IncorrectTagValue, RejectLogon {}

    @Override
    public void toApp(quickfix.Message message, SessionID sessionID) throws DoNotSend {}

    @Override
    public void fromApp(quickfix.Message message, SessionID sessionID) throws FieldNotFound, IncorrectDataFormat, IncorrectTagValue, UnsupportedMessageType {
        inboundExecutor.execute(() -> processInbound(message, sessionID));
    }

    // ================== SENDING LOGIC (OUTBOUND) ==================

    public void sendNewOrder(TradeOrder order, String accountId) {
        try {
            SessionID sid = getSessionForExchange(order.getExchange());

            NewOrderSingle nos = new NewOrderSingle();
            // Header Tags
            nos.set(new ClOrdID(order.getClOrdId()));
            nos.set(new Account(accountId));
            nos.set(new Symbol(order.getSymbol()));
            nos.set(new Side(mapSide(order.getSide())));
            nos.set(new TransactTime());

            // Quantity & Price
            nos.set(new OrderQty(order.getOrderQty()));
            nos.set(new OrdType(mapOrdType(order.getOrdType())));

            if (order.getOrdType() == OrderType.LIMIT && order.getPrice() != null) {
                nos.set(new Price(order.getPrice()));
            }

            // Other Tags
            nos.set(new HandlInst('1')); // 1=Automated execution
            nos.set(new Currency("VND"));
            if (order.getExchange() != null) nos.set(new SecurityExchange(order.getExchange()));
            nos.set(mapTif(order.getTif()));

            // Custom Tags (SenderSubID, etc.)
            enrichHeader((Message.Header) nos.getHeader(), order.getCustId());

            // Register Watchdog
            pendingRequests.put(order.getClOrdId(), new PendingRequest(order.getClOrdId(), System.currentTimeMillis(), order, "NEW"));

            sendOrThrow(nos, sid);

        } catch (Exception e) {
            handleSendError(order, e, "NEW");
        }
    }

    public void sendCancelRequest(TradeOrder origOrder, String cancelClOrdId, String accountId) {
        try {
            SessionID sid = getSessionForExchange(origOrder.getExchange());

            OrderCancelRequest ocr = new OrderCancelRequest();
            ocr.set(new ClOrdID(cancelClOrdId));
            ocr.set(new OrigClOrdID(origOrder.getClOrdId()));
            ocr.set(new Side(mapSide(origOrder.getSide())));
            ocr.set(new Symbol(origOrder.getSymbol()));
            ocr.set(new OrderQty(origOrder.getOrderQty()));
            ocr.set(new TransactTime());
            ocr.set(new Account(accountId));

            if (origOrder.getOrderId() != null) {
                ocr.set(new OrderID(origOrder.getOrderId()));
            }

            enrichHeader((Message.Header) ocr.getHeader(), accountId);

            pendingRequests.put(cancelClOrdId, new PendingRequest(cancelClOrdId, System.currentTimeMillis(), origOrder, "CANCEL"));

            sendOrThrow(ocr, sid);

        } catch (Exception e) {
            handleSendError(origOrder, e, "CANCEL");
        }
    }

    private void sendOrThrow(quickfix.Message msg, SessionID sid) throws SessionNotFound {
        boolean sent = Session.sendToTarget(msg, sid);
        if (!sent) throw new SessionNotFound("Session.sendToTarget returned false for " + sid);
    }

    // ================== PROCESSING LOGIC (INBOUND) ==================

    private void processInbound(quickfix.Message message, SessionID sessionID) {
        try {
            if (!isAvailable.get()) {
                return;
            }

            String msgType = message.getHeader().getString(MsgType.FIELD);

            switch (msgType) {
                case MsgType.EXECUTION_REPORT:
                    handleExecutionReport((ExecutionReport) message, sessionID);
                    break;
                case MsgType.ORDER_CANCEL_REJECT:
                    handleCancelReject((OrderCancelReject) message, sessionID);
                    break;
                case MsgType.BUSINESS_MESSAGE_REJECT:
                case MsgType.REJECT:
                    handleGeneralReject(message, sessionID);
                    break;
                default:
                    // Ignore other messages (Heartbeat, etc.)
            }
        } catch (Exception e) {
            log.error("[FixApp] Inbound Error", e);
        }
    }

    private void handleExecutionReport(ExecutionReport msg, SessionID sessionID) {
        try {
            String clOrdId = msg.isSetField(ClOrdID.FIELD) ? msg.getString(ClOrdID.FIELD) : null;
            char ordStatus = msg.getChar(OrdStatus.FIELD);

            if (clOrdId != null) {
                pendingRequests.remove(clOrdId);

                if (isTerminalStatus(ordStatus)) {
                    removePendingCancelByOriginalId(clOrdId);
                }
            }

            syncOrderDatabase.processChangeStatusMessage(msg);

            //publisher.publishEvent(new ExecutionReportEvent(msg, sessionID));

        } catch (Exception e) {
            log.error("[FixApp] Error handling ER", e);
        }
    }

    private void handleCancelReject(OrderCancelReject msg, SessionID sessionID) {
        try {
            String clOrdId = msg.getString(ClOrdID.FIELD);
            if (clOrdId != null) pendingRequests.remove(clOrdId);

            syncOrderDatabase.processChangeStatusMessage(msg);
            //publisher.publishEvent(new OrderCancelRejectEvent(msg, sessionID));

        } catch (Exception e) {
            log.error("[FixApp] Error handling OCR", e);
        }
    }

    private void handleGeneralReject(quickfix.Message msg, SessionID sessionID) {
        try {
            String refSeqNum = msg.isSetField(RefSeqNum.FIELD) ? msg.getString(RefSeqNum.FIELD) : "0";
            String text = msg.isSetField(Text.FIELD) ? msg.getString(Text.FIELD) : "Unknown Error";
            log.error("[FixApp] SESSION REJECT received! RefSeqNum={} Reason={}", refSeqNum, text);
        } catch (Exception e) {}
    }

    // ================== WATCHDOG & UTILS ==================

    private void checkTimeouts() {
        if (pendingRequests.isEmpty()) return;
        long now = System.currentTimeMillis();

        pendingRequests.entrySet().removeIf(entry -> {
            PendingRequest req = entry.getValue();
            if (now - req.sentTime > ackTimeoutMs) {
                log.error("[WATCHDOG] TIMEOUT! ClOrdId={} Type={}", req.clOrdId, req.msgType);

//                publisher.publishEvent(new OrderAsyncErrorEvent(
//                        this, req.orderContext, "Timeout waiting for Exchange Response", OrderAsyncErrorEvent.ErrorType.TIMEOUT
//                ));
                return true; // Remove
            }
            return false;
        });
    }

    private SessionID getSessionForExchange(String exchange) {
        if (activeSessions.isEmpty()) throw new RuntimeException("No Active FIX Session!");
        return activeSessions.get(0);
    }

    private void enrichHeader(Message.Header header, String custId) {

        String subId = via + "-" + (custId == null ? "" : custId.trim());
        subId = subId.replaceAll("[^A-Za-z0-9-]", "");
        header.setString(SenderSubID.FIELD, subId);
    }

    private void handleSendError(TradeOrder order, Exception e, String type) {
        pendingRequests.remove(order.getClOrdId());
        log.error("Failed to send {} for {}", type, order.getClOrdId(), e);
        publisher.publishEvent(new OrderAsyncErrorEvent(
                this, order, e.getMessage(), OrderAsyncErrorEvent.ErrorType.SEND_FAILURE
        ));
    }

    private void removePendingCancelByOriginalId(String origId) {
        pendingRequests.entrySet().removeIf(e ->
                "CANCEL".equals(e.getValue().msgType) &&
                        origId.equals(e.getValue().orderContext.getClOrdId())
        );
    }

    private boolean isTerminalStatus(char status) {
        return status == OrdStatus.FILLED || status == OrdStatus.CANCELED ||
                status == OrdStatus.REJECTED || status == OrdStatus.EXPIRED;
    }

    // ================== MAPPING UTILS (Fast & Safe) ==================

    private char mapSide(OrderSide side) {
        if (side == OrderSide.SELL) return Side.SELL;
        return Side.BUY; // Default
    }

    private char mapOrdType(OrderType type) {
        switch (type) {
            case MARKET: return OrdType.MARKET;
            case LIMIT: return OrdType.LIMIT;
            case STOP: return OrdType.STOP;
            default: return OrdType.LIMIT;
        }
    }

    private TimeInForce mapTif(OrderTIF tif) {
        switch (tif) {
            case IOC: return new TimeInForce(TimeInForce.IMMEDIATE_OR_CANCEL);
            case OPG: return new TimeInForce(TimeInForce.AT_THE_OPENING);
            default: return new TimeInForce(TimeInForce.DAY);
        }
    }
}