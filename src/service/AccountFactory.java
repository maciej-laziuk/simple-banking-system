package service;

import model.*;

import java.math.BigDecimal;

public class AccountFactory {
    public static Account createBusinessAccount(Customer customer) {
        return new BusinessAccount(customer);
    }

    public static Account createCheckingAccount(Customer customer, BigDecimal overdraftLimit) {
        return new CheckingAccount(customer, overdraftLimit);
    }

    public static Account createCreditAccount(Customer customer) {
        return new CreditAccount(customer);
    }

    public static Account createCreditAccount(Customer customer, BigDecimal depositLimit, BigDecimal withdrawLimit, BigDecimal transferLimit, BigDecimal creditLimit, BigDecimal interestRate) {
        return new CreditAccount(customer, depositLimit, withdrawLimit, transferLimit, creditLimit, interestRate);
    }

    public static Account createForeignAccount(Customer customer, Currency currency) {
        return new ForeignCurrencyAccount(customer, currency);
    }

    public static Account createSavingsAccount(Customer customer, BigDecimal interestRate) {
        return new SavingsAccount(customer, interestRate);
    }
}
