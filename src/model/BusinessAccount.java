package model;

import java.math.BigDecimal;

public class BusinessAccount extends Account {
    private BigDecimal monthlyFee;

    public BusinessAccount(Customer customer, BigDecimal depositLimit, BigDecimal withdrawLimit, BigDecimal transferLimit, BigDecimal monthlyFee) {
        super(customer, depositLimit, withdrawLimit, transferLimit);
        this.monthlyFee = monthlyFee;
    }

    public BusinessAccount(Customer customer) {
        super(customer);
        this.monthlyFee = new BigDecimal(100);
    }

    public BigDecimal applyMonthlyFee() {
        checkAccountNotClosed();
        setBalance(this.getBalance().subtract(this.monthlyFee));
        return this.getBalance();
    }
}
