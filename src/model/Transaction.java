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
    private UUID transcactionUuid;
    private Long id;
    private BigDecimal balanceAfterTransaction;
    private static Long number = 0L;


    public Transaction(LocalDateTime transactionTime, TransactionType transactionType, BigDecimal sum, UUID sourceAccountId, UUID targetAccountId, UUID transcactionUuid, BigDecimal balanceAfterTransaction) {
        this.transactionTime = transactionTime;
        this.transactionType = transactionType;
        this.sum = sum;
        this.sourceAccountId = sourceAccountId;
        this.targetAccountId = targetAccountId;
        this.transcactionUuid = transcactionUuid;
        this.balanceAfterTransaction = balanceAfterTransaction;
        this.id = ++number;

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

    public UUID getTranscactionUuid() {
        return this.transcactionUuid;
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getBalanceAfterTransaction() {
        return balanceAfterTransaction;
    }
}