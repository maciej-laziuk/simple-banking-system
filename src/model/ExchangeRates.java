package model;

import java.math.BigDecimal;

public class ExchangeRates {
    private static BigDecimal plnBuy = new BigDecimal("1.00");
    private static BigDecimal plnSell = new BigDecimal("1.00");
    private static BigDecimal gbpBuy = new BigDecimal("4.9176");
    private static BigDecimal gbpSell = new BigDecimal("4.9612");
    private static BigDecimal usdBuy = new BigDecimal("3.6733");
    private static BigDecimal usdSell = new BigDecimal("3.6921");
    private static BigDecimal eurBuy = new BigDecimal("4.2140");
    private static BigDecimal eurSell = new BigDecimal("4.2992");

    public static void setGbpBuy(BigDecimal gbpBuy) {
        ExchangeRates.gbpBuy = gbpBuy;
    }

    public static void setGbpSell(BigDecimal gbpSell) {
        ExchangeRates.gbpSell = gbpSell;
    }

    public static void setUsdBuy(BigDecimal usdBuy) {
        ExchangeRates.usdBuy = usdBuy;
    }

    public static void setUsdSell(BigDecimal usdSell) {
        ExchangeRates.usdSell = usdSell;
    }

    public static void setEurBuy(BigDecimal eurBuy) {
        ExchangeRates.eurBuy = eurBuy;
    }

    public static void setEurSell(BigDecimal eurSell) {
        ExchangeRates.eurSell = eurSell;
    }

    public static BigDecimal getBuyRate(Currency currency) {
        return switch (currency) {
            case PLN -> ExchangeRates.plnBuy;
            case GBP -> ExchangeRates.gbpBuy;
            case USD -> ExchangeRates.usdBuy;
            case EUR -> ExchangeRates.eurBuy;
        };
    }

    public static BigDecimal getSellRate(Currency currency) {
        return switch (currency) {
            case PLN -> ExchangeRates.plnSell;
            case GBP -> ExchangeRates.gbpSell;
            case USD -> ExchangeRates.usdSell;
            case EUR -> ExchangeRates.eurSell;
        };
    }
}