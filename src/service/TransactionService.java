    package service;

    import model.Account;
    import model.Bank;
    import model.Currency;
    import model.ExchangeRates;
    import model.exceptions.InvalidAmountException;

    import java.math.BigDecimal;

    public class TransactionService {

        /// TODO: fix source.withdraw(amount) bug + fix file indentation
        public void transfer(Account source, Account target, BigDecimal amount) {
            if (amount == null) {
                throw new IllegalArgumentException("Error: amount cannot be null");
            }
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new InvalidAmountException("Error: amount must be higher than 0;");
            }
            if (source.getCustomer().equals(target.getCustomer())) {
                BigDecimal convertedAmount = convertAmount(amount, source.getCurrency(), target.getCurrency());
                source.withdraw(convertedAmount);
                target.deposit(convertedAmount);
            } else{

                BigDecimal convertedAmount = convertAmount(amount, source.getCurrency(), target.getCurrency());
                source.withdraw(convertedAmount);
                target.deposit(convertedAmount);
                Bank.getInstance().collectTransferFee(new BigDecimal("2.50"));
            }
        }

        //convertAmount(BigDecimal amount, Currency from, Currency to) przyjmuje kwotę w walucie from
        // i zwraca kwotę w walucie to. Np. convertAmount(100, PLN, USD) zwraca ile dolarów dostaje odbiorca za 100 PLN.

        public BigDecimal convertAmount(BigDecimal amount, Currency from, Currency to){
            BigDecimal convertedAmount = null;

            if (amount == null || from == null || to == null ){
                throw new IllegalArgumentException("Error: Parameters cannot be null");
            }
            if (from != Currency.PLN && to != Currency.PLN){
                throw new IllegalArgumentException("Error: At least one of the currencies must be PLN");
            }
            if (from == Currency.PLN && to == Currency.PLN){
                convertedAmount =  amount;
            }
            if (from == Currency.PLN && to != Currency.PLN){
               convertedAmount = amount.multiply(ExchangeRates.getSellRate(to));
            }
            if (from != Currency.PLN && to == Currency.PLN){
                convertedAmount = amount.multiply(ExchangeRates.getBuyRate(from));
            }
            return convertedAmount;
        }
    }
