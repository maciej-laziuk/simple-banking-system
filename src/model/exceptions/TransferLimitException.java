package model.exceptions;

public class TransferLimitException extends LimitExceededException {
    public TransferLimitException(String message) {
        super(message);
    }
}
