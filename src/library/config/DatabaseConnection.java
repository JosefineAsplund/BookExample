package library.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {


    private static final String URL = "jdbc:mysql://localhost:3306/bibliotek";
    private static final String USER = "root";
    private static final String PASSWORD = "MichelleSQL";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("Anslutning lyckades! " + conn.getMetaData().getDatabaseProductName());
        } catch (SQLException e) {
            System.err.println("Anslutning misslyckades: " + e.getMessage());
        }
    }
}