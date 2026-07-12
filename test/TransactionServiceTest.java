import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import service.AccountFactory;
import service.TransactionService;


import java.lang.reflect.Field;
import java.math.BigDecimal;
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
        janAccountPln.deposit(new BigDecimal("10"));
        transactionService.transfer(janAccountPln, robertTargetAccountPln, new BigDecimal(10));
        assertEquals(0, janAccountPln.getBalance().compareTo(new BigDecimal("0")));
        assertEquals(0, robertTargetAccountPln.getBalance().compareTo(new BigDecimal("10")));
        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("2.5")));
    }

    @Test
    void transferPlnToUsd() {
        janAccountPln.deposit(new BigDecimal("10"));
        transactionService.transfer(janAccountPln, harryAccountUsd, new BigDecimal("10"));
        assertEquals(0, janAccountPln.getBalance().compareTo(BigDecimal.ZERO));
        BigDecimal result = new BigDecimal("10").multiply(ExchangeRates.getSellRate(Currency.USD));
        assertEquals(0, harryAccountUsd.getBalance().compareTo(result));
        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("2.5")));
    }

    @Test
    void transferEurToPln() {
        johnAccountEur.deposit(new BigDecimal("10"));
        transactionService.transfer(johnAccountEur, robertTargetAccountPln, new BigDecimal("10"));
        assertEquals(0, johnAccountEur.getBalance().compareTo(BigDecimal.ZERO));
        BigDecimal result = new BigDecimal("10").multiply(ExchangeRates.getBuyRate(Currency.EUR));
        assertEquals(0, robertTargetAccountPln.getBalance().compareTo(result));
        assertEquals(0, bank.getBankBalance().compareTo(new BigDecimal("2.5")));
    }

    //    waluta obca → waluta obca (powinno rzucić wyjątek — obie różne od PLN)
    @Test
    void transferEurToUsd() {
        johnAccountEur.deposit(new BigDecimal("10"));
        assertThrows(IllegalArgumentException.class, () -> transactionService.transfer(johnAccountEur, harryAccountUsd, new BigDecimal("10")));
    }

    @Test
    void transferPlnToEurSameCustomer() {
        janAccountPln.deposit(new BigDecimal("10"));
        transactionService.transfer(janAccountPln, janAccountEur, new BigDecimal("10"));
        assertEquals(0, janAccountPln.getBalance().compareTo(BigDecimal.ZERO));
        BigDecimal result = new BigDecimal("10").multiply(ExchangeRates.getSellRate(Currency.EUR));
        assertEquals(0, janAccountEur.getBalance().compareTo(result));
        assertEquals(0, bank.getBankBalance().compareTo(BigDecimal.ZERO));
    }


//
//            1. PLN → PLN
//    Wejście: amount=100, from=PLN, to=PLN. Oczekiwany wynik: zwrócona kwota niezmieniona (bez żadnego przeliczenia, bez użycia buyRate/sellRate).
//
//            2. PLN → waluta obca (dla każdej z trzech: GBP, USD, EUR)
//    Wejście: amount=X, from=PLN, to=GBP/USD/EUR. Oczekiwany wynik: amount * ExchangeRates.getSellRate(to). Masz to już pośrednio przez transfer() dla USD — zrób bezpośrednio na convertAmount, i dopisz brakujące GBP/EUR.
//
//3. Waluta obca → PLN (dla każdej z trzech)
//    Wejście: amount=X, from=GBP/USD/EUR, to=PLN. Oczekiwany wynik: amount * ExchangeRates.getBuyRate(from).
//
//            4. Waluta obca → inna waluta obca
//    Wejście: np. from=EUR, to=USD. Oczekiwany wynik: IllegalArgumentException (masz to już przez transfer() jako transferEurToUsd — warto też bezpośrednio na convertAmount, bez owijania w transfer).
//
//            5. Ta sama waluta obca → ta sama waluta obca (edge case)
//    Wejście: from=EUR, to=EUR. Zgodnie z aktualnym kodem (from != PLN && to != PLN → throw) — też rzuci wyjątek, mimo że from == to. Test, który to potwierdza, jednocześnie dokumentuje tę decyzję projektową (czy to zamierzone, czy błąd — możesz to potem przemyśleć).
//
//            6. Kwota ujemna / zerowa, wołana bezpośrednio na convertAmount
//    Wejście: amount=-5 albo amount=0, from=PLN, to=USD. Zauważ: convertAmount nie waliduje znaku kwoty (tę walidację robi transfer() przed wywołaniem convertAmount). Co się stanie, jeśli zawołasz convertAmount z ujemną kwotą bez przechodzenia przez transfer()? Czy to jest zachowanie, którego chcesz, czy odkryjesz kolejny "gap" jak z equals()?
//
//            7. (już masz) null jako amount/from/to — pokryte przez convertAmountNullThrowsException.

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
}
