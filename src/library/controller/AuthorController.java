package library.controller;

import library.model.Author;
import library.service.AuthorService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class AuthorController {
    private static final Scanner scanner = new Scanner(System.in);
    private static final AuthorService authorService = new AuthorService();

    public static void manageAuthorsMenu() {
        boolean running = true;

        while (running) {
            System.out.println("\n=== Hantera författare ===");
            System.out.println("1. Visa alla författare");
            System.out.println("2. Lägg till författare");
            System.out.println("3. Redigera författare");
            System.out.println("0. Tillbaka");
            System.out.print("Välj: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    showAllAuthors();
                    break;
                case "2":
                    addNewAuthor();
                    break;
                case "3":
                    editAuthor();
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Ogiltigt val.");
            }
        }
    }

    public static void showAllAuthors() {
        List<Author> authors = authorService.getAllAuthors();

        if (authors.isEmpty()) {
            System.out.println("Inga författare hittades.");
            return;
        }

        System.out.println("\n=== Alla författare ===");
        for (Author author : authors) {
            System.out.println(author);
        }
    }

    public static void addNewAuthor() {
        try {
            System.out.println("\n=== Lägg till författare ===");

            System.out.print("Förnamn: ");
            String firstName = scanner.nextLine().trim();

            System.out.print("Efternamn: ");
            String lastName = scanner.nextLine().trim();

            System.out.print("Nationalitet: ");
            String nationality = scanner.nextLine().trim();

            System.out.print("Födelsedatum (YYYY-MM-DD): ");
            LocalDate birthdate = LocalDate.parse(scanner.nextLine().trim());

            authorService.addNewAuthor(firstName, lastName, nationality, birthdate);
            System.out.println("Författaren lades till.");

        } catch (DateTimeParseException e) {
            System.out.println("Fel datumformat. Använd YYYY-MM-DD.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void editAuthor() {
        try {
            showAllAuthors();

            System.out.print("\nAnge id på författaren du vill redigera: ");
            int authorId = Integer.parseInt(scanner.nextLine().trim());

            Author author = authorService.getAuthorById(authorId);

            if (author == null) {
                System.out.println("Författaren hittades inte.");
                return;
            }

            System.out.println("\nLämna tomt och tryck Enter för att behålla nuvarande värde.");

            System.out.print("Förnamn (" + author.getFirstName() + "): ");
            String firstName = scanner.nextLine().trim();
            if (!firstName.isBlank()) {
                author.setFirstName(firstName);
            }

            System.out.print("Efternamn (" + author.getLastName() + "): ");
            String lastName = scanner.nextLine().trim();
            if (!lastName.isBlank()) {
                author.setLastName(lastName);
            }

            System.out.print("Nationalitet (" + author.getNationality() + "): ");
            String nationality = scanner.nextLine().trim();
            if (!nationality.isBlank()) {
                author.setNationality(nationality);
            }

            System.out.print("Födelsedatum (" + author.getBirthdate() + ") [YYYY-MM-DD]: ");
            String birthdateInput = scanner.nextLine().trim();
            if (!birthdateInput.isBlank()) {
                author.setBirthdate(LocalDate.parse(birthdateInput));
            }

            authorService.updateAuthor(author);
            System.out.println("Författaren uppdaterades.");

        } catch (NumberFormatException e) {
            System.out.println("Ogiltigt id.");
        } catch (DateTimeParseException e) {
            System.out.println("Fel datumformat. Använd YYYY-MM-DD.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}