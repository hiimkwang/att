package com.bsc.autotrade.listener.adapter.model;

import com.bsc.autotrade.listener.adapter.IEvent;
import com.bsc.autotrade.protocol.OddLotStockInforProtos.OddLotStockInfor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


public class OddLotStockInfo implements IEvent, java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private String symbol;
    private BigDecimal floor;
    private BigDecimal reference;
    private BigDecimal ceiling;
    private BigDecimal bidprice3;
    private long bidvol3;
    private BigDecimal bidprice2;
    private long bidvol2;
    private BigDecimal bidprice1;
    private long bidvol1;
    private BigDecimal closeprice;
    private long closevol;
    private double change;
    private BigDecimal offerprice1;
    private long offervol1;
    private BigDecimal offerprice2;
    private long offervol2;
    private BigDecimal offerprice3;
    private long offervol3;
    private long totaltrading;
    private BigDecimal totaltradingvalue;
    private BigDecimal averageprice;
    private BigDecimal open;
    private BigDecimal high;
    private BigDecimal low;
    private long foreignbuy;
    private long foreignsell;
    private long foreignremain;
    private long foreignroom;
    private long total_offer_qtty;
    private long total_bid_qtty;
    private BigDecimal prior_price;
    private long pt_match_qtty;
    private BigDecimal pt_match_price;
    private double pt_total_traded_qtty;
    private double pt_total_traded_value;
    private String status;
    private BigDecimal priceone;
    private BigDecimal pricetwo;


    private String stockid;
    private String fullname;
    private String tradingdate;
    private String floorcode;
    private String stocktype;

    private int count = 0;

    private String underlyingSymbol;
    private String maturityDate;
    private String exerciseRatio;
    private BigDecimal exercisePrice;
    private long changedTotalTrading;

    public String getUnderlyingSymbol() {
        return underlyingSymbol;
    }
    public long getChangedTotalTrading() {
        return changedTotalTrading;
    }
    public void setChangedTotalTrading(long changedTotalTrading) {
        this.changedTotalTrading = changedTotalTrading;
    }
    public void setUnderlyingSymbol(String underlyingSymbol) {
        this.underlyingSymbol = underlyingSymbol;
    }

    public String getMaturityDate() {
        return maturityDate;
    }

    public void setMaturityDate(String maturityDate) {
        this.maturityDate = maturityDate;
    }

    public String getExerciseRatio() {
        return exerciseRatio;
    }

    public void setExerciseRatio(String exerciseRatio) {
        this.exerciseRatio = exerciseRatio;
    }

    public BigDecimal getExercisePrice() {
        return exercisePrice;
    }

    public void setExercisePrice(BigDecimal exercisePrice) {
        this.exercisePrice = exercisePrice;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    private List<BigDecimal> priceStepList = new ArrayList<BigDecimal>();

    public List<BigDecimal> getPriceStepList() {
        return priceStepList;
    }

    public void setPriceStepList(List<BigDecimal> priceStepList) {
        this.priceStepList = priceStepList;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public BigDecimal getFloor() {
        return floor;
    }

    public void setFloor(BigDecimal floor) {
        this.floor = floor;
    }

    public BigDecimal getRefer() {
        return reference;
    }

    public void setRefer(BigDecimal refer) {
        this.reference = refer;
    }

    public BigDecimal getCeiling() {
        return ceiling;
    }

    public void setCeiling(BigDecimal ceiling) {
        this.ceiling = ceiling;
    }

    public BigDecimal getBidprice3() {
        return bidprice3;
    }

    public void setBidprice3(BigDecimal bidprice3) {
        this.bidprice3 = bidprice3;
    }

    public double getBidvol3() {
        return bidvol3;
    }

    public void setBidvol3(long bidvol3) {
        this.bidvol3 = bidvol3;
    }

    public BigDecimal getBidprice2() {
        return bidprice2;
    }

    public void setBidprice2(BigDecimal bidprice2) {
        this.bidprice2 = bidprice2;
    }

    public double getBidvol2() {
        return bidvol2;
    }

    public void setBidvol2(long bidvol2) {
        this.bidvol2 = bidvol2;
    }

    public BigDecimal getBidprice1() {
        return bidprice1;
    }

    public void setBidprice1(BigDecimal bidprice1) {
        this.bidprice1 = bidprice1;
    }

    public double getBidvol1() {
        return bidvol1;
    }

    public void setBidvol1(long bidvol1) {
        this.bidvol1 = bidvol1;
    }

    public BigDecimal getCloseprice() {
        return closeprice;
    }

    public void setCloseprice(BigDecimal closeprice) {
        this.closeprice = closeprice;
    }

    public double getClosevol() {
        return closevol;
    }

    public void setClosevol(long closevol) {
        this.closevol = closevol;
    }

    public double getChange() {
        return change;
    }

    public void setChange(double change) {
        this.change = change;
    }

    public BigDecimal getOfferprice1() {
        return offerprice1;
    }

    public void setOfferprice1(BigDecimal offerprice1) {
        this.offerprice1 = offerprice1;
    }

    public double getOffervol1() {
        return offervol1;
    }

    public void setOffervol1(long offervol1) {
        this.offervol1 = offervol1;
    }

    public BigDecimal getOfferprice2() {
        return offerprice2;
    }

    public void setOfferprice2(BigDecimal offerprice2) {
        this.offerprice2 = offerprice2;
    }

    public double getOffervol2() {
        return offervol2;
    }

    public void setOffervol2(long offervol2) {
        this.offervol2 = offervol2;
    }

    public BigDecimal getOfferprice3() {
        return offerprice3;
    }

    public void setOfferprice3(BigDecimal offerprice3) {
        this.offerprice3 = offerprice3;
    }

    public double getOffervol3() {
        return offervol3;
    }

    public void setOffervol3(long offervol3) {
        this.offervol3 = offervol3;
    }

    public double getTotaltrading() {
        return totaltrading;
    }

    public void setTotaltrading(long totaltrading) {
        this.totaltrading = totaltrading;
    }

    public BigDecimal getTotaltradingvalue() {
        return totaltradingvalue;
    }

    public void setTotaltradingvalue(BigDecimal totaltradingvalue) {
        this.totaltradingvalue = totaltradingvalue;
    }

    public BigDecimal getAverageprice() {
        return averageprice;
    }

    public void setAverageprice(BigDecimal averageprice) {
        this.averageprice = averageprice;
    }

    public BigDecimal getOpen() {
        return open;
    }

    public void setOpen(BigDecimal open) {
        this.open = open;
    }

    public BigDecimal getHigh() {
        return high;
    }

    public void setHigh(BigDecimal high) {
        this.high = high;
    }

    public BigDecimal getLow() {
        return low;
    }

    public void setLow(BigDecimal low) {
        this.low = low;
    }

    public double getForeignbuy() {
        return foreignbuy;
    }

    public void setForeignbuy(long foreignbuy) {
        this.foreignbuy = foreignbuy;
    }

    public double getForeignsell() {
        return foreignsell;
    }

    public void setForeignsell(long foreignsell) {
        this.foreignsell = foreignsell;
    }

    public double getForeignremain() {
        return foreignremain;
    }

    public void setForeignremain(long foreignremain) {
        this.foreignremain = foreignremain;
    }

    public double getForeignroom() {
        return foreignroom;
    }

    public void setForeignroom(long foreignroom) {
        this.foreignroom = foreignroom;
    }

    public double getTotal_offer_qtty() {
        return total_offer_qtty;
    }

    public void setTotal_offer_qtty(long total_offer_qtty) {
        this.total_offer_qtty = total_offer_qtty;
    }

    public double getTotal_bid_qtty() {
        return total_bid_qtty;
    }

    public void setTotal_bid_qtty(long total_bid_qtty) {
        this.total_bid_qtty = total_bid_qtty;
    }

    public BigDecimal getPrior_price() {
        return prior_price;
    }

    public void setPrior_price(BigDecimal prior_price) {
        this.prior_price = prior_price;
    }

    public double getPt_match_qtty() {
        return pt_match_qtty;
    }

    public void setPt_match_qtty(long pt_match_qtty) {
        this.pt_match_qtty = pt_match_qtty;
    }

    public BigDecimal getPt_match_price() {
        return pt_match_price;
    }

    public void setPt_match_price(BigDecimal pt_match_price) {
        this.pt_match_price = pt_match_price;
    }

    public double getPt_total_traded_qtty() {
        return pt_total_traded_qtty;
    }

    public void setPt_total_traded_qtty(double pt_total_traded_qtty) {
        this.pt_total_traded_qtty = pt_total_traded_qtty;
    }

    public double getPt_total_traded_value() {
        return pt_total_traded_value;
    }

    public void setPt_total_traded_value(double pt_total_traded_value) {
        this.pt_total_traded_value = pt_total_traded_value;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getPriceone() {
        return priceone;
    }

    public void setPriceone(BigDecimal priceone) {
        this.priceone = priceone;
    }

    public BigDecimal getPricetwo() {
        return pricetwo;
    }

    public void setPricetwo(BigDecimal pricetwo) {
        this.pricetwo = pricetwo;
    }

    public BigDecimal getReference() {
        return reference;
    }

    public void setReference(BigDecimal reference) {
        this.reference = reference;
    }

    public String getStockid() {
        return stockid;
    }

    public void setStockid(String stockid) {
        this.stockid = stockid;
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public String getTradingdate() {
        return tradingdate;
    }

    public void setTradingdate(String tradingdate) {
        this.tradingdate = tradingdate;
    }

    public String getFloorcode() {
        return floorcode;
    }

    public void setFloorcode(String floorcode) {
        this.floorcode = floorcode;
    }

    public String getStocktype() {
        return stocktype;
    }

    public void setStocktype(String stocktype) {
        this.stocktype = stocktype;
    }

    public OddLotStockInfo copyFromOddLotStockInfor(OddLotStockInfor stock) {
        //this.id = stock.getId();
        this.symbol = stock.getSymbol();
        this.stockid = stock.getStockId();
        this.fullname = stock.getFullName();
        this.tradingdate = stock.getTradingdate();
        this.floorcode = stock.getFloorCode();
        this.stocktype = stock.getStockType();
        this.maturityDate = stock.getMaturityDate();
        this.underlyingSymbol = stock.getUnderlyingSymbol().trim();
        this.exerciseRatio = stock.getExerciseRatio();

        if (null != stock.getCeiling() && !("").equalsIgnoreCase(stock.getCeiling())) {
            this.ceiling = new BigDecimal(stock.getCeiling().toString());
        }

        if (null != stock.getFloor() && !("").equalsIgnoreCase(stock.getFloor())) {
            this.floor = new BigDecimal(stock.getFloor().toString());
        }

        if (null != stock.getReference() && !("").equalsIgnoreCase(stock.getReference())) {
            this.reference = new BigDecimal(stock.getReference().toString());
        }

        if (null != stock.getBidPrice3() && !("").equalsIgnoreCase(stock.getBidPrice3())) {
            this.bidprice3 = new BigDecimal(stock.getBidPrice3().toString());
        }

        if (null != stock.getBidVol3() && !("").equalsIgnoreCase(stock.getBidVol3())) {
            //this.bidvol3 = Long.parseLong(stock.getBidVol3());
            BigDecimal parseBidvol3 = new BigDecimal(stock.getBidVol3().toString());
            this.bidvol3 = parseBidvol3.longValue();
        }

        if (null != stock.getBidPrice2() && !("").equalsIgnoreCase(stock.getBidPrice2())) {
            this.bidprice2 = new BigDecimal(stock.getBidPrice2().toString());
        }

        if (null != stock.getBidVol2() && !("").equalsIgnoreCase(stock.getBidVol2())) {
            //this.bidvol2 = Long.parseLong(stock.getBidVol2().toString());
            BigDecimal parseBidvol2 = new BigDecimal(stock.getBidVol2().toString());
            this.bidvol2 = parseBidvol2.longValue();
        }

        if (null != stock.getBidPrice1() && (stock.getBidPrice1().equalsIgnoreCase("ATO") || stock.getBidPrice1().equalsIgnoreCase("ATC"))) {
            //this.bidprice1 = new BigDecimal(stock.getCeiling().toString());
            return null;
        } else if (null != stock.getBidPrice1() && !("").equalsIgnoreCase(stock.getBidPrice1())) {
            this.bidprice1 = new BigDecimal(stock.getBidPrice1().toString());
        }

        if (null != stock.getBidVol1() && !("").equalsIgnoreCase(stock.getBidVol1())) {
            //this.bidvol1 = Long.parseLong(stock.getBidVol1().toString());
            BigDecimal parseBidvol1 = new BigDecimal(stock.getBidVol1().toString());
            this.bidvol1 = parseBidvol1.longValue();
        }

        if (null != stock.getClosePrice() && !("").equalsIgnoreCase(stock.getClosePrice())) {
            this.closeprice = new BigDecimal(stock.getClosePrice().toString());
        }

        if (null != stock.getCloseVol() && !("").equalsIgnoreCase(stock.getCloseVol())) {
            //this.closevol = Long.parseLong(stock.getCloseVol().toString());
            BigDecimal parseClosevol = new BigDecimal(stock.getCloseVol().toString());
            this.closevol = parseClosevol.longValue();
        }

        if (null != stock.getChange() && !("").equalsIgnoreCase(stock.getChange())) {
            this.change = Double.parseDouble(stock.getChange().toString());
        }

        if (null != stock.getOfferPrice1() && (stock.getOfferPrice1().equalsIgnoreCase("ATO") || stock.getOfferPrice1().equalsIgnoreCase("ATC"))) {
            //this.offerprice1 = new BigDecimal(stock.getFloor().toString());
            return null;
        } else if (null != stock.getOfferPrice1() && !("").equalsIgnoreCase(stock.getOfferPrice1())) {
            this.offerprice1 = new BigDecimal(stock.getOfferPrice1().toString());
        }


        if (null != stock.getOfferVol1() && !("").equalsIgnoreCase(stock.getOfferVol1())) {
            //this.offervol1 = Long.parseLong(stock.getOfferVol1().toString());
            BigDecimal parseOffervol1 = new BigDecimal(stock.getOfferVol1().toString());
            this.offervol1 = parseOffervol1.longValue();
        }

        if (null != stock.getOfferPrice2() && !("").equalsIgnoreCase(stock.getOfferPrice2())) {
            this.offerprice2 = new BigDecimal(stock.getOfferPrice2().toString());
        }

        if (null != stock.getOfferVol2() && !("").equalsIgnoreCase(stock.getOfferVol2())) {
            //this.offervol2 = Long.parseLong(stock.getOfferVol2().toString());
            BigDecimal parseOffervol2 = new BigDecimal(stock.getOfferVol2().toString());
            this.offervol2 = parseOffervol2.longValue();
        }

        if (null != stock.getOfferPrice3() && !("").equalsIgnoreCase(stock.getOfferPrice3())) {
            this.offerprice3 = new BigDecimal(stock.getOfferPrice3().toString());
        }

        if (null != stock.getOfferVol3() && !("").equalsIgnoreCase(stock.getOfferVol3())) {
            //this.offervol3 = Long.parseLong(stock.getOfferVol3().toString());
            BigDecimal parseOffervol3 = new BigDecimal(stock.getOfferVol3().toString());
            this.offervol3 = parseOffervol3.longValue();
        }

        if (null != stock.getTotalTrading() && !("").equalsIgnoreCase(stock.getTotalTrading())) {
            //this.totaltrading = Long.parseLong(stock.getTotalTrading().toString());
            BigDecimal parseTotaltrading = new BigDecimal(stock.getTotalTrading().toString());
            this.totaltrading = parseTotaltrading.longValue();
        }

        if (null != stock.getTotalTradingValue() && !("").equalsIgnoreCase(stock.getTotalTradingValue())) {
            this.totaltradingvalue = new BigDecimal(stock.getTotalTradingValue().toString());
        }

        if (null != stock.getAveragePrice() && !("").equalsIgnoreCase(stock.getAveragePrice())) {
            this.averageprice = new BigDecimal(stock.getAveragePrice().toString());
        }

        if (null != stock.getOpen() && !("").equalsIgnoreCase(stock.getOpen())) {
            this.open = new BigDecimal(stock.getOpen().toString());
        }

        if (null != stock.getHigh() && !("").equalsIgnoreCase(stock.getHigh())) {
            this.high = new BigDecimal(stock.getHigh().toString());
        }

        if (null != stock.getLow() && !("").equalsIgnoreCase(stock.getLow())) {
            this.low = new BigDecimal(stock.getLow().toString());
        }

        if (null != stock.getForeignBuy() && !("").equalsIgnoreCase(stock.getForeignBuy())) {
            //this.foreignbuy = Long.parseLong(stock.getForeignBuy().toString());
            BigDecimal parseForeignbuy = new BigDecimal(stock.getForeignBuy().toString());
            this.foreignbuy = parseForeignbuy.longValue();
        }

        if (null != stock.getForeignSell() && !("").equalsIgnoreCase(stock.getForeignSell())) {
            //this.foreignsell = Long.parseLong(stock.getForeignSell().toString());
            BigDecimal parseForeignsell = new BigDecimal(stock.getForeignSell().toString());
            this.foreignsell = parseForeignsell.longValue();
        }

        if (null != stock.getForeignRemain() && !("").equalsIgnoreCase(stock.getForeignRemain())) {
            //this.foreignremain = Long.parseLong(stock.getForeignRemain().toString());
            BigDecimal parseForeignremain = new BigDecimal(stock.getForeignRemain().toString());
            this.foreignremain = parseForeignremain.longValue();
        }

        if (null != stock.getForeignRoom() && !("").equalsIgnoreCase(stock.getForeignRoom())) {
            //this.foreignroom = Long.parseLong(stock.getForeignRoom().toString());
            BigDecimal parseForeignroom = new BigDecimal(stock.getForeignRoom().toString());
            this.foreignroom = parseForeignroom.longValue();
        }

        if (null != stock.getTOTALOFFERQTTY() && !("").equalsIgnoreCase(stock.getTOTALOFFERQTTY())) {
            //this.total_offer_qtty = Long.parseLong(stock.getTOTALOFFERQTTY().toString());
            BigDecimal parseTotalOfferQtty = new BigDecimal(stock.getTOTALOFFERQTTY().toString());
            this.total_offer_qtty = parseTotalOfferQtty.longValue();
        }

        if (null != stock.getTOTALBIDQTTY() && !("").equalsIgnoreCase(stock.getTOTALBIDQTTY())) {
            //this.total_bid_qtty = Long.parseLong(stock.getTOTALBIDQTTY().toString());
            BigDecimal parseTotalBidQtty = new BigDecimal(stock.getTOTALBIDQTTY().toString());
            this.total_bid_qtty = parseTotalBidQtty.longValue();
        }

        if (null != stock.getPRIORPRICE() && !("").equalsIgnoreCase(stock.getPRIORPRICE())) {
            this.prior_price = new BigDecimal(stock.getPRIORPRICE().toString());
        }

        if (null != stock.getPTMATCHQTTY() && !("").equalsIgnoreCase(stock.getPTMATCHQTTY())) {
            //this.pt_match_qtty = Long.parseLong(stock.getPTMATCHQTTY().toString());
            BigDecimal parsePtMatchQtty = new BigDecimal(stock.getPTMATCHQTTY().toString());
            this.pt_match_qtty = parsePtMatchQtty.longValue();
        }

        if (null != stock.getPTMATCHPRICE() && !("").equalsIgnoreCase(stock.getPTMATCHPRICE())) {
            this.pt_match_price = new BigDecimal(stock.getPTMATCHPRICE().toString());
        }

        if (null != stock.getPTTOTALTRADEDQTTY() && !("").equalsIgnoreCase(stock.getPTTOTALTRADEDQTTY())) {
            this.pt_total_traded_qtty = Double.parseDouble(stock.getPTTOTALTRADEDQTTY().toString());
        }

        if (null != stock.getPTTOTALTRADEDVALUE() && !("").equalsIgnoreCase(stock.getPTTOTALTRADEDVALUE())) {
            this.pt_total_traded_value = Double.parseDouble(stock.getPTTOTALTRADEDVALUE().toString());
        }
        this.status = stock.getStatus();

        if (null != stock.getPriceOne() && !("").equalsIgnoreCase(stock.getPriceOne())) {
            this.priceone = new BigDecimal(stock.getPriceOne().toString());
        }

        if (null != stock.getPriceTwo() && !("").equalsIgnoreCase(stock.getPriceTwo())) {
            this.pricetwo = new BigDecimal(stock.getPriceTwo().toString());
        }
        if (null != stock.getExercisePrice() && !("").equalsIgnoreCase(stock.getExercisePrice())) {
            this.exercisePrice = new BigDecimal(stock.getExercisePrice().toString());
        }

        return this;

    }

    public String toString() {
        StringBuffer sb = new StringBuffer();
        sb.append("symbol:" + symbol);
        sb.append(",floor:" + floor);
        sb.append(",reference:" + reference);
        sb.append(",ceiling:" + ceiling);
        sb.append(",bidprice3:" + bidprice3);
        sb.append(",bidvol3:" + bidvol3);
        sb.append(",bidprice2:" + bidprice2);
        sb.append(",bidvol2:" + bidvol2);
        sb.append(",bidprice1:" + bidprice1);
        sb.append(",bidvol1:" + bidvol1);
        sb.append(",closeprice:" + closeprice);
        sb.append(",closevol:" + closevol);
        sb.append(",change:" + change);
        sb.append(",offerprice1:" + offerprice1);
        sb.append(",offervol1:" + offervol1);
        sb.append(",offerprice2:" + offerprice2);
        sb.append(",offervol2:" + offervol2);
        sb.append(",offerprice3:" + offerprice3);
        sb.append(",offervol3:" + offervol3);
        sb.append(",totaltrading:" + totaltrading);
        sb.append(",totaltradingvalue:" + totaltradingvalue);
        sb.append(",averageprice:" + averageprice);
        sb.append(",open:" + open);
        sb.append(",high:" + high);
        sb.append(",low:" + low);
        sb.append(",foreignbuy:" + foreignbuy);
        sb.append(",foreignsell:" + foreignsell);
        sb.append(",foreignremain:" + foreignremain);
        sb.append(",foreignroom:" + foreignroom);
        sb.append(",total_offer_qtty:" + total_offer_qtty);
        sb.append(",total_bid_qtty:" + total_bid_qtty);
        sb.append(",prior_price:" + prior_price);
        sb.append(",pt_match_qtty:" + pt_match_qtty);
        sb.append(",pt_match_price:" + pt_match_price);
        sb.append(",pt_total_traded_qtty:" + pt_total_traded_qtty);
        sb.append(",pt_total_traded_value:" + pt_total_traded_value);
        sb.append(",status:" + status);
        sb.append(",priceone:" + priceone);
        sb.append(",pricetwo:" + pricetwo);
        sb.append(",stockid:" + stockid);
        sb.append(",fullname:" + fullname);
        sb.append(",tradingdate:" + tradingdate);
        sb.append(",floorcode:" + floorcode);
        sb.append(",underlyingSymbol:" + underlyingSymbol);
        sb.append(",stocktype:" + stocktype);
        return sb.toString();
    }

    public String toString2(OddLotStockInfor stock) {
        StringBuffer sb = new StringBuffer();
        sb.append("symbol:" + stock.getSymbol());
        sb.append(",floor:" + stock.getFloor());
        sb.append(",reference:" + stock.getReference());
        sb.append(",ceiling:" + stock.getCeiling());
        sb.append(",bidprice3:" + stock.getBidPrice3());
        sb.append(",bidvol3:" + stock.getBidVol3());
        sb.append(",bidprice2:" + stock.getBidPrice2());
        sb.append(",bidvol2:" + stock.getBidVol2());
        sb.append(",bidprice1:" + stock.getBidPrice1());
        sb.append(",bidvol1:" + stock.getBidVol1());
        sb.append(",closeprice:" + stock.getClosePrice());
        sb.append(",closevol:" + stock.getCloseVol());
        sb.append(",change:" + stock.getChange());
        sb.append(",offerprice1:" + stock.getOfferPrice1());
        sb.append(",offervol1:" + stock.getOfferVol1());
        sb.append(",offerprice2:" + stock.getOfferPrice2());
        sb.append(",offervol2:" + stock.getOfferVol2());
        sb.append(",offerprice3:" + stock.getOfferPrice3());
        sb.append(",offervol3:" + stock.getOfferVol3());
        sb.append(",totaltrading:" + stock.getTotalTrading());
        sb.append(",totaltradingvalue:" + stock.getTotalTradingValue());
        sb.append(",averageprice:" + stock.getAveragePrice());
        sb.append(",open:" + stock.getOpen());
        sb.append(",high:" + stock.getHigh());
        sb.append(",low:" + stock.getLow());
        sb.append(",foreignbuy:" + stock.getForeignBuy());
        sb.append(",foreignsell:" + stock.getForeignSell());
        sb.append(",foreignremain:" + stock.getForeignRemain());
        sb.append(",foreignroom:" + stock.getForeignRoom());
        sb.append(",total_offer_qtty:" + stock.getTOTALOFFERQTTY());
        sb.append(",total_bid_qtty:" + stock.getTOTALBIDQTTY());
        sb.append(",prior_price:" + stock.getPRIORPRICE());
        sb.append(",pt_match_qtty:" + stock.getPTMATCHQTTY());
        sb.append(",pt_match_price:" + stock.getPTMATCHPRICE());
        sb.append(",pt_total_traded_qtty:" + stock.getPTTOTALTRADEDQTTY());
        sb.append(",pt_total_traded_value:" + stock.getPTTOTALTRADEDVALUE());
        sb.append(",status:" + stock.getStatus());
        sb.append(",priceone:" + stock.getPriceOne());
        sb.append(",pricetwo:" + stock.getPriceTwo());
        sb.append(",stockid:" + stockid);
        sb.append(",fullname:" + fullname);
        sb.append(",tradingdate:" + tradingdate);
        sb.append(",floorcode:" + floorcode);
        sb.append(",underlyingSymbol:" + underlyingSymbol);
        sb.append(",stocktype:" + stocktype);

        return sb.toString();
    }

}