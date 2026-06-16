package model;

public class WithdrawLimitException extends LimitExceededException{
    public WithdrawLimitException(String message){
        super(message);
    }

}
