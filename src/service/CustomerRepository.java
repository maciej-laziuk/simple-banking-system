package service;

import model.Customer;

import java.util.ArrayList;
import java.util.List;

public class CustomerRepository {
    private List<Customer> customersList = new ArrayList<>();

    public void addCustomer(Customer customer){
        this.customersList.add(customer);
    }

    public void removeCustomer(Customer customer){
        this.customersList.remove(customer);
    }
}
