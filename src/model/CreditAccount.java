package model;

import java.math.BigDecimal;

public class CreditAccount extends Account {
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
        this.setBalance(getBalance().subtract(this.creditLimit.subtract(this.getBalance()).multiply(this.interestRate).divide(BigDecimal.valueOf(12))));
        return this.getBalance();
    }
}
