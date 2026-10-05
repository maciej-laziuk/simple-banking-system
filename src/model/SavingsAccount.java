package model;

import service.InterestBearing;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class SavingsAccount extends Account implements InterestBearing {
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
        BigDecimal interests = this.interestRate.multiply(this.getBalance()).divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
        this.setBalance(this.getBalance().add(interests));
        Bank.getInstance().deductInterest(interests);
        return this.getBalance();
    }

    @Override
    public void applyPeriod() {
        applyInterest();
    }
}
