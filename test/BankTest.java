import model.Bank;
import model.exceptions.InvalidAmountException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BankTest {
    private Bank bank;

    @BeforeEach
    void setUp() throws Exception {
        Field field = Bank.class.getDeclaredField("instance");
        field.setAccessible(true);
        field.set(null, null);
        bank = Bank.getInstance();
    }

    @Test
    void collectTransferFeeHappyPath() {
        BigDecimal result = bank.collectTransferFee(new BigDecimal("2.50"));
        assertEquals(0, result.compareTo(new BigDecimal("2.50")));
    }

    @Test
    void collectTransferFeeNullThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> bank.collectTransferFee(null));

//  ---------------The lambda above is equivalent to the code below:
//        assertThrows(IllegalArgumentException.class, new Executable() {
//            @Override
//            public void execute() throws Throwable {
//                bank.collectTransferFee(null);
//            }
//        });

    }

    @Test
    void collectTransferFreeMinusValue() {
        assertThrows(InvalidAmountException.class, () -> bank.collectTransferFee(new BigDecimal("-1")));
    }

    @Test
    void collectTransferFreeZero() {
        assertThrows(InvalidAmountException.class, () -> bank.collectTransferFee(new BigDecimal("0")));
    }


    @Test
    void collectInterestNull() {
        assertThrows(IllegalArgumentException.class, () -> bank.collectInterest(null));
    }

    @Test
    void collectInterestMinusAmount() {
        assertThrows(InvalidAmountException.class, () -> bank.collectInterest(new BigDecimal("-1")));
    }

    @Test
    void collectInterestZero() {
        bank.collectInterest(BigDecimal.ZERO);
        assertEquals(0, bank.getBankBalance().compareTo(BigDecimal.ZERO));
    }

    @Test
    void collectInterestHappyPath() {

        BigDecimal interests = bank.collectInterest(new BigDecimal("50"));
        assertEquals(0, bank.getBankBalance().compareTo(interests));
    }

}
