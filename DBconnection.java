import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBconnection {
    // Upgraded with your actual MySQL database properties and handshake configurations
    private static final String URL = "jdbc:mysql://localhost:3306/AIbot?allowPublicKeyRetrieval=true&useSSL=false";
    private static final String USER = "root";
    private static final String PASSWORD = "dua123";

    public static Connection getConnection() {
        try {
            // Fixed for mysql-connector-java-5.1.15 compatibility by removing .cj
            Class.forName("com.mysql.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL Driver not found on your classpath!");
            return null;
        } catch (SQLException e) {
            System.err.println("Database endpoint validation failed: " + e.getMessage());
            return null;
        }
    }
}