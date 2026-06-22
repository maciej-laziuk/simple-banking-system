package service;

import model.Account;
import model.Bank;
import model.exceptions.InvalidAmountException;

import java.math.BigDecimal;

public class TransactionService {

    /// TODO: Finish the method
    public void transfer(Account source, Account target, BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Error: amount cannot be null");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Error: amount must be higher than 0;");
        }
        if (source.getCustomer().equals(target.getCustomer())) {
            source.withdraw(amount);
            target.deposit(amount);
        } else{
            source.withdraw(amount);
            target.deposit(amount);
            Bank.getInstance().collectTransferFee(new BigDecimal("2.50"));

        }
    }
}
