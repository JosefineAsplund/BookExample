package library.service;

import library.dto.BookDTO;
import library.dto.TopBookDTO;
import library.model.Author;
import library.model.Book;
import library.model.Category;
import library.repository.BookRepository;

import java.util.List;
import java.util.stream.Collectors;

public class BookService {
    private BookRepository bookRepository = new BookRepository();

    public List<BookDTO> getAllBooks() {
        return bookRepository.getAllBooks().stream()
                .map(BookDTO::from)
                .toList();
    }

    public List<BookDTO> getAvailableBookDTOs() {
        return bookRepository.getAllBooks().stream()
                .filter(book -> book.getAvailableCopies() > 0)
                .map(book -> new BookDTO(
                        book.getId(),
                        book.getTitle(),
                        book.getYearPublished(),
                        book.getAvailableCopies(),
                        book.getAuthors().stream()
                                .map(Author::getFullName)
                                .collect(Collectors.joining(", ")),
                        book.getCategories().stream()
                                .map(Category::getName)
                                .collect(Collectors.joining(", "))
                ))
                .toList();
    }

    public Book getBookById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Ogiltigt bookId.");
        }

        return bookRepository.findById(id);
    }

    public void updateBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Boken saknas.");
        }

        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new IllegalArgumentException("Titel får inte vara tom.");
        }

        if (book.getIsbn() == null || book.getIsbn().isBlank()) {
            throw new IllegalArgumentException("ISBN får inte vara tom.");
        }

        if (book.getYearPublished() <= 0) {
            throw new IllegalArgumentException("Ogiltigt utgivningsår.");
        }

        if (book.getAvailableCopies() < 0) {
            throw new IllegalArgumentException("Antal exemplar kan inte vara negativt.");
        }

        if (book.getSummary() == null || book.getSummary().isBlank()) {
            throw new IllegalArgumentException("Sammanfattning får inte vara tom.");
        }

        if (book.getLanguage() == null || book.getLanguage().isBlank()) {
            throw new IllegalArgumentException("Språk får inte vara tomt.");
        }

        if (book.getPageCount() <= 0) {
            throw new IllegalArgumentException("Sidantal måste vara större än 0.");
        }

        bookRepository.updateBook(book);
    }
    public void addNewBook(String title,
                           String isbn,
                           int yearPublished,
                           int availableCopies,
                           String summary,
                           String language,
                           int pageCount,
                           List<Author> authors,
                           List<Category> categories) {

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Titel får inte vara tom.");
        }
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN får inte vara tom.");
        }

        if (yearPublished <= 0) {
            throw new IllegalArgumentException("Ogiltigt utgivningsår.");
        }

        if (availableCopies < 0) {
            throw new IllegalArgumentException("Antal exemplar kan inte vara negativt.");
        }

        if (summary == null || summary.isBlank()) {
            throw new IllegalArgumentException("Sammanfattning får inte vara tom.");
        }

        if (language == null || language.isBlank()) {
            throw new IllegalArgumentException("Språk får inte vara tomt.");
        }

        if (pageCount <= 0) {
            throw new IllegalArgumentException("Sidantal måste vara större än 0.");
        }

        if (authors == null || authors.isEmpty()) {
            throw new IllegalArgumentException("Minst en författare måste anges.");
        }

        if (categories == null || categories.isEmpty()) {
            throw new IllegalArgumentException("Minst en kategori måste anges.");
        }

        Book book = new Book(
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

        bookRepository.addNewBook(book);
    }

    public void deleteBook(int bookId) {
        if (bookId <= 0) {
            throw new IllegalArgumentException("Ogiltigt bookId.");
        }

        Book existingBook = bookRepository.findById(bookId);

        if (existingBook == null) {
            throw new IllegalArgumentException("Boken finns inte.");
        }

        bookRepository.deleteBook(bookId);
    }
    public List<BookDTO> getBooksByCategory(int categoryId) {
        if (categoryId <= 0) {
            throw new IllegalArgumentException("Ogiltigt kategori-id.");
        }

        return bookRepository.getBooksByCategory(categoryId).stream()
                .map(BookDTO::from)
                .toList();
    }
    public List<BookDTO> searchBooks(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Sökord får inte vara tomt.");
        }

        return bookRepository.searchBooks(keyword).stream()
                .map(BookDTO::from)
                .toList();
    }
    public List<TopBookDTO> getTopBorrowedBooks() {
        return bookRepository.getTopBorrowedBooks();
    }
}