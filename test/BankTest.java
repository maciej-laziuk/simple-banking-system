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
    void collectTransferFeeHappyPathInitialBankBalanceZero() {
        bank.collectTransferFee(new BigDecimal("2.50"));
        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("2.50")));
    }

    @Test
    void collectTransferFeeHappyPathInitialBankBalanceNotZero() {
        bank.collectTransferFee(new BigDecimal("5"));
        BigDecimal collectedFee = bank.collectTransferFee(new BigDecimal("2.50"));
        assertEquals(0, collectedFee.compareTo(new BigDecimal("7.50")));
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
    void collectTransferFeeMinusValueThrowsException() {
        assertThrows(InvalidAmountException.class, () -> bank.collectTransferFee(new BigDecimal("-1")));
    }

    @Test
    void collectTransferFeeZeroThrowsException() {
        assertThrows(InvalidAmountException.class, () -> bank.collectTransferFee(new BigDecimal("0")));
    }


    @Test
    void collectInterestNullThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> bank.collectInterest(null));
    }

    @Test
    void collectInterestMinusAmountThrowsException() {
        assertThrows(InvalidAmountException.class, () -> bank.collectInterest(new BigDecimal("-1")));
    }

    @Test
    void collectInterestZero() {
        bank.collectInterest(BigDecimal.ZERO);
        assertEquals(0, bank.getBankBalance().compareTo(BigDecimal.ZERO));
    }

    @Test
    void collectInterestHappyPath() {

        bank.collectInterest(new BigDecimal("50"));
        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("50")));
    }

    @Test
    void collectInterestHappyPathBankBalanceNotZero() {
        bank.collectFee(new BigDecimal("50"));
        bank.collectInterest(new BigDecimal("50"));
        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("100")));
    }

    @Test
    void collectFeeNullThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> bank.collectFee(null));
    }

    @Test
    void collectFeeZeroValueThrowsException() {
        assertThrows(InvalidAmountException.class, () -> bank.collectFee(BigDecimal.ZERO));
    }

    @Test
    void collectFeeMinusValueThrowsException() {
        assertThrows(InvalidAmountException.class, () -> bank.collectFee(new BigDecimal("-1")));
    }

    @Test
    void collectFeeHappyPathInitialBankBalanceZero() {
        bank.collectFee(new BigDecimal("20"));
        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("20")));
    }

    @Test
    void collectFeeHappyPathInitialBankBalanceNotZero() {
        bank.collectFee(new BigDecimal("20"));
        BigDecimal fee = bank.collectFee(new BigDecimal("20.5"));
        assertEquals(0, fee.compareTo(new BigDecimal("40.5")));
    }

    @Test
    void deductInterestNullThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> bank.deductInterest(null));
    }

    @Test
    void deductInterestMinusThrowsException() {
        assertThrows(InvalidAmountException.class, () -> bank.deductInterest(new BigDecimal("-0.1")));
    }

    @Test
    void deductInterestHappyPath() {
        bank.collectTransferFee(new BigDecimal("10"));
        bank.deductInterest(new BigDecimal("5.5"));

        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("4.5")));
    }

    @Test
    void deductInterestHappyPathZero() {
        bank.collectTransferFee(new BigDecimal("10"));
        bank.deductInterest(BigDecimal.ZERO);

        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("10")));
    }

    @Test
    void deductInterestResultingInNegativeBalance() {
        bank.deductInterest(new BigDecimal("0.1"));

        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("-0.1")));
    }
}
