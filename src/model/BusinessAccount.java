package model;

import service.InterestBearing;

import java.math.BigDecimal;

public class BusinessAccount extends Account implements InterestBearing {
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
        Bank.getInstance().collectFee(monthlyFee);
        return this.getBalance();
    }


    @Override
    public void applyPeriod() {
        applyMonthlyFee();
    }
}
