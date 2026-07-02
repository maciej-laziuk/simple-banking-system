import model.Account;
import model.CheckingAccount;
import model.Customer;
import model.Role;
import model.exceptions.InsufficientFundsException;
import model.exceptions.InvalidAmountException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.AccountFactory;

import java.lang.reflect.Field;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ChecckingAccountTest {

    Account checkingAccount;

    @BeforeEach
    void setUp() throws Exception {
        checkingAccount = AccountFactory.createCheckingAccount((new Customer("Janusz", "Kowalski", "test@wp.pl", "testLogin", "testPassword", Role.CUSTOMER)), new BigDecimal("500"));
    }

    @Test
    void withdrawHappyPath() {
        checkingAccount.deposit(new BigDecimal(100));
        checkingAccount.withdraw(new BigDecimal(100));
        BigDecimal balance = checkingAccount.getBalance();
        assertEquals(0, balance.compareTo(BigDecimal.ZERO));
    }

    @Test
    void withdrawNullThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> checkingAccount.withdraw(null));
    }

    @Test
    void withdrawtMinusValue() {
        assertThrows(InvalidAmountException.class, () -> checkingAccount.withdraw(new BigDecimal("-1")));
    }

    @Test
    void withdrawZeroValue() {
        assertThrows(InvalidAmountException.class, () -> checkingAccount.withdraw(new BigDecimal("00")));
    }

    @Test
    void overdraftWhenResultIsMinus499ShouldBeAllowed(){
        checkingAccount.deposit(new BigDecimal(100));
        checkingAccount.withdraw(new BigDecimal(599));
        BigDecimal balance = checkingAccount.getBalance();
        assertEquals(0, balance.compareTo(new BigDecimal(499).negate()));
    }

    @Test
    void overdraftWhenResultIsMinus500ShouldBeAllowed(){
        checkingAccount.deposit(new BigDecimal(100));
        checkingAccount.withdraw(new BigDecimal(600));
        BigDecimal balance = checkingAccount.getBalance();
        assertEquals(0, balance.compareTo(new BigDecimal(500).negate()));
    }

    @Test
    void overdraftWhenResultIs501ShouldBeIllegal(){
        checkingAccount.deposit(new BigDecimal(100));
        assertThrows(InsufficientFundsException.class, () -> checkingAccount.withdraw(new BigDecimal(601)));
    }

}
