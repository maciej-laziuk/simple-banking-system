import model.*;
import model.exceptions.AccountStatusException;
import model.exceptions.InsufficientFundsException;
import model.exceptions.InvalidAmountException;
import model.exceptions.TransferLimitException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import service.AccountFactory;
import service.TransactionService;


import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TransactionServiceTest {


    private Bank bank;
    private TransactionService transactionService;
    private Account janAccountPln;
    private Account robertTargetAccountPln;
    private Account johnAccountEur;
    private Account harryAccountUsd;
    private Account janAccountEur;
    private Account frozenAccount;
    private Account overdraftTestAccount;
    private Account transferLimitTestAccount;

    @BeforeEach
    void setUp() throws Exception {
        Field field = Bank.class.getDeclaredField("instance");
        field.setAccessible(true);
        field.set(null, null);
        bank = Bank.getInstance();

        transactionService = new TransactionService();
        janAccountPln = AccountFactory.createCheckingAccount(new Customer("Janusz", "Kowalski", "test@testmail.pl", "januszKowalski", "testPassword"), new BigDecimal("2500"));
        janAccountEur = AccountFactory.createForeignAccount(janAccountPln.getCustomer(), Currency.EUR);
        robertTargetAccountPln = AccountFactory.createCheckingAccount(new Customer("Jan", "Nowak", "test2@testmail.pl", "janNowak", "testPassword2"), new BigDecimal("6000"));
        johnAccountEur = AccountFactory.createForeignAccount(new Customer("John", "Krasinky", "krasinsky@test.mail", "johnKrasinsky", "testPassword"), Currency.EUR);
        harryAccountUsd = AccountFactory.createForeignAccount(new Customer("John", "Smith", "john@test.com", "johnSmith", "test1234"), Currency.USD);
        frozenAccount = AccountFactory.createCheckingAccount(new Customer("John", "Frozen", "john.frozen@wp.pl", "frozenAccountLogin", "test1234"), new BigDecimal("3000"));
        frozenAccount.freezeAccount();
        overdraftTestAccount = AccountFactory.createCheckingAccount(new Customer("Janusz2", "Kowalski2", "test3@testmail.pl", "januszKowalski2", "testPassword2"), new BigDecimal("100"));
        transferLimitTestAccount = AccountFactory.createCheckingAccount(new Customer("Janusz3", "Kowalski3", "test3@testmail.pl", "januszKowalski3", "testPassword3"), new BigDecimal("100"));
    }

    @ParameterizedTest
    @MethodSource("transferNullCombinations")
    void transferNullThrowsException(Account source, Account target, BigDecimal amount) {
        assertThrows(IllegalArgumentException.class, () -> transactionService.transfer(source, target, amount));
    }

    static Stream<Arguments> transferNullCombinations() {
        Account sourceValidAccount = new CheckingAccount(new Customer("valid", "sourceAccount", "vaild@testmail.pl", "validTest", "testPassword2222"), new BigDecimal("30000"));
        Account targetValidAccount = new CheckingAccount(new Customer("valid", "targetAccount", "vaild2@testmail.pl", "validTest2", "testPassword2222"), new BigDecimal("30000"));

        return Stream.of(
                Arguments.of(null, targetValidAccount, new BigDecimal("3000")),
                Arguments.of(sourceValidAccount, null, new BigDecimal("3000")),
                Arguments.of(sourceValidAccount, targetValidAccount, null)
        );
    }

    //PLN -> PLN
    @Test
    void transferPlnToPln() {
        janAccountPln.deposit(new BigDecimal("15"));
        transactionService.transfer(janAccountPln, robertTargetAccountPln, new BigDecimal(10));
        assertEquals(0, janAccountPln.getBalance().compareTo(new BigDecimal("2.5")));
        assertEquals(0, robertTargetAccountPln.getBalance().compareTo(new BigDecimal("10")));
        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("2.5")));
    }

    @Test
    void transferPlnToUsd() {
        janAccountPln.deposit(new BigDecimal("15"));
        transactionService.transfer(janAccountPln, harryAccountUsd, new BigDecimal("10"));
        assertEquals(0, janAccountPln.getBalance().compareTo(new BigDecimal("2.5")));
        BigDecimal result = new BigDecimal("10").divide(ExchangeRates.getSellRate(Currency.USD), 2, RoundingMode.HALF_UP);
        assertEquals(0, harryAccountUsd.getBalance().compareTo(result));
        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("2.5")));
    }

    @Test
    void transferEurToPln() {
        johnAccountEur.deposit(new BigDecimal("20"));
        BigDecimal transferAmount = new BigDecimal("10");
        BigDecimal convertedBankFee = new BigDecimal("2.5").divide(ExchangeRates.getSellRate(Currency.EUR), 2, RoundingMode.HALF_UP);
        BigDecimal expectedJohnBalance = johnAccountEur.getBalance().subtract(transferAmount.add(convertedBankFee));
        BigDecimal result = new BigDecimal("10").multiply(ExchangeRates.getBuyRate(Currency.EUR));

        transactionService.transfer(johnAccountEur, robertTargetAccountPln, transferAmount);

        assertEquals(0, johnAccountEur.getBalance().compareTo(expectedJohnBalance));
        assertEquals(0, robertTargetAccountPln.getBalance().compareTo(result));
        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("2.5")));
    }

    //    waluta obca → waluta obca (powinno rzucić wyjątek — obie różne od PLN)
    @Test
    void transferEurToUsd() {
        johnAccountEur.deposit(new BigDecimal("20"));
        BigDecimal transferAmount = new BigDecimal("10");
        BigDecimal convertedBankFee = new BigDecimal("2.5").divide(ExchangeRates.getSellRate(Currency.EUR), 2, RoundingMode.HALF_UP);
        BigDecimal expectedJohnBalance = johnAccountEur.getBalance().subtract(transferAmount.add(convertedBankFee));
        BigDecimal eurConvertedToPln = transferAmount.multiply(ExchangeRates.getBuyRate(Currency.EUR));
        BigDecimal plnConvertedToUSD = eurConvertedToPln.divide(ExchangeRates.getSellRate(Currency.USD), 2, RoundingMode.HALF_UP);

        transactionService.transfer(johnAccountEur, harryAccountUsd, transferAmount);

        assertEquals(0, transactionService.convertAmount(transferAmount, Currency.EUR, Currency.USD).compareTo(plnConvertedToUSD));
        assertEquals(0, harryAccountUsd.getBalance().compareTo(plnConvertedToUSD));
        assertEquals(0, johnAccountEur.getBalance().compareTo(expectedJohnBalance));
        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("2.5")));
    }

    @Test
    void transferPlnToEurSameCustomer() {
        janAccountPln.deposit(new BigDecimal("10"));
        transactionService.transfer(janAccountPln, janAccountEur, new BigDecimal("10"));
        assertEquals(0, janAccountPln.getBalance().compareTo(BigDecimal.ZERO));
        BigDecimal result = new BigDecimal("10").divide(ExchangeRates.getSellRate(Currency.EUR), 2, RoundingMode.HALF_UP);
        assertEquals(0, janAccountEur.getBalance().compareTo(result));
        assertEquals(0, bank.getBankBalance().compareTo(BigDecimal.ZERO));
    }

    @ParameterizedTest
    @MethodSource("convertAmountNullCombinations")
    void convertAmountNullThrowsException(BigDecimal amount, Currency from, Currency to) {
        assertThrows(IllegalArgumentException.class, () -> transactionService.convertAmount(amount, from, to));
    }

    static Stream<Arguments> convertAmountNullCombinations() {
        BigDecimal validAmount = new BigDecimal("2000");

        return Stream.of(
                Arguments.of(null, Currency.PLN, Currency.EUR),
                Arguments.of(validAmount, null, Currency.EUR),
                Arguments.of(validAmount, Currency.PLN, null)
        );
    }

    @Test
    void transferZero() {
        johnAccountEur.deposit(new BigDecimal("10"));
        assertThrows(InvalidAmountException.class, () -> transactionService.transfer(johnAccountEur, harryAccountUsd, new BigDecimal("0")));
    }

    @Test
    void transferMinus() {
        johnAccountEur.deposit(new BigDecimal("10"));
        assertThrows(InvalidAmountException.class, () -> transactionService.transfer(johnAccountEur, harryAccountUsd, new BigDecimal("-4")));
    }

    //Zepsuty test transferPlnToEurInsufficientFunds w TransactionServiceTest —
    // nie testuje tego, co deklaruje (source ma overdraft 2500 PLN, więc InsufficientFundsException nigdy nie leci). To najbliższy kandydat do naprawy.

    @Test
    void transferPlnToEurInsufficientFunds() {
        overdraftTestAccount.deposit(new BigDecimal("10"));
        assertThrows(InsufficientFundsException.class, () -> transactionService.transfer(overdraftTestAccount, johnAccountEur, new BigDecimal("111")));
        assertEquals(0, overdraftTestAccount.getBalance().compareTo(new BigDecimal("10")));
        assertEquals(0, johnAccountEur.getBalance().compareTo(BigDecimal.ZERO));
        assertEquals(0, bank.getBankBalance().compareTo(BigDecimal.ZERO));
    }

    @Test
    void convertAmountPlnToPln() {
        BigDecimal convertResult = transactionService.convertAmount(new BigDecimal("100"), Currency.PLN, Currency.PLN);
        assertEquals(0, convertResult.compareTo(new BigDecimal(100)));
    }

    @Test
    void convertAmountPlnToGbp() {
        BigDecimal convertResult = transactionService.convertAmount(new BigDecimal("100"), Currency.PLN, Currency.GBP);
        BigDecimal exchangeResult = new BigDecimal(100).divide(ExchangeRates.getSellRate(Currency.GBP), 2, RoundingMode.HALF_UP);
        assertEquals(0, convertResult.compareTo(exchangeResult));
    }

    @Test
    void convertAmountUsdToPln() {
        BigDecimal convertResult = transactionService.convertAmount(new BigDecimal("100"), Currency.USD, Currency.PLN);
        BigDecimal exchangeResult = ExchangeRates.getBuyRate(Currency.USD).multiply(new BigDecimal("100"));
        assertEquals(0, convertResult.compareTo(exchangeResult));
    }

    @Test
    void convertAmountGbpToUsd() {
        BigDecimal amount = new BigDecimal("100");
        BigDecimal gbpConvertedToPln = amount.multiply(ExchangeRates.getBuyRate(Currency.GBP));
        BigDecimal plnConvertedToUSD = gbpConvertedToPln.divide(ExchangeRates.getSellRate(Currency.USD), 2, RoundingMode.HALF_UP);
        assertEquals(0, transactionService.convertAmount(amount, Currency.GBP, Currency.USD).compareTo(plnConvertedToUSD));
    }

    @Test
    void convertAmountGbpToGbp() {
        assertEquals(0, transactionService.convertAmount(new BigDecimal("100"), Currency.GBP, Currency.GBP).compareTo(new BigDecimal("100")));
    }

    @Test
    void convertAmountZero() {
        assertThrows(InvalidAmountException.class, () -> transactionService.convertAmount(new BigDecimal("0"), Currency.PLN, Currency.GBP));
    }

    @Test
    void convertAmountMinus() {
        assertThrows(InvalidAmountException.class, () -> transactionService.convertAmount(new BigDecimal("-100"), Currency.PLN, Currency.GBP));
    }

    @Test
    void transferToFrozenAccountLeavesSourceUntouched() {
        janAccountPln.deposit(new BigDecimal("10"));
        assertThrows(AccountStatusException.class, () -> transactionService.transfer(janAccountPln, frozenAccount, new BigDecimal("10")));
        assertEquals(0, janAccountPln.getBalance().compareTo(new BigDecimal("10")));
        assertEquals(0, frozenAccount.getBalance().compareTo(BigDecimal.ZERO));
        assertEquals(0, bank.getBankBalance().compareTo(BigDecimal.ZERO));
    }

    @ParameterizedTest
    @MethodSource("transferLimitCombinations")
    void transferWithinTransferLimitSucceeds(BigDecimal transferValue) {
        transferLimitTestAccount.setTransferLimit(new BigDecimal("500"));
        transferLimitTestAccount.deposit(new BigDecimal("500"));
        BigDecimal transferLimitTestAccountDesiredBalance = transferLimitTestAccount.getBalance().subtract(transferValue.add(new BigDecimal("2.5")));
        BigDecimal janAccountPlnDesiredBalance = janAccountPln.getBalance().add(transferValue);
        transactionService.transfer(transferLimitTestAccount, janAccountPln, transferValue);

        assertEquals(0, transferLimitTestAccount.getBalance().compareTo(transferLimitTestAccountDesiredBalance));
        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("2.50")));
        assertEquals(0, janAccountPln.getBalance().compareTo(janAccountPlnDesiredBalance));
    }

    static Stream<Arguments> transferLimitCombinations() {
        return Stream.of(
                Arguments.of(new BigDecimal("499")),
                Arguments.of(new BigDecimal("500"))
        );
    }

    @Test
    void transferExceedingTransferLimitThrowsException() {
        transferLimitTestAccount.setTransferLimit(new BigDecimal("400"));
        transferLimitTestAccount.deposit(new BigDecimal("500"));
        janAccountPln.deposit(new BigDecimal("500"));

        assertThrows(TransferLimitException.class, () -> transactionService.transfer(transferLimitTestAccount, janAccountPln, new BigDecimal("401")));
        assertEquals(0, transferLimitTestAccount.getBalance().compareTo(new BigDecimal("500")));
        assertEquals(0, janAccountPln.getBalance().compareTo(new BigDecimal("500")));
        assertEquals(0, bank.getBankBalance().compareTo(BigDecimal.ZERO));
    }

    @Test
    void transferLimitCheckedBeforeCurrencyConversion() {
        janAccountEur.setTransferLimit(new BigDecimal("400"));
        BigDecimal transferAmount = new BigDecimal("400");
        janAccountEur.deposit(new BigDecimal("500"));
        transferLimitTestAccount.setDepositLimit(new BigDecimal("2500"));
        BigDecimal convertedBankFee = new BigDecimal("2.5").divide(ExchangeRates.getSellRate(Currency.EUR), 2, RoundingMode.HALF_UP);
        BigDecimal expectedJanBalance = janAccountEur.getBalance().subtract(transferAmount.add(convertedBankFee));

        transactionService.transfer(janAccountEur, transferLimitTestAccount, transferAmount);

        assertEquals(0, janAccountEur.getBalance().compareTo(expectedJanBalance));
        assertEquals(0, transferLimitTestAccount.getBalance().compareTo(new BigDecimal("400").multiply(new BigDecimal("4.2140"))));
        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("2.50")));
    }

    @Test
    void transferLimitCheckedBeforeInsufficientFunds() {
        transferLimitTestAccount.setTransferLimit(new BigDecimal("50"));
        transferLimitTestAccount.deposit(new BigDecimal("10"));
        assertThrows(TransferLimitException.class, () -> transactionService.transfer(transferLimitTestAccount, janAccountPln, new BigDecimal("200")));
        assertEquals(0, transferLimitTestAccount.getBalance().compareTo(new BigDecimal("10")));
        assertEquals(0, janAccountPln.getBalance().compareTo(BigDecimal.ZERO));
        assertEquals(0, bank.getBankBalance().compareTo(BigDecimal.ZERO));
    }

    @Test
    void transferOverdraftHappyPath() {
        BigDecimal deposit = new BigDecimal("100");
        BigDecimal transferAmount = new BigDecimal("600");
        BigDecimal bankFee = new BigDecimal("2.5");
        BigDecimal expectedSourceBalance = deposit.subtract(transferAmount.add(bankFee));

        janAccountPln.deposit(deposit);
        transactionService.transfer(janAccountPln, robertTargetAccountPln, transferAmount);

        assertEquals(0, janAccountPln.getBalance().compareTo(expectedSourceBalance));
        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("2.5")));
        assertEquals(0, robertTargetAccountPln.getBalance().compareTo(new BigDecimal("600")));
    }
}