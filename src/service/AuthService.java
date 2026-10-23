package service;

import model.Customer;
import model.exceptions.CustomerNotFoundException;
import model.exceptions.InvalidPasswordException;
import model.exceptions.UserAlreadyLoggedInException;
import model.exceptions.UserNotLoggedInException;

import java.util.Optional;

public class AuthService {

    private CustomerRepository repo;
    private Customer loggedInCustomer;

    public AuthService(CustomerRepository customerRepository) {
        this.repo = customerRepository;
    }

    public Customer getLoggedInCustomer() {
        return this.loggedInCustomer;
    }

    public Customer checkIfPasswordCorrect(String login, String password) {
        Optional<Customer> foundCustomer = this.repo.findByLogin(login);
        if (foundCustomer.isPresent()) {
            Customer customer = foundCustomer.get();
            boolean result = customer.isPasswordValid(password);

            if (result) {
                return customer;
            } else throw new InvalidPasswordException("Error: The password is not valid.");
        } else throw new CustomerNotFoundException("Error: The User does not exist.");
    }

    public void logIn(String login, String password) {
        if (login == null || password == null) {
            throw new IllegalArgumentException("Error: Login and Password cannot be null.");
        }
        if (this.loggedInCustomer != null) {
            throw new UserAlreadyLoggedInException("Error: User is already logged in.");
        }
        this.loggedInCustomer = this.checkIfPasswordCorrect(login, password);
    }

    public void logOut() {
        if (this.loggedInCustomer != null) {
            this.loggedInCustomer = null;
        } else throw new UserNotLoggedInException("The user is not logged in");
    }
}