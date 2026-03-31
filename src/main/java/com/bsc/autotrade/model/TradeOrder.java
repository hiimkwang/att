package com.bsc.autotrade.model;

import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.infrastructure.cache.LocalCache;
import com.bsc.autotrade.listener.adapter.model.StockInfo;
import lombok.*;
import quickfix.FieldNotFound;
import quickfix.SessionID;
import quickfix.field.*;
import quickfix.fix44.ExecutionReport;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import static com.bsc.autotrade.model.TradeOrder.OrderSide.BUY;
import static com.bsc.autotrade.model.TradeOrder.OrderSide.SELL;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeOrder implements Cloneable, Serializable {
    private SessionID sessionID;
    private int open;
    private double executed;
    private boolean rejected;
    private boolean canceled;
    private boolean isNew = true;
    private static int nextID = 1;

    // === Identity & linkage
    private String clOrdId;           // 11 - ID lệnh con do hệ thống phát sinh
    private String orderId;           // 37 - ID lệnh từ Sở (có thể đến sau)
    private String origClOrdId;       // 41 - dùng cho Cancel/Replace
    private String parentQuoteId;     // ID lệnh cha/quote duy nhất
    private String classCd;
    // === Input fields / intent
    private String symbol;            // mã CK
    //private String side;              // 1=Buy, 2=Sell (string cho đơn giản)
    //private String ordType;           // 2=Limit, 1=Market...
    // private String tif;               // TimeInForce
    private OrderSide side = OrderSide.BUY;
    private OrderType ordType = OrderType.MARKET;
    private OrderTIF tif = OrderTIF.DAY;
    private Double price;         // giá đặt
    private int orderQty;            // 38 - khối lượng đặt
    private int minQty;              // 110 - khớp tối thiểu (tuỳ chọn)
    private Double stopPx;        // 99  - giá kích hoạt (nếu STOP)
    private Long displayQty;          // 111 - iceberg MaxFloor (tuỳ chọn)
    private String custodyCd;           // 1   - tài khoản (nếu cần)
    private String acctNo;            // Tieu khoan
    private String custId;
    private String handlInst;         // 21  - auto/manual (nếu Sở yêu cầu)
    private String capacity;          // 528 - agency/principal (tuỳ Sở)
    private String exchange;          // sàn


    // === Current state (as reported)
    private char execType;          // 150 - loại sự kiện (NEW, TRADE, CANCELED, REJECT...)
    private char ordStatus;         // 39  - trạng thái hiện tại (0/1/2/4/6/8…)
    private double cumQty;              // 14  - khớp luỹ kế
    private double leavesQty;           // 151 - còn lại
    private Double avgPx;         // 6   - giá khớp TB
    private Double lastPx;        // 31  - giá khớp gần nhất
    private double lastQty;             // 32  - khối lượng khớp gần nhất
    private String lastExecId;        // 17  - mã fill gần nhất
    private String rejectCode;        // 103/102... - mã reject
    private String text;        // 58  - mô tả
    private String transactTime;      // 60  - thời điểm giao dịch (từ Sở, ISO-8601/string)

    // === Internal metrics / audit
    private Long createdTs;           // lúc tạo object (epoch ms)
    private Long sentTs;              // lúc gửi FIX 35=D/F/G
    private Long ackedTs;             // lúc nhận NEW/ACK đầu tiên
    private Long doneTs;              // lúc vào trạng thái terminal (2/4/8...)
    private Long lastUpdateTs;        // lần cập nhật gần nhất (epoch ms)
    private String idempotencyKey;    // chống gửi trùng (hash nội dung/ý đồ)
    private Integer stateVersion;     // tăng +1 mỗi lần update (chống race)

    // === Optional strategy fields (MM)
    private BigDecimal fairValueAtSend; // fair CW khi gửi (để hậu kiểm)
    private Long cancelQty;           // nội bộ: tổng khối lượng đã huỷ
    private Long adjustQty;           // nội bộ: tổng khối lượng điều chỉnh

    // === Session context (đa FIX session)
    private String beginString;       // e.g. FIX.4.4
    private String senderCompId;      // 49
    private String targetCompId;      // 56
    private String sessionQualifier;  //
    private String underlying;
    private String activeTime;

    @ToString.Exclude
    private final Set<String> processedExecIds = new HashSet<>();


    public static TradeOrder generateOrder(Quote quote, String clOrdId) {
        Instrument instrument = LocalCache.instrumentMap.get(quote.getSymbol());
        String priceType = quote.getPriceType();
        Double price = quote.getPrice().doubleValue();
        OrderType type = null;
        OrderTIF tif = null;
        OrderSide side = getOrderSideByString(quote.getSide());
        if (priceType.equalsIgnoreCase(CommonConstants.OrderSender.TYPE_LIMIT)) {
            type = OrderType.LIMIT;
            tif = OrderTIF.DAY;
        } else if (priceType.equalsIgnoreCase(CommonConstants.OrderSender.TYPE_MARKET)) {
            String exchange = instrument.getExchange();
            type = OrderType.MARKET;
            if (exchange.equalsIgnoreCase(CommonConstants.EXCHANGE_HSX)
                    || exchange.equalsIgnoreCase(CommonConstants.EXCHANGE_HOSE)
                    || exchange.equalsIgnoreCase(CommonConstants.EXCHANGE_STO)) {
                tif = OrderTIF.DAY;
            } else if (exchange.equalsIgnoreCase(CommonConstants.EXCHANGE_HNX)
                    || exchange.equalsIgnoreCase(CommonConstants.EXCHANGE_STX)) {
                tif = OrderTIF.IOC;
            } else if (exchange.equalsIgnoreCase(CommonConstants.EXCHANGE_UPCOM)
                    || exchange.equalsIgnoreCase(CommonConstants.EXCHANGE_UPX)) {
                type = OrderType.LIMIT;
                tif = OrderTIF.DAY;
                BigDecimal ce = instrument.getPriceCE();
                BigDecimal fl = instrument.getPriceFL();
                if (side == SELL) {
                    price = fl.doubleValue();
                } else if (side == BUY) price = ce.doubleValue();
            }
        }

        TradeOrder co = TradeOrder.builder()
                .clOrdId(clOrdId)
                .origClOrdId(null)
                .parentQuoteId(quote.getQuoteId())
                .symbol(quote.getSymbol())
                .side(side)
                .ordType(type)
                .tif(tif)
                .price(price)
                .ordStatus(OrdStatus.PENDING_NEW)
                .orderQty(Math.toIntExact(quote.getQtty()))
                .custodyCd(quote.getCustodyCd())
                .acctNo(quote.getAcctNo())
                .custId(quote.getCustId())
                .cumQty(0L)
                .leavesQty(quote.getQtty())
                .open(Math.toIntExact(quote.getQtty()))
                .stopPx(price)
                .avgPx((double) 0)
                .classCd(quote.getClasscd())
                .exchange(instrument.getExchange())
                .createdTs(System.currentTimeMillis())
                .sentTs(System.currentTimeMillis())
                .lastUpdateTs(System.currentTimeMillis())
                .build();
        return co;
    }

    public static OrderSide getOrderSideByString(String side) {
        if ("B".equals(side.toUpperCase())) return BUY;
        if ("S".equals(side.toUpperCase())) return SELL;
        return null;
    }

    public static String getOrderSideByEnum(OrderSide side) {
        if (side.equals(BUY)) return "B";
        if (side.equals(SELL)) return "S";
        return null;
    }

    public static String getExchangeByFloorCode(String floorCode) {
        switch (floorCode) {
            case CommonConstants.MarketFloorCode.HOSE:
                return CommonConstants.EXCHANGE_HOSE;
            case CommonConstants.MarketFloorCode.HNX:
                return CommonConstants.EXCHANGE_HNX;
            case CommonConstants.MarketFloorCode.UPCOM:
                return CommonConstants.EXCHANGE_UPCOM;
        }
        return null;
    }


    public boolean applyExecutionReport(ExecutionReport er) throws FieldNotFound {
        String execId = er.getString(ExecID.FIELD);
        if (processedExecIds.contains(execId)) {
            return false;
        }
        processedExecIds.add(execId);
        this.lastExecId = execId;

        if (er.isSetField(OrderID.FIELD)) this.orderId = er.getString(OrderID.FIELD);
        if (er.isSetField(ClOrdID.FIELD)) this.clOrdId = er.getString(ClOrdID.FIELD);
        this.execType = er.getChar(ExecType.FIELD);
        this.ordStatus = er.getChar(OrdStatus.FIELD);

        if (er.isSetField(Symbol.FIELD)) this.symbol = er.getString(Symbol.FIELD);
        if (er.isSetField(OrderQty.FIELD)) this.orderQty = er.getInt(OrderQty.FIELD);
        if (er.isSetField(CumQty.FIELD)) this.cumQty = er.getDouble(CumQty.FIELD);
        if (er.isSetField(LeavesQty.FIELD)) this.leavesQty = er.getDouble(LeavesQty.FIELD);
        if (er.isSetField(AvgPx.FIELD)) this.avgPx = er.getDouble(AvgPx.FIELD);
        this.lastPx = er.isSetField(LastPx.FIELD) ? er.getDouble(LastPx.FIELD) : null;
        this.lastQty = er.isSetField(LastQty.FIELD) ? er.getDouble(LastQty.FIELD) : null;
        this.text = er.isSetField(Text.FIELD) ? er.getString(Text.FIELD) : null;

        this.rejected = ((this.execType == ExecType.REJECTED) || (this.ordStatus == OrdStatus.REJECTED));
        this.canceled = (this.execType == ExecType.CANCELED || this.ordStatus == OrdStatus.CANCELED);
        this.isNew = (this.execType == ExecType.NEW || this.ordStatus == OrdStatus.NEW);

        this.executed = this.cumQty;
        this.open = (int) Math.max(0, Math.round(this.orderQty - this.cumQty));

        return true;
    }


    public boolean hasOrderId() {
        return this.orderId != null && !this.orderId.isEmpty();
    }

    public enum OrderSide {BUY, SELL, SHORT_SELL, SHORT_SELL_EXEMPT, CROSS, CROSS_SHORT}

    public enum OrderType {MARKET, LIMIT, STOP, STOP_LIMIT}

    public enum OrderSource {
        AUTO,
        MANUAL
    }

    public enum OrderTIF {DAY, IOC, OPG, GTC, GTX}
    public static String getSecutiryExchange(String floorCode) {
        if (floorCode.equalsIgnoreCase(CommonConstants.MarketFloorCode.HNX)) {
            return CommonConstants.ExchangeTag207.HNX_HSTC;
        } else if (floorCode.equalsIgnoreCase(CommonConstants.MarketFloorCode.UPCOM)) {
            return CommonConstants.ExchangeTag207.UPCOM_XHNX;
        } else if (floorCode.equalsIgnoreCase(CommonConstants.MarketFloorCode.HNX_DERIVATIVE)) {
            return CommonConstants.ExchangeTag207.HNX_DERIVATIVE_XHNF;
        } else {
            return CommonConstants.ExchangeTag207.HOSE_XSTC;
        }

    }
}