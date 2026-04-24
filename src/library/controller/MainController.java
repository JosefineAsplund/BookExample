package library.controller;

import java.util.Scanner;

import static library.controller.BookController.publicBooksMenu;
import static library.controller.MemberController.loginMenu;

public class MainController {
    static Scanner scanner = new Scanner(System.in);

    public static void mainMenu() {
        boolean running = true;

        while (running) {
            printMainMenu();
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    publicBooksMenu();
                    break;
                case "2":
                    loginMenu();
                    break;
                case "0":
                    System.out.println("Programmet avslutas. Hej då!");
                    running = false;
                    break;
                default:
                    System.out.println("Ogiltigt val, försök igen.");
            }
        }
    }

    public static void printMainMenu() {
        System.out.println("\n=== Huvudmeny ===");
        System.out.println("1. Utforska böcker");
        System.out.println("2. Logga in");
        System.out.println("0. Avsluta");
        System.out.print("Välj: ");
    }

    public static void librarianMenu() {
        boolean running = true;

        while (running) {
            System.out.println("\n=== Bibliotekarie ===");
            System.out.println("1. Hantera böcker");
            System.out.println("2. Hantera författare");
            System.out.println("3. Hantera låntagare");
            System.out.println("4. Hantera lån");
            System.out.println("0. Tillbaka");
            System.out.print("Välj: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    BookController.manageBooksMenu();
                    break;
                case "2":
                    AuthorController.manageAuthorsMenu();
                    break;
                case "3":
                    MemberController.manageMembersMenu();
                    break;
                case "4":
                    LoanController.manageLoansMenu();
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Ogiltigt val.");
            }
        }
    }
}