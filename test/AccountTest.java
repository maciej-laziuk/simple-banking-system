import model.Account;
import model.Customer;
import model.exceptions.InvalidAmountException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.AccountFactory;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class AccountTest {

    private Account account;

    @BeforeEach
    void setUp() throws Exception {
        account = AccountFactory.createCheckingAccount(new Customer("Janusz", "Nowak", "janusz.nowak.test@gmail.com", "januszNowak", "Test1234!"), new BigDecimal("400"));
    }

    @Test
    public void settingMinusValueAsTransferLimit() {
        assertThrows(InvalidAmountException.class, () -> account.setTransferLimit(new BigDecimal("-1")));
    }

    @Test
    public void settingZeroAsTransferLimit() {
        assertThrows(InvalidAmountException.class, () -> account.setTransferLimit(BigDecimal.ZERO));
    }

    @Test
    public void parsingNullAsTransferLimit(){
        assertThrows(InvalidAmountException.class, () -> account.setTransferLimit(null));
    }
}
