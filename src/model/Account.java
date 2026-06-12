package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public abstract class Account {
    private UUID id;
    private String iban;
    private BigDecimal balance;
    private Customer customer;
    private Status statusl;
    private BigDecimal depositLimit;
    private List<Transaction> transactionHistory;
    private LocalDateTime createdAt;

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
