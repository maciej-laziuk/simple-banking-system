import model.Account;
import model.Customer;
import model.Role;
import service.AccountFactory;

public class Main {
    public static void main(String[] args) {
        System.out.println("Hello world!");


        Account businessAcc = AccountFactory.createBusinessAccount(new Customer("Maciej", "Kowalski", "test@buziaczek.pl", "user89", "TestPassword", Role.CUSTOMER));

    }
}