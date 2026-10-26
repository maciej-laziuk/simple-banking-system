package model;

import model.exceptions.*;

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
    private BigDecimal withdrawLimit;
    private BigDecimal transferLimit;
    private List<Transaction> transactionHistory;
    private LocalDateTime createdAt;
    private Currency currency;

    public Account(Customer customer, BigDecimal depositLimit, BigDecimal withdrawLimit, BigDecimal transferLimit) {
        if (customer == null) {
            throw new IllegalArgumentException("The customer object is null");
        }
        if (depositLimit == null || withdrawLimit == null || transferLimit == null) {
            throw new IllegalArgumentException("Błąd: Limit nie mogą byc nullem.");
        }
        this.uuid = UUID.randomUUID();
        Random random = new Random();
        StringBuilder number = new StringBuilder();
        number.append("PL");
        for (int i = 0; i < 26; i++) {
            number.append(random.nextInt(10));
        }
        this.iban = number.toString();
        this.balance = new BigDecimal(0);
        this.customer = customer;
        this.status = Status.ACTIVE;
        this.depositLimit = depositLimit;
        this.withdrawLimit = withdrawLimit;
        this.transferLimit = transferLimit;
        this.transactionHistory = new ArrayList<Transaction>();
        this.createdAt = LocalDateTime.now();
        this.currency = Currency.PLN;
        this.customer.addAccount(this);
    }

    public Account(Customer customer) {
        this(customer, new BigDecimal(1000), new BigDecimal(1000), new BigDecimal(1000));
    }

    protected Account(Customer customer, BigDecimal depositLimit, BigDecimal withdrawLimit, BigDecimal transferLimit, Currency currency) {
        this(customer, depositLimit, withdrawLimit, transferLimit);  // cała inicjalizacja + ustawia PLN
        this.currency = currency;                      // nadpisuje na właściwą walutę
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getIban() {
        return iban;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Status getStatus() {
        return status;
    }

    public BigDecimal getDepositLimit() {
        return depositLimit;
    }

    public BigDecimal getWithdrawLimit() {
        return this.withdrawLimit;
    }

    public BigDecimal getTransferLimit() {
        return this.transferLimit;
    }

    public List<Transaction> getTransactionHistory() {
        return transactionHistory;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Currency getCurrency() {
        return this.currency;
    }

    public void setDepositLimit(BigDecimal depositLimit) {
        if (depositLimit == null) {
            throw new IllegalArgumentException("Error: Deposit limit cannot be null");
        }
        if (depositLimit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Error: Deposit limit must be higher than 0");
        }
        this.depositLimit = depositLimit;
    }

    /// TODO zastanawoci sie czy potrzebujemy metody publicznej setDepositLimit() i setWithdrawLimit() i setTransferlimit()
    public void setWithdrawLimit(BigDecimal withdrawLimit) {
        if (withdrawLimit == null) {
            throw new InvalidAmountException("Error: Withdraw limit cannot be null");
        }
        if (withdrawLimit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Error: Withdaw limit must be higher than 0");
        }
        this.withdrawLimit = withdrawLimit;
    }

    public void setTransferLimit(BigDecimal transferlimit) {
        if (transferlimit == null) {
            throw new InvalidAmountException("Error: transfer limit cannot be null");
        }
        if (transferlimit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Error: transfer limit must be higher than 0");
        }
        this.transferLimit = transferlimit;
    }

    protected void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    /// TODO: porównać kolejnosc ifów - bedzie to mozna zrobic dopiero gdy bedzie gotowy checkingAccount
    public BigDecimal withdraw(BigDecimal amount) {
        validateWithdraw(amount);
        this.balance = this.balance.subtract(amount);
        transactionHistory.add(new Transaction(TransactionType.WITHDRAWAL, amount, this.uuid, null, this.balance));

        return this.balance;
    }

    public void validateWithdraw(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Error: the amount cannot be equal to null.");
        }
        if (this.status != Status.ACTIVE) {
            throw new AccountStatusException("Błąd: konto nie jest aktywne.");
        }
        if (amount.compareTo(this.balance) > 0) {
            throw new InsufficientFundsException("Błąd: wypłata nie może być większa niż stan konta.");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Błąd: kwota musi być większa niż 0.");
        }
        if (amount.compareTo(withdrawLimit) > 0) {
            throw new WithdrawLimitException("Błąd: Limit przekroczony.");
        }
    }

    public BigDecimal deposit(BigDecimal amount) {
        validateDeposit(amount);
        this.balance = this.balance.add(amount);
        transactionHistory.add(new Transaction(TransactionType.DEPOSIT, amount, this.uuid, null, this.balance));
        return this.balance;
    }

    public void validateDeposit(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Error: the amount cannot be equal to null.");
        }
        if (this.status != Status.ACTIVE) {
            throw new AccountStatusException("Błąd: konto nie jest aktywne.");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Błąd: kwota musi być większa niż 0.");
        }
        if (amount.compareTo(depositLimit) > 0) {
            throw new DepositLimitException("Błąd: Limit przekroczony.");
        }
    }

    public void freezeAccount() {
        if (this.status == Status.CLOSED) {
            throw new AccountStatusException("Error: this account is closed - it can't be frozen");
        }
        this.status = Status.FROZEN;
    }

    public void activateAccount() {
        switch (status) {
            case CLOSED:
                throw new AccountStatusException("Error: this account is closed - it can't be activated");
            case ACTIVE:
                throw new AccountStatusException("Error: this account is already active - it can't be activated again");
            case FROZEN:
                this.status = Status.ACTIVE;
                break;
            default:
                throw new AccountStatusException("Error: this account has an unknown status");
        }
    }

    public void closeAccount() {
        this.status = Status.CLOSED;
    }

    public void checkAccountNotClosed() {
        if (this.getStatus() == Status.CLOSED) {
            throw new AccountStatusException("Error: this account is closed.");
        }
    }

    @Override
    public String toString() {
        return "Account:" +
                "iban='" + iban + '\'' +
                ", balance=" + balance +
                ", account type=" + this.getClass().getSimpleName() +
                ", currency=" + currency;
    }
}
