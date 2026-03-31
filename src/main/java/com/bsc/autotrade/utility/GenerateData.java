package com.bsc.autotrade.utility;

import com.bsc.autotrade.model.Quote;

import java.math.BigDecimal;
import java.util.Random;

import static com.bsc.autotrade.constant.CommonConstants.InvestCycle.DAILY;
import static com.bsc.autotrade.constant.CommonConstants.InvestCycle.ONCE;

public class GenerateData {

    public static long genQttySize(long fromQtty, long toQtty) {
        int f_qtty = (int) fromQtty;
        int t_qtty = (int) toQtty;
        int range = (t_qtty - f_qtty) + 1;
        Random rand = new Random();
        int etc = 100;
        int randomNum = rand.nextInt(range);
        int qtty_size = (randomNum + f_qtty) / etc;
        return qtty_size * etc;
    }

    public static BigDecimal generatePrice(BigDecimal priceFL, BigDecimal priceCE, BigDecimal price, int priceDelta) {
        if (priceFL != null && priceCE != null && price != null) {
            BigDecimal newPrice = price.add(BigDecimal.valueOf(priceDelta));

            if (newPrice.compareTo(priceFL) < 0) {
                newPrice = priceFL;
            }
            if (newPrice.compareTo(priceCE) > 0) {
                newPrice = priceCE;
            }

            return newPrice;
        }
        return null;
    }
    public static String genKeyCache(String cycle, String investDay, String orderTime){
        if (DAILY.equalsIgnoreCase(cycle)) {
            return cycle.toLowerCase() + "__" + orderTime;
        }
        if (ONCE.equalsIgnoreCase(cycle)) {
            return cycle.toLowerCase() + "__" + orderTime;
        }
        return cycle + "_" + investDay + "_" + orderTime;
    }
}
