package library.repository;

import library.config.DatabaseConnection;
import library.model.Notification;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotificationRepository {

    public void createNotification(int memberId, int loanId, String type, String message) {
        String sql = """
                INSERT INTO notifications (member_id, loan_id, type, message, sent_date, is_read)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);
            stmt.setInt(2, loanId);
            stmt.setString(3, type);
            stmt.setString(4, message);
            stmt.setDate(5, Date.valueOf(java.time.LocalDate.now()));
            stmt.setBoolean(6, false);

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Fel vid skapande av notifikation: " + e.getMessage());
        }
    }

    public List<Notification> getNotificationsByMemberId(int memberId) {
        List<Notification> notifications = new ArrayList<>();

        String sql = """
                SELECT id, member_id, loan_id, type, message, sent_date, is_read
                FROM notifications
                WHERE member_id = ?
                ORDER BY sent_date DESC, id DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    notifications.add(mapRowToNotification(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Fel vid hämtning av notifikationer: " + e.getMessage());
        }

        return notifications;
    }

    public void markAllAsRead(int memberId) {
        String sql = """
                UPDATE notifications
                SET is_read = true
                WHERE member_id = ? AND is_read = false
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Fel vid uppdatering av notifikationer: " + e.getMessage());
        }
    }

    private Notification mapRowToNotification(ResultSet rs) throws SQLException {
        return new Notification(
                rs.getInt("id"),
                rs.getInt("member_id"),
                rs.getInt("loan_id"),
                rs.getString("type"),
                rs.getString("message"),
                rs.getDate("sent_date").toLocalDate(),
                rs.getBoolean("is_read")
        );
    }
}