package library.repository;

import library.config.DatabaseConnection;
import library.model.Author;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class AuthorRepository {

    public List<Author> getAllAuthors() {
        List<Author> authors = new ArrayList<>();

        String sql = """
                SELECT id, first_name, last_name, nationality, birth_date
                FROM authors
                ORDER BY last_name, first_name
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                authors.add(mapRowToAuthor(rs));
            }

        } catch (SQLException e) {
            System.out.println("Fel vid hämtning av författare: " + e.getMessage());
        }

        return authors;
    }

    public Author findById(int id) {
        String sql = """
                SELECT id, first_name, last_name, nationality, birth_date
                FROM authors
                WHERE id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToAuthor(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Fel vid hämtning av författare: " + e.getMessage());
        }

        return null;
    }

    public void addNewAuthor(Author author) {
        String sql = """
                INSERT INTO authors (first_name, last_name, nationality, birth_date)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, author.getFirstName());
            stmt.setString(2, author.getLastName());
            stmt.setString(3, author.getNationality());
            stmt.setDate(4, Date.valueOf(author.getBirthdate()));

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Fel vid skapande av författare: " + e.getMessage());
        }
    }

    public void updateAuthor(Author author) {
        String sql = """
                UPDATE authors
                SET first_name = ?, last_name = ?, nationality = ?, birth_date = ?
                WHERE id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, author.getFirstName());
            stmt.setString(2, author.getLastName());
            stmt.setString(3, author.getNationality());
            stmt.setDate(4, Date.valueOf(author.getBirthdate()));
            stmt.setInt(5, author.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Fel vid uppdatering av författare: " + e.getMessage());
        }
    }

    private Author mapRowToAuthor(ResultSet rs) throws SQLException {
        return new Author(
                rs.getInt("id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("nationality"),
                rs.getDate("birth_date").toLocalDate()
        );
    }
}