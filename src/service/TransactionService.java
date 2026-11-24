package service;

import model.Account;
import model.Bank;
import model.Currency;
import model.ExchangeRates;
import model.exceptions.InsufficientFundsException;
import model.exceptions.InvalidAmountException;
import model.exceptions.SameAccountTransferException;
import model.exceptions.TransferLimitException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class TransactionService {

    private BigDecimal bankFee = new BigDecimal("2.5");

    public void transfer(Account source, Account target, BigDecimal amount) {
        validateTransfer(source, target, amount);
        boolean sameCustomer = accountsBelongToSameCustomer(source, target);
        BigDecimal convertedAmount = convertAmount(amount, source.getCurrency(), target.getCurrency());
        target.validateDeposit(convertedAmount);

        if (source.getTransferLimit().compareTo(amount) < 0) {
            throw new TransferLimitException("Error: transfer limit is lower than the transfer amount");
        }
        if (sameCustomer) {
            source.validateWithdraw(amount);
            source.withdraw(amount);
            target.deposit(convertedAmount);
        } else {
            BigDecimal convertedBankFee = convertAmount(bankFee, Currency.PLN, source.getCurrency());
            try {
                source.validateWithdraw(amount.add(convertedBankFee));
            } catch (InsufficientFundsException e) {
                throw new InsufficientFundsException("Error: there are not enough funds in the account to cover the transfer and the fee of " + convertedBankFee + " " + source.getCurrency() + ".");
            }
            source.withdraw(amount);
            source.withdraw(convertedBankFee);
            Bank.getInstance().collectTransferFee(bankFee);
            target.deposit(convertedAmount);
        }
    }

    public BigDecimal calculateTransferFee(Account source, Account target) {
        if (accountsBelongToSameCustomer(source, target)) {
            return BigDecimal.ZERO;
        } else {
            return convertAmount(bankFee, Currency.PLN, source.getCurrency());
        }
    }

    private boolean accountsBelongToSameCustomer(Account source, Account target) {
        return source.getCustomer().equals(target.getCustomer());
    }

    private BigDecimal convertAmountPlnToForeign(BigDecimal amount, Currency to) {
        BigDecimal convertedAmount = null;
        convertedAmount = amount.divide(ExchangeRates.getSellRate(to), 2, RoundingMode.HALF_UP);
        return convertedAmount;
    }

    private BigDecimal convertAmountForeignToPln(BigDecimal amount, Currency from) {
        BigDecimal convertedAmount = null;
        convertedAmount = amount.multiply(ExchangeRates.getBuyRate(from)).setScale(2, RoundingMode.HALF_UP);
        return convertedAmount;
    }

    public BigDecimal convertAmount(BigDecimal amount, Currency from, Currency to) {
        BigDecimal convertedAmount = null;

        if (amount == null || from == null || to == null) {
            throw new IllegalArgumentException("Error: Parameters cannot be null");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Error: Amount must be higher than 0;");
        }
        if (from == to) {
            convertedAmount = amount;
        } else if (from != Currency.PLN && to != Currency.PLN) {
            convertedAmount = convertAmountForeignToPln(amount, from);
            convertedAmount = convertAmountPlnToForeign(convertedAmount, to);
        }
        if (from == Currency.PLN && to != Currency.PLN) {
            convertedAmount = convertAmountPlnToForeign(amount, to);
        }
        if (from != Currency.PLN && to == Currency.PLN) {
            convertedAmount = convertAmountForeignToPln(amount, from);
        }
        return convertedAmount;
    }

    private void validateTransfer(Account source, Account target, BigDecimal amount) {
        if (source == null || target == null || amount == null) {
            throw new IllegalArgumentException("Error: source/target/transfer amount cannot be null");
        }
        if (source.getIban().equals(target.getIban())) {
            throw new SameAccountTransferException("Error: the source and target accounts are the same");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Error: transfer amount must be higher than 0;");
        }
    }
}