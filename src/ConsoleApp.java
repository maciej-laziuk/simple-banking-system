import java.util.Scanner;

public class ConsoleApp {

    public void run() {
        Scanner scanner = new Scanner(System.in);
        String nextLine = scanner.nextLine();
        while (!nextLine.equals("exit")) {
            System.out.println("You've entered: " + nextLine);
            nextLine = scanner.nextLine();
        }
        System.out.println("The programm has been terminated");
        scanner.close();
    }
}
