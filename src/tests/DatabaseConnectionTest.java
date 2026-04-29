package tests;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Standalone smoke test for validating database connectivity and table access.
 */
public class DatabaseConnectionTest {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/dms_db";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_TABLE = "vehicle_maintenance_records";
    private static final String PASSWORD = "Ronn1995!!";

    /**
     * Verifies database connectivity and basic table access.
     *
     * @param args optional overrides for URL, user, password, and table name
     */
    public static void main(String[] args) {
        String url = readValue(args, 0, "DMS_DB_URL", DEFAULT_URL);
        String user = readValue(args, 1, "DMS_DB_USER", DEFAULT_USER);
        String password = readValue(args, 2, "DMS_DB_PASSWORD", PASSWORD);
        String tableName = readValue(args, 3, "DMS_DB_TABLE", DEFAULT_TABLE);

        System.out.println("Testing database connection...");
        System.out.println("URL: " + url);
        System.out.println("User: " + user);
        System.out.println("Table: " + tableName);

        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            DatabaseMetaData metaData = connection.getMetaData();
            System.out.println("Connected successfully.");
            System.out.println("Database: " + metaData.getDatabaseProductName() +
                    " " + metaData.getDatabaseProductVersion());

            try (PreparedStatement statement = connection.prepareStatement("SELECT 1");
                    ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    System.out.println("SELECT 1 result: " + resultSet.getInt(1));
                }
            }

            try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM " + tableName);
                    ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    System.out.println("Table check passed. Current row count: " + resultSet.getInt(1));
                }
            }

            System.out.println("Database connection test passed.");
        } catch (SQLException exception) {
            System.out.println("Database connection test failed.");
            System.out.println("SQL State: " + exception.getSQLState());
            System.out.println("Error Code: " + exception.getErrorCode());
            System.out.println("Message: " + exception.getMessage());
        }
    }

    /**
     * Resolves a configuration value from args, then environment variables, then
     * a default.
     *
     * @param args command-line arguments
     * @param index argument index to inspect
     * @param envKey environment variable name
     * @param defaultValue fallback value
     * @return the resolved configuration value
     */
    private static String readValue(String[] args, int index, String envKey, String defaultValue) {
        if (args.length > index && args[index] != null && !args[index].isBlank()) {
            return args[index];
        }

        String environmentValue = System.getenv(envKey);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }

        return defaultValue;
    }
}
