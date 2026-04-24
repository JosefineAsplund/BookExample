package library.repository;

import library.config.DatabaseConnection;
import library.dto.TopBookDTO;
import library.model.Author;
import library.model.Book;
import library.model.BookLoanInfo;
import library.model.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookRepository {

    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();

        String sql = """
                SELECT
                    b.id,
                    b.title,
                    b.isbn,
                    b.year_published,
                    b.available_copies,
                    bd.summary,
                    bd.language,
                    bd.page_count
                FROM books b
                JOIN book_descriptions bd ON b.id = bd.book_id
                ORDER BY b.title;
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                books.add(mapToBook(rs, conn));
            }

        } catch (SQLException e) {
            System.out.println("Fel vid hämtning av böcker: " + e.getMessage());
        }

        return books;
    }
    public List<Book> getBooksByCategory(int categoryId) {
        List<Book> books = new ArrayList<>();

        String sql = """
            SELECT
                b.id,
                b.title,
                b.isbn,
                b.year_published,
                b.available_copies,
                bd.summary,
                bd.language,
                bd.page_count
            FROM books b
            JOIN book_descriptions bd ON b.id = bd.book_id
            JOIN book_categories bc ON b.id = bc.book_id
            WHERE bc.category_id = ?
            ORDER BY b.title
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, categoryId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    books.add(mapToBook(rs, conn));
                }
            }

        } catch (SQLException e) {
            System.out.println("Fel vid hämtning av böcker per kategori: " + e.getMessage());
        }

        return books;
    }
    public List<Book> searchBooks(String keyword) {
        List<Book> books = new ArrayList<>();

        String sql = """
            SELECT DISTINCT
                b.id,
                b.title,
                b.isbn,
                b.year_published,
                b.available_copies,
                bd.summary,
                bd.language,
                bd.page_count
            FROM books b
            JOIN book_descriptions bd ON b.id = bd.book_id
            LEFT JOIN book_authors ba ON b.id = ba.book_id
            LEFT JOIN authors a ON ba.author_id = a.id
            WHERE (b.title) LIKE (?)
               OR (a.first_name) LIKE (?)
               OR (a.last_name) LIKE (?)
               OR (CONCAT(a.first_name, ' ', a.last_name)) LIKE (?)
            ORDER BY b.title
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + keyword.trim() + "%";

            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            stmt.setString(4, searchPattern);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    books.add(mapToBook(rs, conn));
                }
            }

        } catch (SQLException e) {
            System.out.println("Fel vid sökning av böcker: " + e.getMessage());
        }

        return books;
    }
    public List<TopBookDTO> getTopBorrowedBooks() {
        List<TopBookDTO> books = new ArrayList<>();

        String sql = """
        SELECT b.title, COUNT(l.id) AS loan_count
        FROM loans l
        JOIN books b ON l.book_id = b.id
        GROUP BY b.id, b.title
        ORDER BY loan_count DESC
        LIMIT 5
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                books.add(new TopBookDTO(
                        rs.getString("title"),
                        rs.getInt("loan_count")
                ));
            }

        } catch (SQLException e) {
            System.out.println("Fel vid hämtning av topplista: " + e.getMessage());
        }

        return books;
    }
    private Book mapToBook(ResultSet rs, Connection conn) throws SQLException {
        int bookId = rs.getInt("id");

        return new Book(
                bookId,
                rs.getString("title"),
                rs.getString("isbn"),
                rs.getInt("year_published"),
                rs.getInt("available_copies"),
                rs.getString("summary"),
                rs.getString("language"),
                rs.getInt("page_count"),
                getAuthorsByBookId(conn, bookId),
                getCategoriesByBookId(conn, bookId)
        );
    }

    private List<Author> getAuthorsByBookId(Connection conn, int bookId) throws SQLException {
        List<Author> authors = new ArrayList<>();

        String sql = """
        SELECT
            a.id,
            a.first_name,
            a.last_name,
            a.nationality,
            a.birth_date
        FROM authors a
        JOIN book_authors ba ON a.id = ba.author_id
        WHERE ba.book_id = ?
        ORDER BY a.last_name, a.first_name
        """;


        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bookId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    authors.add(new Author(
                            rs.getInt("id"),
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getString("nationality"),
                            rs.getDate("birth_date").toLocalDate()
                    ));
                }
            }
        }

        return authors;
    }

    private List<Category> getCategoriesByBookId(Connection conn, int bookId) throws SQLException {
        List<Category> categories = new ArrayList<>();

        String sql = """
                SELECT
                    c.id,
                    c.name
                FROM categories c
                JOIN book_categories bc ON c.id = bc.category_id
                WHERE bc.book_id = ?
                ORDER BY c.name;
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bookId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    categories.add(new Category(
                            rs.getInt("id"),
                            rs.getString("name")
                    ));
                }
            }
        }

        return categories;
    }

    public Book findById(int id) {
        String sql = """
            SELECT
                b.id,
                b.title,
                b.isbn,
                b.year_published,
                b.available_copies,
                bd.summary,
                bd.language,
                bd.page_count
            FROM books b
            JOIN book_descriptions bd ON b.id = bd.book_id
            WHERE b.id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapToBook(rs, conn);
                }
            }

        } catch (SQLException e) {
            System.out.println("Fel vid hämtning av bok: " + e.getMessage());
        }

        return null;
    }

    public void addNewBook(Book book) {

        String insertBookSql = """
    INSERT INTO books (title, isbn, year_published, available_copies)
    VALUES (?, ?, ?, ?)
    """;

        String insertDescriptionSql = """
            INSERT INTO book_descriptions (book_id, summary, language, page_count)
            VALUES (?, ?, ?, ?)
            """;

        String insertBookAuthorSql = """
            INSERT INTO book_authors (book_id, author_id)
            VALUES (?, ?)
            """;

        String insertBookCategorySql = """
            INSERT INTO book_categories (book_id, category_id)
            VALUES (?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try (
                    PreparedStatement bookStmt = conn.prepareStatement(insertBookSql, Statement.RETURN_GENERATED_KEYS);
                    PreparedStatement descStmt = conn.prepareStatement(insertDescriptionSql);
                    PreparedStatement authorStmt = conn.prepareStatement(insertBookAuthorSql);
                    PreparedStatement categoryStmt = conn.prepareStatement(insertBookCategorySql)
            ) {

                bookStmt.setString(1, book.getTitle());
                bookStmt.setString(2, book.getIsbn());
                bookStmt.setInt(3, book.getYearPublished());
                bookStmt.setInt(4, book.getAvailableCopies());
                bookStmt.executeUpdate();
                int bookId;
                try (ResultSet rs = bookStmt.getGeneratedKeys()) {
                    if (!rs.next()) {
                        throw new SQLException("Kunde inte hämta book_id");
                    }
                    bookId = rs.getInt(1);
                }

                descStmt.setInt(1, bookId);
                descStmt.setString(2, book.getSummary());
                descStmt.setString(3, book.getLanguage());
                descStmt.setInt(4, book.getPageCount());
                descStmt.executeUpdate();

                for (Author author : book.getAuthors()) {
                    authorStmt.setInt(1, bookId);
                    authorStmt.setInt(2, author.getId());
                    authorStmt.addBatch();
                }
                authorStmt.executeBatch();

                for (Category category : book.getCategories()) {
                    categoryStmt.setInt(1, bookId);
                    categoryStmt.setInt(2, category.getId());
                    categoryStmt.addBatch();
                }
                categoryStmt.executeBatch();

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Fel vid skapande av bok: " + e.getMessage());
        }
    }

    public void updateBook(Book book) {
        String updateBookSql = """
            UPDATE books
            SET title = ?, isbn = ?, year_published = ?, available_copies = ?
            WHERE id = ?
            """;

        String updateDescriptionSql = """
            UPDATE book_descriptions
            SET summary = ?, language = ?, page_count = ?
            WHERE book_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement bookStmt = conn.prepareStatement(updateBookSql);
                 PreparedStatement descriptionStmt = conn.prepareStatement(updateDescriptionSql)) {

                bookStmt.setString(1, book.getTitle());
                bookStmt.setString(2, book.getIsbn());
                bookStmt.setInt(3, book.getYearPublished());
                bookStmt.setInt(4, book.getAvailableCopies());
                bookStmt.setInt(5, book.getId());
                bookStmt.executeUpdate();

                descriptionStmt.setString(1, book.getSummary());
                descriptionStmt.setString(2, book.getLanguage());
                descriptionStmt.setInt(3, book.getPageCount());
                descriptionStmt.setInt(4, book.getId());
                descriptionStmt.executeUpdate();

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Fel vid uppdatering av bok: " + e.getMessage());
        }
    }
    public void deleteBook(int bookId) {
        String deleteBookAuthorsSql = "DELETE FROM book_authors WHERE book_id = ?";
        String deleteBookCategoriesSql = "DELETE FROM book_categories WHERE book_id = ?";
        String deleteBookDescriptionsSql = "DELETE FROM book_descriptions WHERE book_id = ?";
        String deleteBookSql = "DELETE FROM books WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement deleteAuthorsStmt = conn.prepareStatement(deleteBookAuthorsSql);
                 PreparedStatement deleteCategoriesStmt = conn.prepareStatement(deleteBookCategoriesSql);
                 PreparedStatement deleteDescriptionsStmt = conn.prepareStatement(deleteBookDescriptionsSql);
                 PreparedStatement deleteBookStmt = conn.prepareStatement(deleteBookSql)) {

                deleteAuthorsStmt.setInt(1, bookId);
                deleteAuthorsStmt.executeUpdate();

                deleteCategoriesStmt.setInt(1, bookId);
                deleteCategoriesStmt.executeUpdate();

                deleteDescriptionsStmt.setInt(1, bookId);
                deleteDescriptionsStmt.executeUpdate();

                deleteBookStmt.setInt(1, bookId);
                int affectedRows = deleteBookStmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new SQLException("Ingen bok togs bort.");
                }

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Fel vid borttagning av bok: " + e.getMessage());
        }
    }

    public BookLoanInfo findBookByIsbn(String isbn) {
        String sql = """
            SELECT id, title, isbn, available_copies
            FROM books
            WHERE isbn = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, isbn);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new BookLoanInfo(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("isbn"),
                            rs.getInt("available_copies")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Fel vid hämtning av bok: " + e.getMessage());
        }

        return null;
    }

    public void decreaseAvailableCopies(int bookId) {
        String sql = """
            UPDATE books
            SET available_copies = available_copies - 1
            WHERE id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Fel vid uppdatering av antal exemplar: " + e.getMessage());
        }
    }
    public void increaseAvailableCopies(int bookId) {
        String sql = """
            UPDATE books
            SET available_copies = available_copies + 1
            WHERE id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Fel vid uppdatering av antal exemplar: " + e.getMessage());
        }
    }
}