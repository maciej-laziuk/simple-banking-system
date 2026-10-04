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
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TimeSimulatorTest {
    private Bank bank;
    private CreditAccount creditAccount;
    private Account checkingAccount;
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

        timeSimulator.advanceByMonths(accounts, 0);
        assertEquals(0, creditAccount.getBalance().compareTo(expectedBalance));
        assertEquals(0, bank.getBankBalance().compareTo(expectedInterests));
    }

    @Test
    public void advanceByOneMonthSkipsNonInterestBearingAccount() {
        BigDecimal creditAccountExpectedInterests = new BigDecimal("20.83");
        BigDecimal creditAccountExpectedBalance = creditAccount.getBalance().subtract(creditAccountExpectedInterests);
        BigDecimal checkingAccountBeforeBalance = checkingAccount.getBalance();

        timeSimulator.advanceByMonths(accounts, 1);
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

        timeSimulator.advanceByMonths(accounts, 4);
        assertEquals(0, creditAccount.getBalance().compareTo(expectedBalance));
        assertEquals(0, bank.getBankBalance().compareTo(expectedTotalInterest));
    }
}
