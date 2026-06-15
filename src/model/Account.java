package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public abstract class Account {
    private UUID uuid;
    private String iban;
    private BigDecimal balance;
    private Customer customer;
    private Status status;
    private BigDecimal depositLimit;
    private List<Transaction> transactionHistory;
    private LocalDateTime createdAt;


    public Account(Customer customer, BigDecimal depositLimit) {
        this.uuid = UUID.randomUUID();
        Random random = new Random();
        StringBuilder number = new StringBuilder();
        number.append("PL");
        for (int i = 0; i <26; i++){
            number.append(random.nextInt(10));
        }
        this.iban = number.toString();
                // this.iban nie wiem do konca jka to zrobic
        this.balance = new BigDecimal(0);
        this.customer = customer;
        this.status = Status.ACTIVE;
        this.depositLimit = depositLimit;
        this.transactionHistory = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
    }

    public Account(Customer customer) {
        this(customer, new BigDecimal(1000));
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
