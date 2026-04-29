package repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

import database.DatabaseConfig;
import database.DatabaseConnection;
import models.VehicleMaintenanceRecord;

/**
 * Data access object for CRUD and query operations against the maintenance
 * records table.
 */
public class VehicleMaintenanceDao {
    private final String tableName;

    /**
     * Creates a DAO that uses the configured default table name.
     */
    public VehicleMaintenanceDao() {
        this.tableName = DatabaseConfig.getTableName();
    }

    /**
     * Creates a DAO for an explicit table name.
     *
     * @param tableName table to query and update
     */
    public VehicleMaintenanceDao(String tableName) {
        this.tableName = tableName;
    }

    /**
     * Loads all maintenance records ordered by record ID.
     *
     * @return all records from the backing table
     * @throws RuntimeException if the records cannot be read from the database
     */
    public ArrayList<VehicleMaintenanceRecord> getAllRecords() {
        String sql = "SELECT record_id, vehicle_model, license_plate, service_type, service_date, mileage, " +
                "service_cost, service_center, next_service_due, notes FROM " + this.tableName +
                " ORDER BY record_id";
        ArrayList<VehicleMaintenanceRecord> records = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                records.add(mapRecord(resultSet));
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to load records from the database.", exception);
        }

        return records;
    }

    /**
     * Inserts a new maintenance record.
     *
     * @param record record to persist
     * @return {@code true} when one row is inserted; otherwise {@code false}
     * @throws RuntimeException if the insert fails
     */
    public boolean addRecord(VehicleMaintenanceRecord record) {
        String sql = "INSERT INTO " + this.tableName + " " +
                "(record_id, vehicle_model, license_plate, service_type, service_date, mileage, service_cost, " +
                "service_center, next_service_due, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bindRecord(statement, record);
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to insert record into the database.", exception);
        }
    }

    /**
     * Updates an existing maintenance record.
     *
     * @param record updated record values
     * @return {@code true} when one row is updated; otherwise {@code false}
     * @throws RuntimeException if the update fails
     */
    public boolean updateRecord(VehicleMaintenanceRecord record) {
        String sql = "UPDATE " + this.tableName + " SET " +
                "vehicle_model = ?, license_plate = ?, service_type = ?, service_date = ?, mileage = ?, " +
                "service_cost = ?, service_center = ?, next_service_due = ?, notes = ? WHERE record_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, record.getVehicleModel());
            statement.setString(2, record.getLicensePlate());
            statement.setString(3, record.getServiceType());
            statement.setDate(4, Date.valueOf(record.getServiceDate()));
            statement.setInt(5, record.getMileage());
            statement.setDouble(6, record.getServiceCost());
            statement.setString(7, record.getServiceCenter());
            statement.setDate(8, Date.valueOf(record.getNextServiceDue()));
            statement.setString(9, record.getNotes());
            statement.setInt(10, record.getRecordId());
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to update record in the database.", exception);
        }
    }

    /**
     * Deletes a maintenance record by ID.
     *
     * @param recordId record ID to delete
     * @return {@code true} when one row is deleted; otherwise {@code false}
     * @throws RuntimeException if the delete fails
     */
    public boolean deleteRecordById(int recordId) {
        String sql = "DELETE FROM " + this.tableName + " WHERE record_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, recordId);
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to delete record from the database.", exception);
        }
    }

    /**
     * Checks whether a record ID already exists.
     *
     * @param recordId record ID to look up
     * @return {@code true} when the record exists; otherwise {@code false}
     * @throws RuntimeException if the lookup fails
     */
    public boolean recordExists(int recordId) {
        String sql = "SELECT 1 FROM " + this.tableName + " WHERE record_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, recordId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to check record existence in the database.", exception);
        }
    }

    /**
     * Searches records by vehicle model, license plate, or service type text.
     *
     * @param searchText text fragment to match
     * @return matching records ordered by record ID
     * @throws RuntimeException if the search fails
     */
    public ArrayList<VehicleMaintenanceRecord> searchRecords(String searchText) {
        String sql = "SELECT record_id, vehicle_model, license_plate, service_type, service_date, mileage, " +
                "service_cost, service_center, next_service_due, notes FROM " + this.tableName +
                " WHERE LOWER(vehicle_model) LIKE ? OR LOWER(license_plate) LIKE ? OR LOWER(service_type) LIKE ? " +
                "ORDER BY record_id";
        ArrayList<VehicleMaintenanceRecord> records = new ArrayList<>();
        String normalizedSearchText = "%" + searchText.trim().toLowerCase() + "%";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, normalizedSearchText);
            statement.setString(2, normalizedSearchText);
            statement.setString(3, normalizedSearchText);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    records.add(mapRecord(resultSet));
                }
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to search records in the database.", exception);
        }

        return records;
    }

    /**
     * Filters records using optional date, vehicle model, and service type
     * criteria.
     *
     * @param startDate lower bound for service date, or {@code null}
     * @param endDate upper bound for service date, or {@code null}
     * @param vehicleFilter vehicle model text filter
     * @param serviceTypeFilter service type text filter
     * @return records matching the supplied filters
     * @throws RuntimeException if the filter query fails
     */
    public ArrayList<VehicleMaintenanceRecord> filterRecords(
            LocalDate startDate,
            LocalDate endDate,
            String vehicleFilter,
            String serviceTypeFilter) {
        String sql = "SELECT record_id, vehicle_model, license_plate, service_type, service_date, mileage, " +
                "service_cost, service_center, next_service_due, notes FROM " + this.tableName +
                " WHERE (? IS NULL OR service_date >= ?) AND (? IS NULL OR service_date <= ?) " +
                "AND (? = '' OR LOWER(vehicle_model) LIKE ?) " +
                "AND (? = '' OR LOWER(service_type) LIKE ?) " +
                "ORDER BY record_id";
        ArrayList<VehicleMaintenanceRecord> records = new ArrayList<>();
        String normalizedVehicleFilter = vehicleFilter == null ? "" : vehicleFilter.trim().toLowerCase();
        String normalizedServiceTypeFilter = serviceTypeFilter == null ? "" : serviceTypeFilter.trim().toLowerCase();

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bindNullableDate(statement, 1, startDate);
            bindNullableDate(statement, 2, startDate);
            bindNullableDate(statement, 3, endDate);
            bindNullableDate(statement, 4, endDate);
            statement.setString(5, normalizedVehicleFilter);
            statement.setString(6, "%" + normalizedVehicleFilter + "%");
            statement.setString(7, normalizedServiceTypeFilter);
            statement.setString(8, "%" + normalizedServiceTypeFilter + "%");

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    records.add(mapRecord(resultSet));
                }
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to filter records in the database.", exception);
        }

        return records;
    }

    private VehicleMaintenanceRecord mapRecord(ResultSet resultSet) throws SQLException {
        return new VehicleMaintenanceRecord(
                resultSet.getInt("record_id"),
                resultSet.getString("vehicle_model"),
                resultSet.getString("license_plate"),
                resultSet.getString("service_type"),
                resultSet.getDate("service_date").toLocalDate(),
                resultSet.getInt("mileage"),
                resultSet.getDouble("service_cost"),
                resultSet.getString("service_center"),
                resultSet.getDate("next_service_due").toLocalDate(),
                resultSet.getString("notes"));
    }

    private void bindRecord(PreparedStatement statement, VehicleMaintenanceRecord record) throws SQLException {
        statement.setInt(1, record.getRecordId());
        statement.setString(2, record.getVehicleModel());
        statement.setString(3, record.getLicensePlate());
        statement.setString(4, record.getServiceType());
        statement.setDate(5, Date.valueOf(record.getServiceDate()));
        statement.setInt(6, record.getMileage());
        statement.setDouble(7, record.getServiceCost());
        statement.setString(8, record.getServiceCenter());
        statement.setDate(9, Date.valueOf(record.getNextServiceDue()));
        statement.setString(10, record.getNotes());
    }

    private void bindNullableDate(PreparedStatement statement, int parameterIndex, LocalDate date) throws SQLException {
        if (date == null) {
            statement.setDate(parameterIndex, null);
            return;
        }

        statement.setDate(parameterIndex, Date.valueOf(date));
    }
}
