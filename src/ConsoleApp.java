import model.Account;
import model.Currency;
import model.Customer;
import model.exceptions.BankingException;
import model.exceptions.UserNotLoggedInException;
import service.AuthService;
import service.TransactionService;
import service.CustomerRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

public class ConsoleApp {

    private final AuthService authService;
    private final TransactionService transactionService;
    private final CustomerRepository customerRepository;
    private final Scanner scanner = new Scanner(System.in);
    private boolean running = true;

    public ConsoleApp(AuthService authService, TransactionService transactionService, CustomerRepository customerRepository) {
        this.authService = authService;
        this.transactionService = transactionService;
        this.customerRepository = customerRepository;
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
            System.out.println("3. Exit");
            System.out.println("4. Log out");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    checkBalanceAllAccounts(loggedCustomer);
                    break;

                case "2":
                    displayAllAccounts(loggedCustomer);
                    break;

                case "3":
                    authService.logOut();
                    running = false;
                    break;

                case "4":
                    authService.logOut();
                    this.login();
                    break;

                default:
                    System.out.println("Your choice isn't valid. The menu will be displayed once again.\n");
            }
        }
        System.out.println("The program has been terminated");
        scanner.close();
    }

    void checkBalanceAllAccounts(Customer loggedCustomer) {
        Map<Currency, BigDecimal> balances = loggedCustomer.getBalances();
        if (balances.isEmpty()) {
            System.out.println("You don't have any accounts");
        } else {
            for (Map.Entry<Currency, BigDecimal> entry : balances.entrySet()) {
                System.out.println(entry.getKey() + ": " + entry.getValue());
            }
        }
    }

    void displayAllAccounts(Customer loggedCustomer) {
        boolean displayAllAccountsRunning = true;
        List<Account> accounts = loggedCustomer.getAccounts();
        if (accounts.isEmpty()) {
            System.out.println("You don't have any accounts");
        } else {
            while (displayAllAccountsRunning) {
                for (int i = 0; i < accounts.size(); i++) {
                    System.out.println((i + 1) + ": " + accounts.get(i));
                }

                System.out.println("Choose your account or type in 0 to come back to the main menu.");
                int accountChoice;
                try {
                    accountChoice = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid option.\n");
                    continue;
                }

                if (accountChoice == 0) {
                    displayAllAccountsRunning = false;
                } else if (accountChoice >= 1 && accountChoice <= accounts.size()) {
                    accountMenu(accounts.get(accountChoice - 1));
                } else {
                    System.out.println("Choose the correct option.\n");
                }
            }
        }
    }

    void accountMenu(Account account) {
        boolean accountMenuRunning = true;
        while (accountMenuRunning) {
            System.out.println("\n=== Chosen Account " + account + " ===");
            System.out.println("1. Make a deposit.");
            System.out.println("2. Make a withdrawal.");
            System.out.println("3. Make a transfer.");
            System.out.println("0. Return to accounts list.");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    System.out.println("Type in the amount:");
                    String depositValue = scanner.nextLine();
                    try {
                        account.deposit(new BigDecimal(depositValue));
                        System.out.println("Successfully deposited " + depositValue + " " + account.getCurrency() + ".");
                    } catch (BankingException e) {
                        System.out.println(e.getMessage());
                    } catch (NumberFormatException e) {
                        System.out.println("Please enter a valid amount.\n");
                    }
                    break;

                case "2":
                    System.out.println("Type in the amount:");
                    String withdrawalValue = scanner.nextLine();
                    try {
                        account.withdraw(new BigDecimal(withdrawalValue));
                        System.out.println("Successfully withdrawn " + withdrawalValue + " " + account.getCurrency() + ".");
                    } catch (BankingException e) {
                        System.out.println(e.getMessage());
                    } catch (NumberFormatException e) {
                        System.out.println("Please enter a valid amount.\n");
                    }
                    break;

                case "3":
                    System.out.println("Type in the IBAN number of the target account:");
                    String ibanNumber = scanner.nextLine();
                    Optional<Account> optionalTargetAccount = customerRepository.findByIban(ibanNumber);
                    try {
                        if (optionalTargetAccount.isPresent()) {
                            Account targetAccount = optionalTargetAccount.get();
                            if (targetAccount.getIban().equals(account.getIban())) {
                                System.out.println("The source and target accounts are the same.");
                            } else {
                                BigDecimal calculatedTransferFee = transactionService.calculateTransferFee(account, targetAccount);
                                if (calculatedTransferFee.compareTo(BigDecimal.ZERO) > 0) {
                                    System.out.println("A transfer fee of " + calculatedTransferFee + " " + account.getCurrency() + " will be charged.");
                                }
                                System.out.println("Type in the amount:");
                                String transferValue = scanner.nextLine();
                                transactionService.transfer(account, targetAccount, new BigDecimal(transferValue));
                                System.out.println("The transfer has been completed successfully.");
                            }
                        } else {
                            System.out.println("The account can't be found.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Please enter a valid amount.\n");
                    } catch (BankingException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case "0":
                    accountMenuRunning = false;
                    break;

                default:
                    System.out.println("Your choice isn't valid. The menu will be displayed once again.\n");
            }
        }
    }
}