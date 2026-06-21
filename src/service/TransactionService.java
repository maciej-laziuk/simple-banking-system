package service;

import model.Account;

import java.math.BigDecimal;

public class TransactionService {

    ///TODO: Finish the method
    public void transfer(Account source, Account target, BigDecimal amount) {
        source.withdraw(amount);
        target.deposit(amount);
    }
}
