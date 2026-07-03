package service;

import model.Customer;
import model.exceptions.CustomerNotFoundException;
import model.exceptions.InvalidPasswordException;

import java.util.Optional;

public class AuthService {

    private CustomerRepository repo;
    private Customer loggedInCustomer;

    public AuthService(CustomerRepository customerRepository) {
        this.repo = customerRepository;
    }

    public Customer checkIfPasswordCorrect(String login, String password) {
        Optional<Customer> foundCustomer = this.repo.findByLogin(login);

        if (foundCustomer.isPresent()) {
            Customer customer = foundCustomer.get();
            boolean result = customer.isPasswordValid(password);

            if (result) {
                return customer;
            } else throw new InvalidPasswordException("Error: The user has not been found");
        } else throw new CustomerNotFoundException("Error: The User does not exist.");
    }

    public void login(String login, String password) {
        if (login == null || password == null) {
            throw new IllegalArgumentException("Error: Login and Password cannot be null.");
        }
        this.loggedInCustomer = this.checkIfPasswordCorrect(login, password);
    }
}