package model;

import java.util.Objects;
import java.util.UUID;

public class Person {
    private UUID uuid;
    private String firstName;
    private String lastName;
    private String email;
    private String login;
    private String passwordHash;

    public Person(String firstName, String lastName, String email, String login, String passwordHash) {
        this.uuid = UUID.randomUUID();
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.login = login;
        this.passwordHash = passwordHash;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getEmail() {
        return email;
    }

    public String getLogin() {
        return login;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Person)) {
            return false;
        }
        return  this.uuid.equals(((Person) obj).uuid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uuid);
    }

    public boolean isPasswordValid(String password) {
        if (password == null) {
            throw new IllegalArgumentException("Error: the password cannot be null.");
        }
        return password.equals(this.passwordHash);
    }
}
