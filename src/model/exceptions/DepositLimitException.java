package model.exceptions;

public class DepositLimitException extends LimitExceededException{
    public DepositLimitException(String message){
        super(message);
    }
}
