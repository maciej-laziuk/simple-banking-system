package service;

import model.Account;
import model.Bank;
import model.Currency;
import model.ExchangeRates;
import model.exceptions.InvalidAmountException;
import model.exceptions.TransferLimitException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class TransactionService {

    public void transfer(Account source, Account target, BigDecimal amount) {
        if (source == null || target == null || amount == null) {
            throw new IllegalArgumentException("Error: source/target/transfer amount cannot be null");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Error: transfer amount must be higher than 0;");
        }
        if (source.getTransferlimit().compareTo(amount) < 0){
            throw new TransferLimitException("Error: transfer limit is lower than the transfer amount");
        }

        BigDecimal convertedAmount = convertAmount(amount, source.getCurrency(), target.getCurrency());
        target.validateDeposit(convertedAmount);
        source.withdraw(amount);
        target.deposit(convertedAmount);
        if (!source.getCustomer().equals(target.getCustomer())) {
            Bank.getInstance().collectTransferFee(new BigDecimal("2.50"));
        }
    }

    public BigDecimal convertAmount(BigDecimal amount, Currency from, Currency to) {
        BigDecimal convertedAmount = null;

        if (amount == null || from == null || to == null) {
            throw new IllegalArgumentException("Error: Parameters cannot be null");
        }
        if (from != Currency.PLN && to != Currency.PLN) {
            throw new IllegalArgumentException("Error: At least one of the currencies must be PLN");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Error: amount must be higher than 0;");
        }
        if (from == Currency.PLN && to == Currency.PLN) {
            convertedAmount = amount;
        }
        if (from == Currency.PLN && to != Currency.PLN) {
            convertedAmount = amount.divide(ExchangeRates.getSellRate(to), 2, RoundingMode.HALF_UP);
        }
        if (from != Currency.PLN && to == Currency.PLN) {
            convertedAmount = amount.multiply(ExchangeRates.getBuyRate(from)).setScale(2, RoundingMode.HALF_UP);
        }
        return convertedAmount;
    }
}