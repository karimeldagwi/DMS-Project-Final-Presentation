package tests;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;

import database.DatabaseConnection;
import models.VehicleMaintenanceRecord;
import repository.VehicleMaintenanceDao;
import repository.VehicleMaintenanceRepository;

/**
 * Integration tests that exercise repository and DAO behavior against a test
 * database table.
 */
public class DatabaseIntegrationTests {
    private static final String TEST_TABLE = "vehicle_maintenance_records_test";

    /**
     * Runs all database integration tests.
     */
    public static void runAll() {
        System.out.println("[DatabaseIntegrationTests]");
        ensureTestTable();
        testInsertAndFetchAll();
        testRejectDuplicateId();
        testUpdateRecord();
        testDeleteRecord();
        testSearchRecords();
        testFilterRecords();
        clearTestTable();
        System.out.println();
    }

    private static void testInsertAndFetchAll() {
        clearTestTable();
        VehicleMaintenanceDao dao = new VehicleMaintenanceDao(TEST_TABLE);

        dao.addRecord(createRecord(9001, "Civic", "ABC123", "OilChange", LocalDate.of(2026, 4, 1), 100.0));
        ArrayList<VehicleMaintenanceRecord> records = dao.getAllRecords();

        TestSupport.assertTrue(
                "DB insert and fetch all",
                records.size() == 1 &&
                        records.get(0).getRecordId() == 9001 &&
                        records.get(0).getVehicleModel().equals("Civic"));
    }

    private static void testRejectDuplicateId() {
        clearTestTable();
        VehicleMaintenanceRepository repository = new VehicleMaintenanceRepository(new VehicleMaintenanceDao(TEST_TABLE));

        boolean firstAdd = repository.addRecord(
                createRecord(9002, "Camry", "BCD234", "BrakeService", LocalDate.of(2026, 4, 2), 250.0));
        boolean duplicateAdd = repository.addRecord(
                createRecord(9002, "Corolla", "CDE345", "TireRotation", LocalDate.of(2026, 4, 3), 75.0));

        TestSupport.assertTrue(
                "DB reject duplicate record id",
                firstAdd &&
                        !duplicateAdd &&
                        repository.getRecords().size() == 1);
    }

    private static void testUpdateRecord() {
        clearTestTable();
        VehicleMaintenanceDao dao = new VehicleMaintenanceDao(TEST_TABLE);
        VehicleMaintenanceRepository repository = new VehicleMaintenanceRepository(dao);

        repository.addRecord(createRecord(9003, "Accord", "DEF456", "OilChange", LocalDate.of(2026, 4, 4), 90.0));
        boolean updated = repository.updateRecord(
                createRecord(9003, "Accord", "DEF456", "Transmission", LocalDate.of(2026, 4, 5), 450.0));

        ArrayList<VehicleMaintenanceRecord> records = dao.getAllRecords();
        TestSupport.assertTrue(
                "DB update record",
                updated &&
                        records.size() == 1 &&
                        records.get(0).getServiceType().equals("Transmission") &&
                        records.get(0).getServiceCost() == 450.0);
    }

    private static void testDeleteRecord() {
        clearTestTable();
        VehicleMaintenanceRepository repository = new VehicleMaintenanceRepository(new VehicleMaintenanceDao(TEST_TABLE));

        repository.addRecord(
                createRecord(9004, "Model3", "EFG567", "BatteryCheck", LocalDate.of(2026, 4, 6), 150.0));
        boolean deleted = repository.deleteRecordById(9004);

        TestSupport.assertTrue(
                "DB delete record",
                deleted && repository.getRecords().isEmpty());
    }

    private static void testSearchRecords() {
        clearTestTable();
        VehicleMaintenanceDao dao = new VehicleMaintenanceDao(TEST_TABLE);

        dao.addRecord(createRecord(9005, "Civic", "FGH678", "OilChange", LocalDate.of(2026, 4, 7), 110.0));
        dao.addRecord(createRecord(9006, "Corolla", "XYZ123", "TireRotation", LocalDate.of(2026, 4, 8), 80.0));

        ArrayList<VehicleMaintenanceRecord> byVehicle = dao.searchRecords("civ");
        ArrayList<VehicleMaintenanceRecord> byPlate = dao.searchRecords("xyz");
        ArrayList<VehicleMaintenanceRecord> byService = dao.searchRecords("rotation");

        TestSupport.assertTrue(
                "DB search records",
                byVehicle.size() == 1 &&
                        byVehicle.get(0).getRecordId() == 9005 &&
                        byPlate.size() == 1 &&
                        byPlate.get(0).getRecordId() == 9006 &&
                        byService.size() == 1 &&
                        byService.get(0).getRecordId() == 9006);
    }

    private static void testFilterRecords() {
        clearTestTable();
        VehicleMaintenanceDao dao = new VehicleMaintenanceDao(TEST_TABLE);

        dao.addRecord(createRecord(9007, "Civic", "GHI789", "OilChange", LocalDate.of(2026, 4, 1), 95.0));
        dao.addRecord(createRecord(9008, "Civic", "HIJ890", "BrakeService", LocalDate.of(2026, 4, 15), 210.0));
        dao.addRecord(createRecord(9009, "Camry", "IJK901", "OilChange", LocalDate.of(2026, 5, 1), 105.0));

        ArrayList<VehicleMaintenanceRecord> filtered = dao.filterRecords(
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30),
                "civic",
                "brake");

        TestSupport.assertTrue(
                "DB filter records",
                filtered.size() == 1 &&
                        filtered.get(0).getRecordId() == 9008);
    }

    private static VehicleMaintenanceRecord createRecord(
            int id,
            String vehicleModel,
            String licensePlate,
            String serviceType,
            LocalDate serviceDate,
            double cost) {
        return new VehicleMaintenanceRecord(
                id,
                vehicleModel,
                licensePlate,
                serviceType,
                serviceDate,
                12000 + id,
                cost,
                "AutoHub",
                serviceDate.plusMonths(1),
                "IntegrationTest");
    }

    private static void ensureTestTable() {
        String createTableSql = "CREATE TABLE IF NOT EXISTS " + TEST_TABLE + " (" +
                "record_id INT PRIMARY KEY, " +
                "vehicle_model VARCHAR(100) NOT NULL, " +
                "license_plate VARCHAR(20) NOT NULL, " +
                "service_type VARCHAR(100) NOT NULL, " +
                "service_date DATE NOT NULL, " +
                "mileage INT NOT NULL, " +
                "service_cost DECIMAL(10,2) NOT NULL, " +
                "service_center VARCHAR(100) NOT NULL, " +
                "next_service_due DATE NOT NULL, " +
                "notes TEXT)";

        try (Connection connection = DatabaseConnection.getConnection();
                Statement statement = connection.createStatement()) {
            statement.execute(createTableSql);
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to create the database test table.", exception);
        }
    }

    private static void clearTestTable() {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement("DELETE FROM " + TEST_TABLE)) {
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RuntimeException("Failed to clear the database test table.", exception);
        }
    }
}
