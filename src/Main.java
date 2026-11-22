import model.Account;
import model.Currency;
import model.Customer;
import service.AccountFactory;
import service.AuthService;
import service.CustomerRepository;
import service.TransactionService;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        System.out.println("Hello world!");

        TransactionService transactionService = new TransactionService();
        CustomerRepository customerRepository = new CustomerRepository();

        Customer customerMaciej = new Customer("Maciej", "Kowalski", "test@buziaczek.pl", "user89", "test");
        Account businessAccMaciej = AccountFactory.createBusinessAccount(customerMaciej, new BigDecimal("500"), new BigDecimal("500"), new BigDecimal("500"), new BigDecimal("10"));
        Account checkingAccMaciej = AccountFactory.createCheckingAccount(customerMaciej, new BigDecimal("2500"));
        Account foreignAccMaciej = AccountFactory.createForeignAccount(customerMaciej, Currency.USD);
        customerRepository.addCustomer(customerMaciej);

        Customer customerJanusz = new Customer("Janusz", "Kowalski", "test@testmail.pl", "januszKowalski", "testPassword");
        Account checkingJanusz = AccountFactory.createCheckingAccount(customerJanusz, new BigDecimal("2500"));
        customerRepository.addCustomer(customerJanusz);
        System.out.println("Printing checkingJanusz iban number for the testing purposes " + checkingJanusz.getIban());

        foreignAccMaciej.deposit(new BigDecimal("500"));
        businessAccMaciej.deposit(new BigDecimal("200"));
        checkingAccMaciej.deposit(new BigDecimal("200"));
        businessAccMaciej.deposit(new BigDecimal("300"));

        checkingJanusz.deposit(new BigDecimal("100"));
        checkingJanusz.withdraw(new BigDecimal("200"));
        System.out.println(checkingJanusz.getBalance());
        System.out.println();

        AuthService authService = new AuthService(customerRepository);

        ConsoleApp consoleApp = new ConsoleApp(authService, transactionService, customerRepository);
        consoleApp.run();
    }
}