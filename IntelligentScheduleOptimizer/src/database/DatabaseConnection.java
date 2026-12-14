package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// The ONLY place where database settings are written.
public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/intelligent_schedule_optimizer"
            + "?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "admin@123";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Connector/J jar is not on the classpath.");
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
