package model;

import java.math.BigDecimal;

public class ForeignCurrencyAccount extends Account {
    private Currency currency;

    public ForeignCurrencyAccount(Customer customer, BigDecimal depositLimit, BigDecimal withdrawLimit, Currency currency) {
        super(customer, depositLimit, withdrawLimit);
        this.currency = currency;
    }

    public ForeignCurrencyAccount(Customer customer, Currency currency) {
        super(customer);
        this.currency = currency;
    }

    public BigDecimal getBalanceInPLN() {
        return this.getBalance().multiply(ExchangeRates.getBuyRate(this.currency));
    }
}
