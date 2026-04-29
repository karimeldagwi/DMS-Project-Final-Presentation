package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Creates JDBC connections using the configured database settings.
 */
public class DatabaseConnection {
    /**
     * Opens a new JDBC connection using the configured database URL,
     * username, and password.
     *
     * @return an open database connection
     * @throws SQLException if the JDBC driver cannot establish the connection
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUser(),
                DatabaseConfig.getPassword());
    }
}
