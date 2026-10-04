package model;

import service.InterestBearing;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CreditAccount extends Account implements InterestBearing {
    private BigDecimal creditLimit;
    private BigDecimal interestRate;

    public CreditAccount(Customer customer, BigDecimal depositLimit, BigDecimal withdrawLimit, BigDecimal transferLimit, BigDecimal creditLimit, BigDecimal interestRate) {
        super(customer, depositLimit, withdrawLimit, transferLimit);
        this.creditLimit = creditLimit;
        this.interestRate = interestRate;
        this.setBalance(this.creditLimit);
    }

    public CreditAccount(Customer customer) {
        super(customer);
        this.creditLimit = new BigDecimal(20000);
        this.interestRate = new BigDecimal("0.02");
    }

    public BigDecimal applyInterest() {
        checkAccountNotClosed();
        BigDecimal interests = this.creditLimit.subtract(this.getBalance()).multiply(this.interestRate).divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
        this.setBalance(getBalance().subtract(interests));
        Bank.getInstance().collectInterest(interests);
        return this.getBalance();
    }

    @Override
    public void applyPeriod() {
        applyInterest();
    }
}
