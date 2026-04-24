package library.controller;

import library.dto.AdminFineDTO;
import library.dto.AdminLoanDTO;
import library.dto.LoanDTO;
import library.model.Member;
import library.service.FineService;
import library.service.LoanService;
import library.model.NotificationType;

import java.util.List;
import java.util.Scanner;

public class LoanController {

    private static Scanner scanner = new Scanner(System.in);
    private static LoanService loanService = new LoanService();
    private static FineService fineService = new FineService();

    public static void loansMenu(Member loggedInMember) {
        boolean running = true;

        while (running) {
            printLoansMenu();
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    borrowBook(loggedInMember);
                    break;
                case "2":
                    returnBook(loggedInMember);
                    break;
                case "3":
                    extendLoan(loggedInMember);
                    break;
                case "4":
                    showActiveLoans(loggedInMember);
                    break;
                case "5":
                    showLoanHistory(loggedInMember);
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Ogiltigt val, försök igen.");
            }
        }
    }

    private static void printLoansMenu() {
        System.out.println("\n=== Lån ===");
        System.out.println("1. Låna bok");
        System.out.println("2. Returnera bok");
        System.out.println("3. Förläng lån");
        System.out.println("4. Se pågående lån");
        System.out.println("5. Se lånhistorik");
        System.out.println("0. Tillbaka");
        System.out.print("Välj: ");
    }

    private static void borrowBook(Member loggedInMember) {
        try {
            System.out.println("\n=== Låna bok ===");

            System.out.print("Skanna ISBN (eller skriv manuellt): ");
            String isbn = scanner.nextLine().trim();

            loanService.borrowBookByIsbn(loggedInMember.getId(), isbn);

            System.out.println("Boken har lånats.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void returnBook(Member loggedInMember) {
        try {
            System.out.println("\n=== Returnera bok ===");

            System.out.print("Ange ISBN: ");
            String isbn = scanner.nextLine().trim();

            loanService.returnBookByIsbn(loggedInMember.getId(), isbn);

            System.out.println("Boken har returnerats.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void extendLoan(Member loggedInMember) {
        try {
            System.out.println("\n=== Förläng lån ===");

            System.out.print("Ange loanId: ");
            int loanId = Integer.parseInt(scanner.nextLine().trim());

            loanService.extendLoan(loggedInMember.getId(), loanId);

            System.out.println("Lånet har förlängts med 14 dagar.");

        } catch (NumberFormatException e) {
            System.out.println("Ogiltigt loanId.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void showActiveLoans(Member loggedInMember) {
        try {
            List<LoanDTO> loans = loanService.getActiveLoansByMemberId(loggedInMember.getId());

            if (loans.isEmpty()) {
                System.out.println("Du har inga aktiva lån.");
                return;
            }

            System.out.println("\n=== Mina aktiva lån ===");
            for (LoanDTO loan : loans) {
                System.out.println(loan);
            }

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void showLoanHistory(Member loggedInMember) {
        try {
            List<LoanDTO> loans = loanService.getLoanHistoryByMemberId(loggedInMember.getId());

            if (loans.isEmpty()) {
                System.out.println("Du har ingen lånehistorik.");
                return;
            }

            System.out.println("\n=== Min lånehistorik ===");
            for (LoanDTO loan : loans) {
                System.out.println(loan);
            }

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void manageLoansMenu() {
        boolean running = true;

        while (running) {
            printManageLoansMenu();
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    showAllActiveLoans();
                    break;
                case "2":
                    showAllFines();
                    break;
                case "3":
                    sendNotification();
                    break;
                case "4":
                    registerBookReturn();
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Ogiltigt val, försök igen.");
            }
        }
    }

    private static void printManageLoansMenu() {
        System.out.println("\n=== Hantera lån ===");
        System.out.println("1. Se alla pågående lån");
        System.out.println("2. Se alla böter");
        System.out.println("3. Skicka notifikation till låntagare");
        System.out.println("4. Registrera retur av bok");
        System.out.println("0. Tillbaka");
        System.out.print("Välj: ");
    }
    private static void showAllActiveLoans() {
        List<AdminLoanDTO> loans = loanService.getAllActiveLoans();

        if (loans.isEmpty()) {
            System.out.println("Det finns inga aktiva lån.");
            return;
        }

        System.out.println("\n=== Alla aktiva lån ===");
        for (AdminLoanDTO loan : loans) {
            System.out.println(loan);
        }
    }

    private static void showAllFines() {
        List<AdminFineDTO> fines = fineService.getAllFines();

        if (fines.isEmpty()) {
            System.out.println("Det finns inga böter.");
            return;
        }

        System.out.println("\n=== Alla böter ===");
        for (AdminFineDTO fine : fines) {
            System.out.println(fine);
        }
    }

    private static void sendNotification() {
        try {
            System.out.println("\n=== Skicka notifikation ===");

            System.out.print("Ange loanId: ");
            int loanId = Integer.parseInt(scanner.nextLine().trim());

            System.out.println("Välj meddelande:");
            System.out.println("1. Returpåminnelse");
            System.out.println("2. Förseningsnotis");
            System.out.println("3. Omgående retur");
            System.out.println("4. Skriv eget meddelande");
            System.out.print("Val: ");

            String choice = scanner.nextLine().trim();
            NotificationType type;
            String message;

            switch (choice) {
                case "1":
                    type = NotificationType.LOAN_REMINDER;
                    message = "Påminnelse: Din bok ska returneras inom 3 dagar.";
                    break;

                case "2":
                    type = NotificationType.OVERDUE_WARNING;
                    message = "Din bok är försenad. Vänligen returnera den så snart som möjligt.";
                    break;

                case "3":
                    type = NotificationType.ACCOUNT_SUSPENDED;
                    message = "Ditt konto har spärrats på grund av ej återlämnade böcker. Kontakta biblioteket.";
                    break;

                case "4":
                    type = NotificationType.CUSTOM;
                    System.out.print("Skriv meddelande: ");
                    message = scanner.nextLine().trim();
                    break;

                default:
                    System.out.println("Ogiltigt val.");
                    return;
            }

            loanService.sendNotification(loanId, type, message);
            System.out.println("Notifikationen skickades.");

        } catch (NumberFormatException e) {
            System.out.println("Ogiltigt loanId.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void registerBookReturn() {
        try {
            System.out.println("\n=== Registrera retur av bok ===");

            System.out.print("Ange loanId: ");
            int loanId = Integer.parseInt(scanner.nextLine().trim());

            loanService.registerBookReturn(loanId);

            System.out.println("Returen registrerades.");

        } catch (NumberFormatException e) {
            System.out.println("Ogiltigt loanId.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }
}
