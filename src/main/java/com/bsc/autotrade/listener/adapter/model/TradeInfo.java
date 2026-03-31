package com.bsc.autotrade.listener.adapter.model;

import com.bsc.autotrade.listener.adapter.IEvent;
import com.bsc.autotrade.protocol.TransLogProtos.TransLog;

import java.math.BigDecimal;
import java.util.UUID;


public class TradeInfo implements IEvent, java.io.Serializable {


    private static final long serialVersionUID = 1L;

    private String id;
    private String sequencemsg;
    private String tradingdate;
    private String symbol;
    private String formattedtime;
    private String lastcolor;
    private BigDecimal formattedmatchprice;
    private String changecolor;
    private BigDecimal formattedchangevalue;
    private long formattedvol;
    private long formattedaccvol;
    private BigDecimal formattedaccval;
    private int count = 0;

    public TradeInfo() {
        id = UUID.randomUUID().toString();
    }
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getSequencemsg() {
        return sequencemsg;
    }
    public void setSequencemsg(String sequencemsg) {
        this.sequencemsg = sequencemsg;
    }
    public String getTradingdate() {
        return tradingdate;
    }
    public void setTradingdate(String tradingdate) {
        this.tradingdate = tradingdate;
    }
    public String getSymbol() {
        return symbol;
    }
    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }
    public String getFormattedtime() {
        return formattedtime;
    }
    public void setFormattedtime(String formattedtime) {
        this.formattedtime = formattedtime;
    }
    public String getLastcolor() {
        return lastcolor;
    }
    public void setLastcolor(String lastcolor) {
        this.lastcolor = lastcolor;
    }
    public BigDecimal getFormattedmatchprice() {
        return formattedmatchprice;
    }
    public void setFormattedmatchprice(BigDecimal formattedmatchprice) {
        this.formattedmatchprice = formattedmatchprice;
    }
    public String getChangecolor() {
        return changecolor;
    }
    public void setChangecolor(String changecolor) {
        this.changecolor = changecolor;
    }
    public BigDecimal getFormattedchangevalue() {
        return formattedchangevalue;
    }
    public void setFormattedchangevalue(BigDecimal formattedchangevalue) {
        this.formattedchangevalue = formattedchangevalue;
    }
    public double getFormattedvol() {
        return formattedvol;
    }
    public void setFormattedvol(long formattedvol) {
        this.formattedvol = formattedvol;
    }
    public long getFormattedaccvol() {
        return formattedaccvol;
    }
    public void setFormattedaccvol(long formattedaccvol) {
        this.formattedaccvol = formattedaccvol;
    }
    public BigDecimal getFormattedaccval() {
        return formattedaccval;
    }
    public void setFormattedaccval(BigDecimal formattedaccval) {
        this.formattedaccval = formattedaccval;
    }


    public int getCount() {
        return count;
    }
    public void setCount(int count) {
        this.count = count;
    }
    public TradeInfo copyFromTransLog(TransLog tran){
        this.id = tran.getId();
        //this.sequencemsg = (String) tran.getSequenceMsg();
        this.tradingdate = tran.getTradingdate();
        this.symbol = tran.getSymbol();
        this.formattedtime = tran.getFormattedTime();
        this.lastcolor = tran.getLastColor();
        if(null != tran.getFormattedMatchPrice() && !("").equalsIgnoreCase(tran.getFormattedMatchPrice())){
            this.formattedmatchprice = new BigDecimal(tran.getFormattedMatchPrice());
        }
        this.changecolor = tran.getChangeColor();
        if(null != tran.getFormattedChangeValue() && !("").equalsIgnoreCase(tran.getFormattedChangeValue())){
            this.formattedchangevalue = new BigDecimal(tran.getFormattedChangeValue());
        }
        if(null != tran.getFormattedVol() && !("").equalsIgnoreCase(tran.getFormattedVol())){
            BigDecimal parseFormattedvol = new BigDecimal(tran.getFormattedVol());
            this.formattedvol = parseFormattedvol.longValue();
            //this.formattedvol = Long.parseLong(tran.getFormattedVol());
        }

        if(null != tran.getFormattedAccVol() && !("").equalsIgnoreCase(tran.getFormattedAccVol())){
            BigDecimal parseFormattedaccvol = new BigDecimal(tran.getFormattedAccVol());
            this.formattedaccvol = parseFormattedaccvol.longValue();
            //this.formattedaccvol = Long.parseLong(tran.getFormattedAccVol());
        }

        if(null != tran.getFormattedAccVal() && !("").equalsIgnoreCase(tran.getFormattedAccVal())){
            this.formattedaccval = new BigDecimal(tran.getFormattedAccVal());
        }

        return this;
    }

    public String toString(){
        StringBuffer sb = new StringBuffer();
        sb.append("id:");
        sb.append(id);
        sb.append(",sequencemsg:");
        sb.append(sequencemsg);
        sb.append(",tradingdate:");
        sb.append(tradingdate);
        sb.append(",symbol:");
        sb.append(symbol);
        sb.append(",formattedtime:");
        sb.append(formattedtime);
        sb.append(",lastcolor:");
        sb.append(lastcolor);
        sb.append(",formattedmatchprice:");
        sb.append(formattedmatchprice);
        sb.append(",changecolor:");
        sb.append(changecolor);
        sb.append(",formattedchangevalue:");
        sb.append(formattedchangevalue);
        sb.append(",formattedvol:");
        sb.append(formattedvol);
        sb.append(",formattedaccvol:");
        sb.append(formattedaccvol);
        sb.append(",formattedaccval:");
        sb.append(formattedaccval);
        sb.append(",count:");
        sb.append(count);


        return sb.toString();
    }

    public String toString2(TransLog tran ){
        StringBuffer sb = new StringBuffer();
        sb.append("id:");
        sb.append(tran.getId());
        sb.append(",sequencemsg:");
        sb.append(sequencemsg);
        sb.append(",tradingdate:");
        sb.append(tran.getTradingdate());
        sb.append(",symbol:");
        sb.append(tran.getSymbol());
        sb.append(",formattedtime:");
        sb.append(tran.getFormattedTime());
        sb.append(",lastcolor:");
        sb.append(tran.getLastColor());
        sb.append(",formattedmatchprice:");
        sb.append(tran.getFormattedMatchPrice());
        sb.append(",changecolor:");
        sb.append(tran.getChangeColor());
        sb.append(",formattedchangevalue:");
        sb.append(tran.getFormattedChangeValue());
        sb.append(",formattedvol:");
        sb.append(tran.getFormattedVol());
        sb.append(",formattedaccvol:");
        sb.append(tran.getFormattedAccVol());
        sb.append(",formattedaccval:");
        sb.append(tran.getFormattedAccVal());
        sb.append(",count:");
        sb.append(count);


        return sb.toString();
    }

    public static TradeInfo getTradeInfo(StockInfo stockInfo) {
        TradeInfo tradeInfo = new TradeInfo();
        tradeInfo.tradingdate = stockInfo.getTradingdate();
        tradeInfo.symbol = stockInfo.getSymbol();
        tradeInfo.formattedmatchprice = stockInfo.getCloseprice() != null ? stockInfo.getCloseprice() : BigDecimal.ZERO;
        tradeInfo.formattedchangevalue = new BigDecimal(String.valueOf(stockInfo.getChange()));
        tradeInfo.formattedvol = stockInfo.getChangedTotalTrading();
        tradeInfo.formattedaccvol = (long)stockInfo.getTotaltrading();
        tradeInfo.formattedaccval = stockInfo.getTotaltradingvalue();
        return tradeInfo;
    }

    public static TradeInfo getTradeInfo(TransLog trans) {
        TradeInfo tradeInfo = new TradeInfo();
        tradeInfo.copyFromTransLog(trans);
        return tradeInfo;
    }
}
