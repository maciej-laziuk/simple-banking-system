package model;

import java.math.BigDecimal;

public class SavingsAccount extends Account {
    private BigDecimal interestRate;

    public SavingsAccount(Customer customer, BigDecimal depositLimit, BigDecimal withdrawLimit, BigDecimal transferLimit, BigDecimal interestRate) {
         super(customer, depositLimit, withdrawLimit, transferLimit);
        this.interestRate = interestRate;
    }

    public SavingsAccount(Customer customer, BigDecimal interestRate) {
        super(customer);
        this.interestRate = interestRate;
    }

    public BigDecimal applyInterest() {
        checkAccountNotClosed();
        this.setBalance(this.getBalance().add(this.interestRate.multiply(this.getBalance()).divide(BigDecimal.valueOf(12))));
        return this.getBalance();
    }
}
