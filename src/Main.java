import model.Account;
import model.Customer;
import service.AccountFactory;
import service.TransactionService;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        System.out.println("Hello world!");

        TransactionService transactionService = new TransactionService();

        Account businessAcc = AccountFactory.createBusinessAccount(new Customer("Maciej", "Kowalski", "test@buziaczek.pl", "user89", "TestPassword"), new BigDecimal("500"), new BigDecimal("500"), new BigDecimal("500"), new BigDecimal("10"));
        Account janAccountChecking = AccountFactory.createCheckingAccount(new Customer("Janusz", "Kowalski", "test@testmail.pl", "januszKowalski", "testPassword"), new BigDecimal("2500"));
        janAccountChecking.deposit(new BigDecimal("100"));
        janAccountChecking.withdraw(new BigDecimal("200"));
//        transactionService.transfer(janAccountChecking, businessAcc, new BigDecimal("100"));
        System.out.println(janAccountChecking.getBalance());

        ConsoleApp consoleApp = new ConsoleApp();
        consoleApp.run();
    }
}