package model.exceptions;

public class SameAccountTransferException extends BankingException {
    public SameAccountTransferException(String message) {
        super(message);
    }
}
