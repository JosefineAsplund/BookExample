package library.repository;

import library.config.DatabaseConnection;
import library.dto.AdminFineDTO;
import library.model.Fine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FineRepository {

    public List<Fine> getFinesByMemberId(int memberId) {
        List<Fine> fines = new ArrayList<>();

        String sql = """
            SELECT
                f.id,
                f.loan_id,
                f.amount,
                f.issued_date,
                f.paid_date,
                f.status
            FROM fines f
            JOIN loans l ON f.loan_id = l.id
            WHERE l.member_id = ?
            ORDER BY f.issued_date DESC, f.id DESC
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    fines.add(mapRowToFine(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Fel vid hämtning av böter: " + e.getMessage());
        }

        return fines;
    }

    private Fine mapRowToFine(ResultSet rs) throws SQLException {
        return new Fine(
                rs.getInt("id"),
                rs.getInt("loan_id"),
                rs.getDouble("amount"),
                rs.getDate("issued_date").toLocalDate(),
                rs.getDate("paid_date") != null ? rs.getDate("paid_date").toLocalDate() : null,
                rs.getString("status")
        );
    }

    public boolean hasPendingFinesByMemberId(int memberId) {
        String sql = """
                SELECT COUNT(*)
                FROM fines f
                JOIN loans l ON f.loan_id = l.id
                WHERE l.member_id = ? AND LOWER(f.status) = 'pending'
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            System.out.println("Fel vid kontroll av böter: " + e.getMessage());
        }

        return false;
    }

    public List<AdminFineDTO> getAllFines() {
        List<AdminFineDTO> fines = new ArrayList<>();

        String sql = """
            SELECT
                f.id,
                f.loan_id,
                f.amount,
                f.issued_date,
                f.paid_date,
                f.status,
                CONCAT(m.first_name, ' ', m.last_name) AS member_name
            FROM fines f
            JOIN loans l ON f.loan_id = l.id
            JOIN members m ON l.member_id = m.id
            ORDER BY f.issued_date DESC, f.id DESC
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                fines.add(new AdminFineDTO(
                        rs.getInt("id"),
                        rs.getString("member_name"),
                        rs.getInt("loan_id"),
                        rs.getDouble("amount"),
                        rs.getDate("issued_date").toLocalDate(),
                        rs.getDate("paid_date") != null ? rs.getDate("paid_date").toLocalDate() : null,
                        rs.getString("status")
                ));
            }

        } catch (SQLException e) {
            System.out.println("Fel vid hämtning av alla böter: " + e.getMessage());
        }

        return fines;
    }
}