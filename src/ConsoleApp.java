import model.Account;
import model.Currency;
import model.Customer;
import model.exceptions.BankingException;
import service.AuthService;
import model.exceptions.UserNotLoggedInException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleApp {

    private final AuthService authService;
    private final Scanner scanner = new Scanner(System.in);
    private boolean running = true;

    public ConsoleApp(AuthService authService) {
        this.authService = authService;
    }

    private void login() {
        boolean runningLogin = true;
        while (runningLogin) {
            try {
                System.out.println("Type in your login: ");
                String login = scanner.nextLine();
                System.out.println("Type in your password: ");
                String password = scanner.nextLine();

                authService.logIn(login, password);
                runningLogin = false;
            } catch (BankingException e) {
                System.out.println("Incorrect login or password");
            }
        }
    }

    public void run() {
        this.login();
        while (running) {
            Customer loggedCustomer = authService.getLoggedInCustomer();

            if (loggedCustomer == null) {
                throw new UserNotLoggedInException("Error: You're not logged in.");
            }
            System.out.println("\n=== BANK CLI ===");
            System.out.println("Choose an option.");
            System.out.println("1. Check the balance of your accounts");
            System.out.println("2. Display all your accounts");
            System.out.println("3. Make a withdrawal");
            System.out.println("4. Exit");
            System.out.println("5. Log out");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    Map<Currency, BigDecimal> balances = loggedCustomer.getBalances();
                    if (balances.isEmpty()) {
                        System.out.println("You don't have any accounts");
                    } else {
                        for (Map.Entry<Currency, BigDecimal> entry : balances.entrySet()) {
                            System.out.println(entry.getKey() + ": " + entry.getValue());
                        }
                    }
                    break;

                case "2":
                    //authService.getLoggedInCustomer().getAccounts();
                   List<Account> accounts= authService.getLoggedInCustomer().getAccounts();
                    if (accounts.isEmpty()) {
                        System.out.println("You don't have any accounts");
                    } else {
                        for (Account account : accounts) {
                            System.out.println(account);
                        }
                    }
                    break;

                case "3":

                    break;

                case "4":
                    authService.logOut();
                    running = false;
                    break;

                case "5":
                    authService.logOut();
                    this.login();
                    break;

                default:
                    System.out.println("Your choice isn't valid. The menu will be displayed once again.");
            }
        }
        System.out.println("The program has been terminated");
        scanner.close();
    }
}