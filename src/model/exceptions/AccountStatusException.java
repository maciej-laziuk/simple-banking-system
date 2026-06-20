package model.exceptions;

public class AccountStatusException extends BankingException{
    public AccountStatusException(String message){
        super(message);
    }
}
