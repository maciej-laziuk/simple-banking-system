import model.Bank;
import model.Customer;
import model.SavingsAccount;
import model.exceptions.AccountStatusException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.AccountFactory;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SavingsAccountTest {

    private Bank bank;
    private SavingsAccount savingsAccount;

    @BeforeEach
    void setUp() throws Exception {
        Field field = Bank.class.getDeclaredField("instance");
        field.setAccessible(true);
        field.set(null, null);
        bank = Bank.getInstance();

        savingsAccount = AccountFactory.createSavingsAccount(new Customer("John", "Savingsman", "savingsman@gmail.com", "savingsman", "test1234"), new BigDecimal("0.05"));
    }

    @Test
    void applyInterestHappyPath() {
        //interests = 0.05*500/12 = 2.08333333333 ~=2.08
        savingsAccount.deposit(new BigDecimal("500"));
        BigDecimal interests = new BigDecimal("2.08");
        savingsAccount.applyInterest();
        assertEquals(0, savingsAccount.getBalance().compareTo(new BigDecimal("500").add(interests)));
        assertEquals(0, bank.getBankBalance().compareTo(BigDecimal.ZERO.subtract(interests)));
    }

    @Test
    void applyInterestClosedAccountThrowsException() {
        savingsAccount.deposit(new BigDecimal("500"));
        savingsAccount.closeAccount();
        assertThrows(AccountStatusException.class, () -> savingsAccount.applyInterest());
        assertEquals(0, savingsAccount.getBalance().compareTo(new BigDecimal("500")));
        assertEquals(0, bank.getBankBalance().compareTo(BigDecimal.ZERO));
    }

    @Test
    void applyInterestFrozenAccountStillAppliesInterests() {
        //interests = 0.05*500/12 = 2.08333333333 ~=2.08
        savingsAccount.deposit(new BigDecimal("500"));
        BigDecimal interests = new BigDecimal("2.08");
        savingsAccount.freezeAccount();
        savingsAccount.applyInterest();
        assertEquals(0, savingsAccount.getBalance().compareTo(new BigDecimal("500").add(interests)));
        assertEquals(0, bank.getBankBalance().compareTo(BigDecimal.ZERO.subtract(interests)));
    }

    @Test
    void applyInterestHappyPathZeroBalance(){
        savingsAccount.applyInterest();
        assertEquals(0, savingsAccount.getBalance().compareTo(BigDecimal.ZERO));
        assertEquals(0, bank.getBankBalance().compareTo(BigDecimal.ZERO));
    }

    @Test
    void applyPeriodHappyPath() {
        //interests = 0.05*500/12 = 2.08333333333 ~=2.08
        savingsAccount.deposit(new BigDecimal("500"));
        BigDecimal interests = new BigDecimal("2.08");
        savingsAccount.applyPeriod();
        assertEquals(0, savingsAccount.getBalance().compareTo(new BigDecimal("500").add(interests)));
        assertEquals(0, bank.getBankBalance().compareTo(BigDecimal.ZERO.subtract(interests)));
    }
}
