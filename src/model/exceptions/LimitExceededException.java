package model.exceptions;

public class LimitExceededException extends BankingException {
    public LimitExceededException(String message) {
        super(message);
    }
}
