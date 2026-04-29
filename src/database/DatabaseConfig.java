package database;

/**
 * Resolves database configuration values from environment variables with local
 * defaults.
 */
public class DatabaseConfig {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/dms_db";
    private static final String DEFAULT_USER = "root";
    private static final String PASSWORD = "Ronn1995!!";
    private static final String DEFAULT_TABLE = "vehicle_maintenance_records";
    /**
     * Returns the configured JDBC URL.
     *
     * @return the JDBC URL from configuration or the default local value
     */
    public static String getUrl() {
        return readValue("DMS_DB_URL", DEFAULT_URL);
    }

    /**
     * Returns the configured database username.
     *
     * @return the database username from configuration or the default value
     */
    public static String getUser() {
        return readValue("DMS_DB_USER", DEFAULT_USER);
    }

    /**
     * Returns the configured database password.
     *
     * @return the database password from configuration or the default value
     */
    public static String getPassword() {
        return readValue("DMS_DB_PASSWORD", PASSWORD);
    }

    /**
     * Returns the configured maintenance table name.
     *
     * @return the table name from configuration or the default value
     */
    public static String getTableName() {
        return readValue("DMS_DB_TABLE", DEFAULT_TABLE);
    }

    private static String readValue(String envKey, String defaultValue) {
        String environmentValue = System.getenv(envKey);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }

        return defaultValue;
    }
}
