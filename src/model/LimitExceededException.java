package model;

public class LimitExceededException extends BankingException {
    public LimitExceededException(String message) {
        super(message);
    }
}
