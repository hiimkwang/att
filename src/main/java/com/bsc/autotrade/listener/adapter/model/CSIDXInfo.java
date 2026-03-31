package com.bsc.autotrade.listener.adapter.model;

import com.bsc.autotrade.listener.adapter.IEvent;
import com.bsc.autotrade.protocol.CSIDXInforProtos;

import java.math.BigDecimal;

public class CSIDXInfo implements IEvent, java.io.Serializable {

    private static final long serialVersionUID = 1L;
    private String id;
    private String indexCode;
    private String stockNo;
    private String symbol;
    private long totalQtty;
    private long weighted;
    private String addDate;
    private String indexId;
    private String floorCode;
    private String tradingDate;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getIndexCode() {
        return indexCode;
    }

    public void setIndexCode(String indexCode) {
        this.indexCode = indexCode;
    }

    public String getStockNo() {
        return stockNo;
    }

    public void setStockNo(String stockNo) {
        this.stockNo = stockNo;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public long getTotalQtty() {
        return totalQtty;
    }

    public void setTotalQtty(long totalQtty) {
        this.totalQtty = totalQtty;
    }

    public long getWeighted() {
        return weighted;
    }

    public void setWeighted(long weighted) {
        this.weighted = weighted;
    }

    public String getAddDate() {
        return addDate;
    }

    public void setAddDate(String addDate) {
        this.addDate = addDate;
    }

    public String getIndexId() {
        return indexId;
    }

    public void setIndexId(String indexId) {
        this.indexId = indexId;
    }

    public String getFloorCode() {
        return floorCode;
    }

    public void setFloorCode(String floorCode) {
        this.floorCode = floorCode;
    }

    public String getTradingDate() {
        return tradingDate;
    }

    public void setTradingDate(String tradingDate) {
        this.tradingDate = tradingDate;
    }

    public CSIDXInfo copyFromCSIDXInfor(CSIDXInforProtos.CSIDXInfor csidxInfo) {
        this.id = csidxInfo.getId();
        this.stockNo = csidxInfo.getStockNo();
        this.symbol = csidxInfo.getSymbol();
        if (null != csidxInfo.getTotalQtty() && !("").equalsIgnoreCase(csidxInfo.getTotalQtty())) {
            BigDecimal parseTotalQtty = new BigDecimal(csidxInfo.getTotalQtty());
            this.totalQtty = parseTotalQtty.longValue();
        }
        if (null != csidxInfo.getWeighted() && !("").equalsIgnoreCase(csidxInfo.getWeighted())) {
            BigDecimal parseWeighted = new BigDecimal(csidxInfo.getWeighted());
            this.weighted = parseWeighted.longValue();
        }
        this.addDate = csidxInfo.getAddDate();

        if (csidxInfo.getIndexCode() != null && !csidxInfo.getIndexCode().isEmpty()) {
            if (csidxInfo.getIndexCode().equalsIgnoreCase("10")) {
                this.indexCode = "VNINDEX";
            } else if (csidxInfo.getIndexCode().equalsIgnoreCase("02")) {
                this.indexCode = "HNX";
            } else if (csidxInfo.getIndexCode().equalsIgnoreCase("04")) {
                this.indexCode = "UPCOM";
            } else if (csidxInfo.getIndexCode().equalsIgnoreCase("30")) {
                this.indexCode = "VN30";
            } else if (csidxInfo.getIndexCode().equalsIgnoreCase("HNX30")) {
                this.indexCode = "HNX30";
            } else {
                this.indexCode = csidxInfo.getIndexCode();
            }
        }
        this.indexId = csidxInfo.getIndexId();
        this.floorCode = csidxInfo.getFloorCode();
        this.tradingDate = csidxInfo.getTradingDate();
        return this;
    }

    @Override
    public String toString() {
        final StringBuffer sb = new StringBuffer("CSIDXInfo{");
        sb.append("id='").append(id).append('\'');
        sb.append(", indexCode='").append(indexCode).append('\'');
        sb.append(", stockNo='").append(stockNo).append('\'');
        sb.append(", symbol='").append(symbol).append('\'');
        sb.append(", totalQtty=").append(totalQtty);
        sb.append(", weighted=").append(weighted);
        sb.append(", addDate='").append(addDate).append('\'');
        sb.append(", indexId='").append(indexId).append('\'');
        sb.append(", floorCode='").append(floorCode).append('\'');
        sb.append(", tradingDate='").append(tradingDate).append('\'');
        sb.append('}');
        return sb.toString();
    }
}
