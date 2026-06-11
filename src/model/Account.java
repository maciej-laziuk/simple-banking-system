package model;

import java.math.BigDecimal;

public abstract class Account {
    private String iban;
    private BigDecimal balance;


    public void createAccount() {

    }

    public BigDecimal withdraw(BigDecimal amount) {
        if (amount.compareTo(this.balance) > 0) {
            throw new InsufficientFundsException("Błąd: wypłata nie może być większa niż stan konta");
        }
        this.balance = this.balance.subtract(amount);
        return this.balance;
    }

    public double deposit() {
        return 0;
    }

    public double transfer() {
        return 0;
    }
}
