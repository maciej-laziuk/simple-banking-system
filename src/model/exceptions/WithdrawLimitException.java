package model.exceptions;

public class WithdrawLimitException extends LimitExceededException{
    public WithdrawLimitException(String message){
        super(message);
    }

}
