package model;

import model.exceptions.InvalidAmountException;

import java.math.BigDecimal;

public class Bank {
    private static Bank instance;
    private BigDecimal bankBalance;

    private Bank() {
        this.bankBalance = BigDecimal.ZERO;
    }

    public static Bank getInstance() {
        if (instance == null) {
            instance = new Bank();
        }
        return instance;
    }

    public BigDecimal getBankBalance() {
        return this.bankBalance;
    }

    public BigDecimal collectTransferFee(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Error: the amount cannot be equal to null.");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Error: the amount must be higher than 0.");
        }
        return this.bankBalance = this.bankBalance.add(amount);
    }


    public BigDecimal collectInterest(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Error: the amount cannot be equal to null.");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidAmountException(("Error: the amount can't be lower than 0."));
        }
        return this.bankBalance = this.bankBalance.add(amount);
    }

    public BigDecimal collectFee(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Error: the amount cannot be equal to null.");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Error: the amount must be higher than 0.");
        }
        return this.bankBalance = this.bankBalance.add(amount);
    }

    public BigDecimal deductInterest(BigDecimal amount){
        if (amount == null) {
            throw new IllegalArgumentException("Error: the amount cannot be equal to null.");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0){
            throw new InvalidAmountException("Error: the amount can't be lower than 0.");
        }
        return this.bankBalance = this.bankBalance.subtract(amount);
    }
}
