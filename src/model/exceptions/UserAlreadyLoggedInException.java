package model.exceptions;

public class UserAlreadyLoggedInException extends BankingException {
    public UserAlreadyLoggedInException(String message) {
        super(message);
    }
}
