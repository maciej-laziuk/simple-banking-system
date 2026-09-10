package model;

import java.math.BigDecimal;

public class ForeignCurrencyAccount extends Account {

    public ForeignCurrencyAccount(Customer customer, BigDecimal depositLimit, BigDecimal withdrawLimit, BigDecimal transferlimit, Currency currency) {
        super(customer, depositLimit, withdrawLimit, transferlimit, currency);
        if (currency.equals(Currency.PLN)){
            throw new IllegalArgumentException("Error: This is a foreign currency account - the currency must be different than PLN.");
        }
    }

    public ForeignCurrencyAccount(Customer customer, Currency currency) {
        this(customer, new BigDecimal(1000), new BigDecimal(1000), new BigDecimal(1000), currency);
    }
//    public ForeignCurrencyAccount(Customer customer, Currency currency) {
//        super(customer, currency);
//        if (currency.equals(Currency.PLN)){
//            throw new IllegalArgumentException("Error: This is a foreign currency account - the currency must be different than PLN.");
//        }
//    }

    public BigDecimal getBalanceInPLN() {
        return this.getBalance().multiply(ExchangeRates.getBuyRate(this.getCurrency()));
    }
}
