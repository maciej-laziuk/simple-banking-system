package model.exceptions;

public class InvalidPasswordException extends BankingException{
    public InvalidPasswordException(String message) {
        super(message);
    }
}
