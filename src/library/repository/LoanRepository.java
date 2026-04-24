package library.repository;

import library.config.DatabaseConnection;
import library.dto.AdminLoanDTO;
import library.dto.LoanDTO;
import library.model.Loan;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LoanRepository {

    public void createLoan(int memberId, int bookId, LocalDate loanDate, LocalDate dueDate) {
        String sql = """
            INSERT INTO loans (book_id, member_id, loan_date, due_date)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);
            stmt.setInt(2, memberId);
            stmt.setDate(3, Date.valueOf(loanDate));
            stmt.setDate(4, Date.valueOf(dueDate));

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Fel vid skapande av lån: " + e.getMessage());
        }
    }

    public int countActiveLoansByMemberId(int memberId) {
        String sql = """
            SELECT COUNT(*)
            FROM loans
            WHERE member_id = ? AND return_date IS NULL
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Fel vid räkning av aktiva lån: " + e.getMessage());
        }

        return 0;
    }

    public void registerReturn(int loanId, LocalDate returnDate) {
        String sql = """
            UPDATE loans
            SET return_date = ?
            WHERE id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(returnDate));
            stmt.setInt(2, loanId);

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Fel vid registrering av retur: " + e.getMessage());
        }
    }

    public void updateDueDate(int loanId, LocalDate newDueDate) {
        String sql = """
            UPDATE loans
            SET due_date = ?
            WHERE id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(newDueDate));
            stmt.setInt(2, loanId);

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Fel vid förlängning av lån: " + e.getMessage());
        }
    }

    public Loan findActiveLoanByMemberAndBook(int memberId, int bookId) {
        String sql = """
            SELECT id, book_id, member_id, loan_date, due_date, return_date
            FROM loans
            WHERE member_id = ? AND book_id = ? AND return_date IS NULL
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);
            stmt.setInt(2, bookId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Loan(
                            rs.getInt("id"),
                            rs.getInt("book_id"),
                            rs.getInt("member_id"),
                            rs.getDate("loan_date").toLocalDate(),
                            rs.getDate("due_date").toLocalDate(),
                            null
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Fel vid hämtning av aktivt lån: " + e.getMessage());
        }

        return null;
    }

    public List<LoanDTO> getActiveLoansByMemberId(int memberId) {
        List<LoanDTO> loans = new ArrayList<>();

        String sql = """
            SELECT
                l.id AS loan_id,
                b.title,
                b.isbn,
                l.loan_date,
                l.due_date
            FROM loans l
            JOIN books b ON l.book_id = b.id
            WHERE l.member_id = ? AND l.return_date IS NULL
            ORDER BY l.due_date
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    loans.add(new LoanDTO(
                            rs.getInt("loan_id"),
                            rs.getString("title"),
                            rs.getString("isbn"),
                            rs.getDate("loan_date").toLocalDate(),
                            rs.getDate("due_date").toLocalDate(),
                            null
                    ));
                }
            }

        } catch (SQLException e) {
            System.out.println("Fel vid hämtning av aktiva lån: " + e.getMessage());
        }

        return loans;
    }
    public List<LoanDTO> getLoanHistoryByMemberId(int memberId) {
        List<LoanDTO> loans = new ArrayList<>();

        String sql = """
            SELECT
                l.id AS loan_id,
                b.title,
                b.isbn,
                l.loan_date,
                l.due_date,
                l.return_date
            FROM loans l
            JOIN books b ON l.book_id = b.id
            WHERE l.member_id = ? AND l.return_date IS NOT NULL
            ORDER BY l.return_date DESC
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    loans.add(new LoanDTO(
                            rs.getInt("loan_id"),
                            rs.getString("title"),
                            rs.getString("isbn"),
                            rs.getDate("loan_date").toLocalDate(),
                            rs.getDate("due_date").toLocalDate(),
                            rs.getDate("return_date").toLocalDate()
                    ));
                }
            }

        } catch (SQLException e) {
            System.out.println("Fel vid hämtning av lånehistorik: " + e.getMessage());
        }

        return loans;
    }
    public Loan findLoanById(int loanId) {
        String sql = """
            SELECT id, book_id, member_id, loan_date, due_date, return_date
            FROM loans
            WHERE id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, loanId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Loan(
                            rs.getInt("id"),
                            rs.getInt("book_id"),
                            rs.getInt("member_id"),
                            rs.getDate("loan_date").toLocalDate(),
                            rs.getDate("due_date").toLocalDate(),
                            rs.getDate("return_date") != null
                                    ? rs.getDate("return_date").toLocalDate()
                                    : null
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Fel vid hämtning av lån: " + e.getMessage());
        }

        return null;
    }
    public List<AdminLoanDTO> getAllActiveLoans() {
        List<AdminLoanDTO> loans = new ArrayList<>();

        String sql = """
            SELECT
                l.id AS loan_id,
                CONCAT(m.first_name, ' ', m.last_name) AS member_name,
                b.title,
                b.isbn,
                l.loan_date,
                l.due_date
            FROM loans l
            JOIN members m ON l.member_id = m.id
            JOIN books b ON l.book_id = b.id
            WHERE l.return_date IS NULL
            ORDER BY l.due_date
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                loans.add(new AdminLoanDTO(
                        rs.getInt("loan_id"),
                        rs.getString("member_name"),
                        rs.getString("title"),
                        rs.getString("isbn"),
                        rs.getDate("loan_date").toLocalDate(),
                        rs.getDate("due_date").toLocalDate()
                ));
            }

        } catch (SQLException e) {
            System.out.println("Fel vid hämtning av alla aktiva lån: " + e.getMessage());
        }

        return loans;
    }
}