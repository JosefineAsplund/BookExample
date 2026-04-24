package library.repository;

import library.config.DatabaseConnection;
import library.model.Member;
import library.model.MembershipType;
import library.model.MembershipStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MemberRepository {

    public List<Member> getAllMembers() {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT * FROM members";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Member member = new Member(
                        rs.getInt("id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getDate("membership_date").toLocalDate(),
                        MembershipType.valueOf(rs.getString("membership_type").toUpperCase()),
                        MembershipStatus.valueOf(rs.getString("status").toUpperCase())
                );
                members.add(member);
            }

        } catch (SQLException e) {
            System.out.println("Fel vid hämtning av låntagare: " + e.getMessage());
            e.printStackTrace();
        }

        return members;
    }

    public Member findById(int memberId) {
        String sql = "SELECT * FROM members WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Member(
                            rs.getInt("id"),
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getString("email"),
                            rs.getString("password"),
                            rs.getDate("membership_date").toLocalDate(),
                            MembershipType.valueOf(rs.getString("membership_type").toUpperCase()),
                            MembershipStatus.valueOf(rs.getString("status").toUpperCase())
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Fel vid hämtning av medlem: " + e.getMessage());
        }

        return null;
    }

    public Member findByEmailAndPassword(String email, String password) {
        String sql = """
            SELECT *
            FROM members
            WHERE email = ? AND password = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Member(
                            rs.getInt("id"),
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getString("email"),
                            rs.getString("password"),
                            rs.getDate("membership_date").toLocalDate(),
                            MembershipType.valueOf(rs.getString("membership_type").toUpperCase()),
                            MembershipStatus.valueOf(rs.getString("status").toUpperCase())
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Fel vid login: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    public List<Member> searchMember(String keyword) {
        List<Member> members = new ArrayList<>();

        String sql = """
            SELECT *
            FROM members
            WHERE first_name LIKE CONCAT('%', ?, '%')
               OR last_name LIKE CONCAT('%', ?, '%')
               OR email LIKE CONCAT('%', ?, '%')
            ORDER BY last_name LIKE CONCAT(?, '%') DESC,
                     last_name;
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            keyword = keyword.trim();

            stmt.setString(1, keyword);
            stmt.setString(2, keyword);
            stmt.setString(3, keyword);
            stmt.setString(4, keyword);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {

                Member member = new Member(
                        rs.getInt("id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getDate("membership_date").toLocalDate(),
                        MembershipType.valueOf(rs.getString("membership_type").toUpperCase()),
                        MembershipStatus.valueOf(rs.getString("status").toUpperCase())
                );
                members.add(member);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return members;
    }
    public void updateMemberStatus(int memberId, MembershipStatus status) {
        String sql = "UPDATE members SET status = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status.name().toLowerCase());
            stmt.setInt(2, memberId);

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Fel vid uppdatering av status: " + e.getMessage());
        }
    }
    public void addMember(Member member) {
        String sql = """
            INSERT INTO members (first_name, last_name, email, password, membership_date, membership_type, status)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, member.getFirstName());
            stmt.setString(2, member.getLastName());
            stmt.setString(3, member.getEmail());
            stmt.setString(4, member.getPassword());
            stmt.setDate(5, Date.valueOf(member.getMembershipDate()));
            stmt.setString(6, member.getMembershipType().name().toLowerCase());
            stmt.setString(7, member.getStatus().name().toLowerCase());

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateMembershipType(int memberId, MembershipType membershipType) {
        String sql = "UPDATE members SET membership_type = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, membershipType.name().toLowerCase());
            stmt.setInt(2, memberId);

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Fel vid uppdatering av medlemskap: " + e.getMessage());
        }
    }

    public void updateName(int memberId, String firstName, String lastName) {
        String sql = "UPDATE members SET first_name = ?, last_name = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setInt(3, memberId);

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Fel vid uppdatering av namn: " + e.getMessage());
        }
    }

    public void deactivateProfile(int memberId) {
        String sql = "UPDATE members SET status = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, MembershipStatus.EXPIRED.name().toLowerCase());
            stmt.setInt(2, memberId);

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Fel vid inaktivering av profil: " + e.getMessage());
        }
    }

    public void deleteMember(int memberId) {
        String deleteNotificationsSql = """
            DELETE FROM notifications
            WHERE member_id = ? OR loan_id IN (
                SELECT id FROM loans WHERE member_id = ?
            )
            """;

        String deleteFinesSql = """
            DELETE FROM fines
            WHERE loan_id IN (
                SELECT id FROM loans WHERE member_id = ?
            )
            """;

        String deleteLoansSql = "DELETE FROM loans WHERE member_id = ?";
        String deleteMemberSql = "DELETE FROM members WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement notificationStmt = conn.prepareStatement(deleteNotificationsSql);
                 PreparedStatement fineStmt = conn.prepareStatement(deleteFinesSql);
                 PreparedStatement loanStmt = conn.prepareStatement(deleteLoansSql);
                 PreparedStatement memberStmt = conn.prepareStatement(deleteMemberSql)) {

                // 1. notifications
                notificationStmt.setInt(1, memberId);
                notificationStmt.setInt(2, memberId);
                notificationStmt.executeUpdate();

                // 2. fines
                fineStmt.setInt(1, memberId);
                fineStmt.executeUpdate();

                // 3. loans
                loanStmt.setInt(1, memberId);
                loanStmt.executeUpdate();

                // 4. member
                memberStmt.setInt(1, memberId);
                int affectedRows = memberStmt.executeUpdate();

                if (affectedRows == 0) {
                    throw new SQLException("Ingen medlem hittades att ta bort.");
                }

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw new RuntimeException("Fel vid borttagning av medlem: " + e.getMessage(), e);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Fel vid borttagning av medlem: " + e.getMessage(), e);
        }
    }
}