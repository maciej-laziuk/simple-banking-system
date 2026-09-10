package model;

import model.exceptions.AccountStatusException;
import model.exceptions.InsufficientFundsException;
import model.exceptions.InvalidAmountException;
import model.exceptions.WithdrawLimitException;

import java.math.BigDecimal;

public class CheckingAccount extends Account {
    private BigDecimal overdraftLimit;

    public CheckingAccount(Customer customer, BigDecimal depositLimit, BigDecimal withdrawLimit, BigDecimal transferlimit, BigDecimal overdraftLimit) {
        super(customer, depositLimit, withdrawLimit, transferlimit);
        this.overdraftLimit = overdraftLimit;
    }

    public CheckingAccount(Customer customer, BigDecimal overdraftLimit) {
        super(customer);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public BigDecimal withdraw(BigDecimal amount) {
        if (this.getStatus() != Status.ACTIVE) {
            throw new AccountStatusException("Błąd: konto nie jest aktywne.");
        }
        if (amount == null) {
            throw new IllegalArgumentException("Error: Withdraw cannot be null");
        }
        if (this.getBalance().subtract(amount).compareTo(this.overdraftLimit.negate()) < 0) {
            throw new InsufficientFundsException("Błąd: wypłata nie może być większa niż stan konta.");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Błąd: kwota musi być większa niż 0.");
        }
        if (amount.compareTo(this.getWithdrawLimit()) > 0) {
            throw new WithdrawLimitException("Błąd: Limit przekroczony.");
        }
        this.setBalance(this.getBalance().subtract(amount));
        this.getTransactionHistory().add(new Transaction(TransactionType.WITHDRAWAL, amount, this.getUuid(), null, this.getBalance()));

        return this.getBalance();
    }
}
