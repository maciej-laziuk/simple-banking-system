package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {

    private LocalDateTime transactionTime;
    private TransactionType transactionType;
    private BigDecimal sum;
    private UUID sourceAccountId;
    private UUID targetAccountId;
    private UUID transactionUuid;
    private BigDecimal balanceAfterTransaction;

    public Transaction(TransactionType transactionType, BigDecimal sum, UUID sourceAccountId, UUID targetAccountId, BigDecimal balanceAfterTransaction) {
        this.transactionTime = LocalDateTime.now();
        this.transactionType = transactionType;
        this.sum = sum;
        this.sourceAccountId = sourceAccountId;
        this.targetAccountId = targetAccountId;
        this.transactionUuid = UUID.randomUUID();
        this.balanceAfterTransaction = balanceAfterTransaction;
    }

    public LocalDateTime getTransactionTime() {
        return this.transactionTime;
    }

    public TransactionType getTransactionType() {
        return this.transactionType;
    }

    public BigDecimal getSum() {
        return this.sum;
    }

    public UUID getSourceAccountId() {
        return this.sourceAccountId;
    }

    public UUID getTargetAccountId() {
        return this.targetAccountId;
    }

    public UUID getTransactionUuid() {
        return this.transactionUuid;
    }

    public BigDecimal getBalanceAfterTransaction() {
        return balanceAfterTransaction;
    }
}