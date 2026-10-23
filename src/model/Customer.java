package model;

import model.exceptions.BankingException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class Customer extends Person {

    private List<Account> accounts;

    public Customer(String firstName, String lastName, String email, String login, String passwordHash) {
        super(firstName, lastName, email, login, passwordHash);

        this.accounts = new ArrayList<Account>();
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    void addAccount(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("The account object is null");
        }
        accounts.add(account);
    }

    public Map<Currency, BigDecimal> getBalances() {
        EnumMap<Currency, BigDecimal> balances = new EnumMap<>(Currency.class);
        for (Account account : accounts) {
            if (account.getBalance() != null) {
                balances.merge(account.getCurrency(), account.getBalance(), BigDecimal::add);
            }
        }
        return balances;
    }
}
