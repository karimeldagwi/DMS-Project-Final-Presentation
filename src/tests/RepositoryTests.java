package tests;

import java.time.LocalDate;
import java.util.ArrayList;

import models.VehicleMaintenanceRecord;
import repository.VehicleMaintenanceRepository;

/**
 * Simple non-JUnit tests for core repository operations.
 */
public class RepositoryTests {
    /**
     * Runs all repository-focused test cases.
     */
    public static void runAll() {
        System.out.println("[RepositoryTests]");
        testAddObject();
        testRejectDuplicateId();
        testRemoveObject();
        testUpdateObject();
        System.out.println();
    }

    /*
     * Name: Karim Eldagwi
     * Classname: CEN-3024C
     * Date: March 24, 2026
     *
     * Explain: Verifies that a valid record can be added to the repository.
     */
    private static void testAddObject() {
        ArrayList<VehicleMaintenanceRecord> records = new ArrayList<>();
        VehicleMaintenanceRepository repository = new VehicleMaintenanceRepository(records);

        boolean added = repository.addRecord(createRecord(101, "Civic", "OilChange", 100.0));

        TestSupport.assertTrue("Add object", added && records.size() == 1 && records.get(0).getRecordId() == 101);
    }

    /*
     * Name: Karim Eldagwi
     * Classname: CEN-3024C
     * Date: March 24, 2026
     *
     * Explain: Verifies that the repository rejects a second record that uses an
     * existing record ID.
     */
    private static void testRejectDuplicateId() {
        ArrayList<VehicleMaintenanceRecord> records = new ArrayList<>();
        VehicleMaintenanceRepository repository = new VehicleMaintenanceRepository(records);
        repository.addRecord(createRecord(102, "Corolla", "BrakeService", 200.0));

        boolean addedDuplicate = repository.addRecord(createRecord(102, "Tesla", "BatteryCheck", 300.0));

        TestSupport.assertTrue("Reject duplicate record id", !addedDuplicate && records.size() == 1);
    }

    /*
     * Name: Karim Eldagwi
     * Classname: CEN-3024C
     * Date: March 24, 2026
     *
     * Explain: Verifies that an existing record can be removed from the
     * repository by ID.
     */
    private static void testRemoveObject() {
        ArrayList<VehicleMaintenanceRecord> records = new ArrayList<>();
        VehicleMaintenanceRepository repository = new VehicleMaintenanceRepository(records);
        repository.addRecord(createRecord(103, "Camry", "TireRotation", 120.0));

        boolean removed = repository.deleteRecordById(103);

        TestSupport.assertTrue("Remove object", removed && records.isEmpty());
    }

    /*
     * Name: Karim Eldagwi
     * Classname: CEN-3024C
     * Date: March 24, 2026
     *
     * Explain: Verifies that an existing record can be updated with new field
     * values.
     */
    private static void testUpdateObject() {
        ArrayList<VehicleMaintenanceRecord> records = new ArrayList<>();
        VehicleMaintenanceRepository repository = new VehicleMaintenanceRepository(records);
        repository.addRecord(createRecord(104, "Accord", "OilChange", 80.0));

        VehicleMaintenanceRecord updated = new VehicleMaintenanceRecord(
                104,
                "Accord",
                "UPD104",
                "Transmission",
                LocalDate.of(2026, 3, 24),
                25000,
                450.0,
                "MetroGarage",
                LocalDate.of(2026, 4, 24),
                "Updated");

        boolean updateResult = repository.updateRecord(updated);

        TestSupport.assertTrue(
                "Update object",
                updateResult &&
                        records.size() == 1 &&
                        records.get(0).getServiceType().equals("Transmission") &&
                        records.get(0).getServiceCost() == 450.0 &&
                        records.get(0).getLicensePlate().equals("UPD104"));
    }

    /*
     * Name: Karim Eldagwi
     * Classname: CEN-3024C
     * Date: March 24, 2026
     *
     * Explain: Builds a reusable sample record for repository test cases.
     */
    private static VehicleMaintenanceRecord createRecord(int id, String vehicleModel, String serviceType, double cost) {
        return new VehicleMaintenanceRecord(
                id,
                vehicleModel,
                "ABC123",
                serviceType,
                LocalDate.of(2026, 3, 24),
                12000,
                cost,
                "AutoHub",
                LocalDate.of(2026, 4, 24),
                "Test");
    }
}
