package model;

import java.util.ArrayList;
import java.util.List;

public class Customer extends Person {

    private List<Account> accounts;

    public Customer(String firstName, String lastName, String email, String login, String passwordHash) {
        super(firstName, lastName, email, login, passwordHash);

        this.accounts = new ArrayList<Account>();
    }

    public List<Account> getAccounts() {
        return accounts;
    }
}
