package service;

import model.*;

import java.math.BigDecimal;

public class  AccountFactory {
    public static BusinessAccount createBusinessAccount(Customer customer, BigDecimal depositLimit, BigDecimal withdrawLimit, BigDecimal transferLimit, BigDecimal monthlyFee) {
        return new BusinessAccount(customer, depositLimit, withdrawLimit, transferLimit, monthlyFee);
    }

    public static CheckingAccount createCheckingAccount(Customer customer, BigDecimal overdraftLimit) {
        return new CheckingAccount(customer, overdraftLimit);
    }

    public static CreditAccount createCreditAccount(Customer customer) {
        return new CreditAccount(customer);
    }

    public static CreditAccount createCreditAccount(Customer customer, BigDecimal depositLimit, BigDecimal withdrawLimit, BigDecimal transferLimit, BigDecimal creditLimit, BigDecimal interestRate) {
        return new CreditAccount(customer, depositLimit, withdrawLimit, transferLimit, creditLimit, interestRate);
    }

    public static ForeignCurrencyAccount createForeignAccount(Customer customer, Currency currency) {
        return new ForeignCurrencyAccount(customer, currency);
    }

    public static SavingsAccount createSavingsAccount(Customer customer, BigDecimal interestRate) {
        return new SavingsAccount(customer, interestRate);
    }
}
