package model.exceptions;

public class UserNotLoggedInException extends BankingException {
    public UserNotLoggedInException(String message) {
        super(message);
    }
}
