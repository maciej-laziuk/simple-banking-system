package model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Customer {
    private UUID uuid;
    private String firstName;
    private String lastName;
    private String email;
    private String login;
    private String passwordHash;
    private Role role;
    private List<Account> accounts;

    public Customer(String firstName, String lastName, String email, String login, String passwordHash, Role role) {
        this.uuid = UUID.randomUUID();
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.login = login;
        this.passwordHash = passwordHash;
        this.role = role;
        this.accounts = new ArrayList<Account>();
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getLogin() {
        return this.login;
    }

    public Role getRole() {
        return this.role;
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    public boolean isPasswordValid(String password) {
        if (password == null) {
            throw new IllegalArgumentException("Error: the password cannot be null.");
        }
        return password.equals(this.passwordHash);
    }
}
