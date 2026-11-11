package service;

import model.Account;
import model.Customer;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CustomerRepository {
    private List<Customer> customersList = new ArrayList<>();

    public void addCustomer(Customer customer) {
        this.customersList.add(customer);
    }

    public void removeCustomer(Customer customer) {
        this.customersList.remove(customer);
    }

    public Optional<Customer> findByLogin(String login) {
        Customer foundCustomer = null;
        for (int i = 0; i < customersList.size(); i++) {
            if (customersList.get(i).getLogin().equals(login)) {
                foundCustomer = customersList.get(i);
                return Optional.of(foundCustomer);
            }
        }
        return Optional.empty();
    }

    public Optional<Account> findByIban(String iban) {
        for (int i = 0; i < customersList.size(); i++) {
            List<Account> accountsList = customersList.get(i).getAccounts();

            for (int k = 0; k < accountsList.size(); k++) {
                Account retrievedAccount = accountsList.get(k);
                if (retrievedAccount.getIban().equals(iban)) {
                    return Optional.of(retrievedAccount);
                }
            }
        }
        return Optional.empty();
    }
}
