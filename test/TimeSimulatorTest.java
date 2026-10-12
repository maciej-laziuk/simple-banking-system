import model.Account;
import model.Bank;
import model.CreditAccount;
import model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.AccountFactory;
import service.TimeSimulator;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TimeSimulatorTest {
    private Bank bank;
    private CreditAccount creditAccount;
    private Account checkingAccount;
    private Account savingsAccount;
    private Account businessAccount;
    private TimeSimulator timeSimulator;
    private List<Account> accounts;

    @BeforeEach
    void setUp() throws Exception {
        Field field = Bank.class.getDeclaredField("instance");
        field.setAccessible(true);
        field.set(null, null);
        bank = Bank.getInstance();
        creditAccount = new CreditAccount((new Customer("Janusz", "Kowalski", "test@wp.pl", "testLogin", "testPassword")), new BigDecimal("500"), new BigDecimal("5000"), new BigDecimal("500"), new BigDecimal("20000"), new BigDecimal("0.05"));
        creditAccount.withdraw(new BigDecimal("5000"));
        checkingAccount = AccountFactory.createCheckingAccount((new Customer("Janusz", "Kowalski", "test@wp.pl", "testLogin", "testPassword")), new BigDecimal("5000"));
        savingsAccount = AccountFactory.createSavingsAccount(new Customer("John", "Savingsman", "savingsman@gmail.com", "savingsman", "test1234"), new BigDecimal("0.05"));
        businessAccount = AccountFactory.createBusinessAccount(new Customer("John", "Businessman", "businessman@gmail.com", "businessman", "test1234"), new BigDecimal("500"), new BigDecimal("500"), new BigDecimal("300"), new BigDecimal("5"));
        accounts = new ArrayList<>();
        accounts.add(creditAccount);
        accounts.add(checkingAccount);
        timeSimulator = new TimeSimulator();
    }

    @Test
    public void advanceByOneMonthAppliesInterest() {
        BigDecimal expectedInterests = new BigDecimal("20.83");
        BigDecimal expectedBalance = creditAccount.getBalance().subtract(expectedInterests);
        timeSimulator.advanceByMonths(accounts, 1);
        assertEquals(0, creditAccount.getBalance().compareTo(expectedBalance));
        assertEquals(0, bank.getBankBalance().compareTo(expectedInterests));
    }

    @Test
    public void advanceByZeroMonthsDoesNothing() {
        BigDecimal expectedInterests = BigDecimal.ZERO;
        BigDecimal expectedBalance = creditAccount.getBalance().subtract(expectedInterests);
        int numberOfMonths = 0;

        timeSimulator.advanceByMonths(accounts, numberOfMonths);
        assertEquals(0, creditAccount.getBalance().compareTo(expectedBalance));
        assertEquals(0, bank.getBankBalance().compareTo(expectedInterests));
    }

    @Test
    public void advanceByOneMonthSkipsNonInterestBearingAccount() {
        BigDecimal creditAccountExpectedInterests = new BigDecimal("20.83");
        BigDecimal creditAccountExpectedBalance = creditAccount.getBalance().subtract(creditAccountExpectedInterests);
        BigDecimal checkingAccountBeforeBalance = checkingAccount.getBalance();
        int numberOfMonths = 1;

        timeSimulator.advanceByMonths(accounts, numberOfMonths);
        BigDecimal checkingAccountAfterBalance = checkingAccount.getBalance();

        assertEquals(0, creditAccount.getBalance().compareTo(creditAccountExpectedBalance));
        assertEquals(0, bank.getBankBalance().compareTo(creditAccountExpectedInterests));
        assertEquals(0, checkingAccountBeforeBalance.compareTo(checkingAccountAfterBalance));
    }

    @Test
    public void advanceByFourMonthAppliesInterest() {
        // Miesiąc 1: wykorzystano 20000-15000=5000, odsetki = 5000×0.05÷12 ≈ 20.83, saldo: 15000-20.83=14979.17
        // Miesiąc 2: wykorzystano 20000-14979.17=5020.83, odsetki ≈ 20.92, saldo: 14979.17-20.92=14958.25
        // Miesiąc 3: wykorzystano 5041.75, odsetki ≈ 21.01, saldo: 14958.25-21.01=14937.24
        // Miesiąc 4: wykorzystano 5062.76, odsetki ≈ 21.09, saldo: 14937.24-21.09=14916.15
        BigDecimal expectedBalance = new BigDecimal("14916.15");
        BigDecimal expectedTotalInterest = new BigDecimal("83.85"); // 20.83+20.92+21.01+21.09
        int numberOfMonths = 4;

        timeSimulator.advanceByMonths(accounts, numberOfMonths);
        assertEquals(0, creditAccount.getBalance().compareTo(expectedBalance));
        assertEquals(0, bank.getBankBalance().compareTo(expectedTotalInterest));
    }

    @Test
    void advanceByOneMonthAppliesToAllThreeInterestBearingTypes() {
        int numberOfMonths = 1;

        //savingsAccount
        savingsAccount.deposit(new BigDecimal("200"));
        accounts.add(savingsAccount);
        accounts.add(businessAccount);
        //savingsAccountExpectedInterests = 0.05*200/12 = 0.83333333333 ~= 0.83
        BigDecimal savingsAccountExpectedInterests = new BigDecimal("0.83");
        BigDecimal savingsAccountExpectedBalance = savingsAccount.getBalance().add(savingsAccountExpectedInterests);

        //creditAccount
        BigDecimal creditAccountExpectedInterests = new BigDecimal("20.83");
        BigDecimal creditAccountExpectedBalance = creditAccount.getBalance().subtract(creditAccountExpectedInterests);

        //businessAccount
        businessAccount.deposit(new BigDecimal("200"));
        BigDecimal businessAccountExpectedMonthlyFee = new BigDecimal("5").multiply(BigDecimal.valueOf(numberOfMonths));
        BigDecimal businessAccountExpectedBalance = businessAccount.getBalance().subtract(businessAccountExpectedMonthlyFee);


        timeSimulator.advanceByMonths(accounts, numberOfMonths);

        assertEquals(0, savingsAccount.getBalance().compareTo(savingsAccountExpectedBalance));
        assertEquals(0, creditAccount.getBalance().compareTo(creditAccountExpectedBalance));
        assertEquals(0, businessAccount.getBalance().compareTo(businessAccountExpectedBalance));
        assertEquals(0, bank.getBankBalance().compareTo(businessAccountExpectedMonthlyFee.add(creditAccountExpectedInterests.subtract(savingsAccountExpectedInterests))));
    }
}
