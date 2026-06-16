package model;

public class DepositLimitException extends LimitExceededException{
    public DepositLimitException(String message){
        super(message);
    }
}
