import model.Bank;
import model.BusinessAccount;
import model.Customer;
import model.exceptions.AccountStatusException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.AccountFactory;

import java.lang.reflect.Field;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BusinessAccountTest {

    private Bank bank;
    private BusinessAccount businessAccount;

    @BeforeEach
    void setUp() throws Exception {
        Field field = Bank.class.getDeclaredField("instance");
        field.setAccessible(true);
        field.set(null, null);
        bank = Bank.getInstance();

        businessAccount = AccountFactory.createBusinessAccount(new Customer("John", "Businessman", "businessman@gmail.com", "businessman", "test1234"), new BigDecimal("500"), new BigDecimal("500"), new BigDecimal("300"), new BigDecimal("5"));
    }

    @Test
    void applyMonthlyFeeHappyPath() {
        businessAccount.deposit(new BigDecimal("100"));
        BigDecimal businessBalance = businessAccount.applyMonthlyFee();
        assertEquals(0, businessBalance.compareTo(new BigDecimal("95")));
        assertEquals(0, businessAccount.getBalance().compareTo(new BigDecimal("95")));
        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("5")));
    }


    @Test
    void applyMonthlyFeeClosedAccountThrowsException() {
        businessAccount.deposit(new BigDecimal("100"));
        businessAccount.closeAccount();
        assertThrows(AccountStatusException.class, () -> businessAccount.applyMonthlyFee());
        assertEquals(0, businessAccount.getBalance().compareTo(new BigDecimal("100")));
        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("0")));
    }

    @Test
    void applyMonthlyFeeFrozenAccountStillAppliesFee() {
        businessAccount.deposit(new BigDecimal("100"));
        businessAccount.freezeAccount();
        businessAccount.applyMonthlyFee();
        assertEquals(0, businessAccount.getBalance().compareTo(new BigDecimal("95")));
        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("5")));
    }

    @Test
    void applyPeriodHappyPath(){
        businessAccount.deposit(new BigDecimal("100"));
        businessAccount.applyPeriod();
        assertEquals(0, businessAccount.getBalance().compareTo(new BigDecimal("95")));
        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("5")));
    }
}
