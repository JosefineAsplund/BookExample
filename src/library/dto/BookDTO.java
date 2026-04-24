package library.dto;

import library.model.Book;
import library.model.Author;
import library.model.Category;

import java.util.stream.Collectors;

public class BookDTO {

    private int id;
    private String title;
    private int yearPublished;
    private int availableCopies;
    private String authors;
    private String categories;

    public BookDTO(int id, String title, int yearPublished, int availableCopies,
                   String authors, String categories) {
        this.id = id;
        this.title = title;
        this.yearPublished = yearPublished;
        this.availableCopies = availableCopies;
        this.authors = authors;
        this.categories = categories;
    }

    public static BookDTO from(Book book) {

        String authors = book.getAuthors().stream()
                .map(Author::getFullName)
                .collect(Collectors.joining(", "));

        String categories = book.getCategories().stream()
                .map(Category::getName)
                .collect(Collectors.joining(", "));

        return new BookDTO(
                book.getId(),
                book.getTitle(),
                book.getYearPublished(),
                book.getAvailableCopies(),
                authors,
                categories
        );
    }

    @Override
    public String toString() {
        return "[" + id + "] " + title +
                " | År: " + yearPublished +
                " | Tillgängliga: " + availableCopies +
                " | Författare: " + authors +
                " | Kategorier: " + categories;
    }
}