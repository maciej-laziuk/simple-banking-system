import model.Currency;
import model.Customer;
import model.exceptions.BankingException;
import service.AuthService;
import model.exceptions.UserNotLoggedInException;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Scanner;

public class ConsoleApp {

    private final AuthService authService;
    Scanner scanner = new Scanner(System.in);
    boolean running = true;
    boolean runningLogin = true;

    public ConsoleApp(AuthService authService) {
        this.authService = authService;
    }


    private void login() {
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
            System.out.println("\n=== BANK CLI ===");
            System.out.println("1. Check the balance of your accounts");
            System.out.println("2. Wpłać pieniądze");
            System.out.println("3. Wypłać pieniądze");
            System.out.println("4. Zakończ");
            System.out.print("Wybierz opcję: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    Customer loggedCustomer = authService.getLoggedInCustomer();
                    Map<Currency, BigDecimal> balances = loggedCustomer.getBalances();

                    if (loggedCustomer == null) {
                        throw new UserNotLoggedInException("Error: You're not logged in.");
                    }
                    if (balances.isEmpty()) {
                        // czy zrobic tutaj wywolanie exception'a???
                        System.out.println("You don't have any accounts");
                    }
                    for (Map.Entry<Currency, BigDecimal> entry : balances.entrySet()) {
                        System.out.println(entry.getKey() + ": " + entry.getValue());
                    }

                    break;

                case "2":

                    break;

                case "3":

                    break;

                case "4":

                    break;
            }


            if (choice.equals("exit")) {
                running = false;
            }


        }
        System.out.println("The program has been terminated");
        scanner.close();
    }
}