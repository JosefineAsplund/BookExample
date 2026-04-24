package library.controller;

import library.dto.BookDTO;
import library.dto.TopBookDTO;
import library.model.Book;
import library.service.BookService;
import library.model.Author;
import library.model.Category;
import library.service.AuthorService;
import library.service.CategoryService;

import java.util.List;
import java.util.Scanner;

public class BookController {
    static Scanner scanner = new Scanner(System.in);
    static BookService bookService = new BookService();
    static AuthorService authorService = new AuthorService();
    static CategoryService categoryService = new CategoryService();

    public static void publicBooksMenu() {
        boolean running = true;

        while (running) {
            printPublicBooksMenu();
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    showOnlyAvailableCopies();
                    break;
                case "2":
                    showBooksByCategory();
                    break;
                case "3":
                    searchBooksByKeyword();
                    break;
                case "4":
                    showTopBooks();
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Ogiltigt val, försök igen.");
            }
        }
    }
    public static void printPublicBooksMenu() {
        System.out.println("\n=== Utforska böcker ===");
        System.out.println("1. Visa tillgängliga böcker");
        System.out.println("2. Visa böcker per kategori");
        System.out.println("3. Sök efter bok");
        System.out.println("4. Visa topplistan");
        System.out.println("0. Tillbaka");
        System.out.print("Välj: ");
    }
    public static void showOnlyAvailableCopies() {
        List<BookDTO> books = bookService.getAvailableBookDTOs();

        if (books.isEmpty()) {
            System.out.println("Inga böcker finns tillgängliga.");
            return;
        }

        System.out.println("\n=== Tillgängliga böcker ===");
        for (BookDTO book : books) {
            System.out.println(book);
        }
    }
    public static void showBooksByCategory() {
        try {
            List<Category> categories = categoryService.getAllCategories();

            if (categories.isEmpty()) {
                System.out.println("Inga kategorier hittades.");
                return;
            }

            System.out.println("\n=== Välj kategori ===");
            for (Category category : categories) {
                System.out.println(category.getId() + ". " + category.getName());
            }

            System.out.print("Ange kategori-id: ");
            int categoryId = Integer.parseInt(scanner.nextLine().trim());

            List<BookDTO> books = bookService.getBooksByCategory(categoryId);

            if (books.isEmpty()) {
                System.out.println("Inga böcker hittades i denna kategori.");
                return;
            }

            System.out.println("\n=== Böcker i vald kategori ===");
            for (BookDTO book : books) {
                System.out.println(book);
            }

        } catch (NumberFormatException e) {
            System.out.println("Du måste ange ett giltigt id.");
        }
    }
    public static void searchBooksByKeyword() {
        try {
            System.out.print("Sök efter boktitel eller författare: ");
            String keyword = scanner.nextLine().trim();

            List<BookDTO> books = bookService.searchBooks(keyword);

            if (books.isEmpty()) {
                System.out.println("Inga böcker hittades.");
                return;
            }

            System.out.println("\n=== Sökresultat ===");
            for (BookDTO book : books) {
                System.out.println(book);
            }

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
    public static void showTopBooks() {
        List<TopBookDTO> books = bookService.getTopBorrowedBooks();

        if (books.isEmpty()) {
            System.out.println("Ingen topplista tillgänglig.");
            return;
        }

        System.out.println("\n=== Top 5 mest lånade böcker ===");

        int rank = 1;
        for (TopBookDTO book : books) {
            System.out.println(rank + ". " + book);
            rank++;
        }
    }
    public static void manageBooksMenu() {
        boolean running = true;

        while (running) {
            printManageBooksMenu();
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    showAllBooks();
                    break;
                case "2":
                    addNewBook();
                    break;
                case "3":
                    editBook();
                    break;
                case "4":
                    deleteBook();
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Ogiltigt val, försök igen.");
            }
        }
    }
    public static void printManageBooksMenu() {
        System.out.println("\n=== Böcker ===");
        System.out.println("1. Visa alla böcker");
        System.out.println("2. Lägg till bok");
        System.out.println("3. Redigera bok");
        System.out.println("4. Ta bort bok");
        System.out.println("0. Tillbaka");
        System.out.print("Välj: ");
    }

    public static void showAllBooks() {
        List<BookDTO> books = bookService.getAllBooks();

        if (books.isEmpty()) {
            System.out.println("Inga böcker hittades.");
            return;
        }

        System.out.println("\n=== Alla böcker ===");
        for (BookDTO book : books) {
            System.out.println(book);
        }
    }

    public static void addNewBook() {
        try {
            System.out.println("\n=== Lägg till bok ===");

            List<Author> authors = chooseAuthors();

            System.out.print("Titel: ");
            String title = scanner.nextLine().trim();

            System.out.print("ISBN: ");
            String isbn = scanner.nextLine().trim();

            System.out.print("Utgivningsår: ");
            int yearPublished = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Antal exemplar: ");
            int availableCopies = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Sammanfattning: ");
            String summary = scanner.nextLine().trim();

            System.out.print("Språk: ");
            String language = scanner.nextLine().trim();

            System.out.print("Sidantal: ");
            int pageCount = Integer.parseInt(scanner.nextLine().trim());

            List<Category> categories = chooseCategories();

            bookService.addNewBook(
                    title,
                    isbn,
                    yearPublished,
                    availableCopies,
                    summary,
                    language,
                    pageCount,
                    authors,
                    categories
            );

            System.out.println("Bok tillagd!");

        } catch (NumberFormatException e) {
            System.out.println("Du måste ange siffror för år, exemplar och sidantal.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
    public static void editBook() {
        try {
            showAllBooks();

            System.out.print("\nAnge id på boken du vill redigera: ");
            int bookId = Integer.parseInt(scanner.nextLine().trim());

            Book book = bookService.getBookById(bookId);

            if (book == null) {
                System.out.println("Boken hittades inte.");
                return;
            }

            System.out.println("\nLämna tomt och tryck Enter för att behålla nuvarande värde.");

            System.out.print("Titel (" + book.getTitle() + "): ");
            String title = scanner.nextLine().trim();
            if (!title.isBlank()) {
                book.setTitle(title);
            }

            System.out.print("ISBN (" + book.getIsbn() + "): ");
            String isbn = scanner.nextLine().trim();
            if (!isbn.isBlank()) {
                book.setIsbn(isbn);
            }

            System.out.print("Utgivningsår (" + book.getYearPublished() + "): ");
            String yearInput = scanner.nextLine().trim();
            if (!yearInput.isBlank()) {
                book.setYearPublished(Integer.parseInt(yearInput));
            }

            System.out.print("Antal exemplar (" + book.getAvailableCopies() + "): ");
            String copiesInput = scanner.nextLine().trim();
            if (!copiesInput.isBlank()) {
                book.setAvailableCopies(Integer.parseInt(copiesInput));
            }

            System.out.print("Sammanfattning (" + book.getSummary() + "): ");
            String summary = scanner.nextLine().trim();
            if (!summary.isBlank()) {
                book.setSummary(summary);
            }

            System.out.print("Språk (" + book.getLanguage() + "): ");
            String language = scanner.nextLine().trim();
            if (!language.isBlank()) {
                book.setLanguage(language);
            }

            System.out.print("Sidantal (" + book.getPageCount() + "): ");
            String pageCountInput = scanner.nextLine().trim();
            if (!pageCountInput.isBlank()) {
                book.setPageCount(Integer.parseInt(pageCountInput));
            }

            bookService.updateBook(book);
            System.out.println("Boken uppdaterades.");

        } catch (NumberFormatException e) {
            System.out.println("Felaktig sifferinput.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
    public static void deleteBook() {
        try {
            showAllBooks();

            System.out.print("\nAnge id på boken du vill ta bort: ");
            int bookId = Integer.parseInt(scanner.nextLine().trim());

            Book book = bookService.getBookById(bookId);

            if (book == null) {
                System.out.println("Boken hittades inte.");
                return;
            }

            System.out.println("\nDu håller på att ta bort:");
            System.out.println("Titel: " + book.getTitle());
            System.out.println("ISBN: " + book.getIsbn());

            System.out.print("Är du säker? (j/n): ");
            String confirmation = scanner.nextLine().trim();

            if (!confirmation.equalsIgnoreCase("j")) {
                System.out.println("Borttagning avbröts.");
                return;
            }

            bookService.deleteBook(bookId);
            System.out.println("Boken togs bort.");

        } catch (NumberFormatException e) {
            System.out.println("Du måste ange ett giltigt id.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
    private static List<Author> chooseAuthors() {
        List<Author> allAuthors = authorService.getAllAuthors();

        if (allAuthors.isEmpty()) {
            throw new IllegalArgumentException("Det finns inga författare att välja.");
        }

        System.out.println("\n=== Välj författare ===");
        for (Author author : allAuthors) {
            System.out.println(author);
        }

        System.out.print("Ange författar-id (kommaseparerade, t.ex. 1,3): ");
        String input = scanner.nextLine().trim();

        List<Integer> ids = parseIds(input);

        List<Author> selectedAuthors = allAuthors.stream()
                .filter(author -> ids.contains(author.getId()))
                .toList();

        if (selectedAuthors.isEmpty()) {
            throw new IllegalArgumentException("Du måste välja minst en giltig författare.");
        }

        return selectedAuthors;
    }
    private static List<Category> chooseCategories() {
        List<Category> allCategories = categoryService.getAllCategories();

        if (allCategories.isEmpty()) {
            throw new IllegalArgumentException("Det finns inga kategorier att välja.");
        }

        System.out.println("\n=== Välj kategorier ===");
        for (Category category : allCategories) {
            System.out.println(category);
        }

        System.out.print("Ange kategori-id (kommaseparerade, t.ex. 2,4): ");
        String input = scanner.nextLine().trim();

        List<Integer> ids = parseIds(input);

        List<Category> selectedCategories = allCategories.stream()
                .filter(category -> ids.contains(category.getId()))
                .toList();

        if (selectedCategories.isEmpty()) {
            throw new IllegalArgumentException("Du måste välja minst en giltig kategori.");
        }

        return selectedCategories;
    }

    private static List<Integer> parseIds(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("Du måste ange minst ett id.");
        }

        try {
            return List.of(input.split(",")).stream()
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .map(Integer::parseInt)
                    .distinct()
                    .toList();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Id måste vara siffror, separerade med kommatecken.");
        }
    }
}
