package tests;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import helpers.Calculation;
import models.VehicleMaintenanceRecord;

/**
 * Simple non-JUnit tests for the calculation and reporting helper methods.
 */
public class CalculationTests {
    /**
     * Runs all calculation-focused test cases.
     */
    public static void runAll() {
        System.out.println("[CalculationTests]");
        testTotalCostByVehicle();
        testUpcomingServicesAlert();
        System.out.println();
    }

    /*
     * Name: Karim Eldagwi
     * Classname: CEN-3024C
     * Date: March 24, 2026
     *
     * Explain: Verifies that total maintenance cost is grouped and summed
     * correctly by vehicle.
     */
    private static void testTotalCostByVehicle() {
        Calculation calculation = new Calculation(buildSampleRecords());
        HashMap<String, Double> totals = calculation.getTotalCostByVehicle();

        boolean correctHondaTotal = totals.containsKey("Civic") && Math.abs(totals.get("Civic") - 300.0) < 0.0001;
        boolean correctToyotaTotal = totals.containsKey("Corolla") && Math.abs(totals.get("Corolla") - 150.0) < 0.0001;

        TestSupport.assertTrue("Custom action total maintenance cost by vehicle",
                correctHondaTotal && correctToyotaTotal);
    }

    /*
     * Name: Karim Eldagwi
     * Classname: CEN-3024C
     * Date: March 24, 2026
     *
     * Explain: Verifies that the upcoming-services custom feature returns
     * records due within the requested number of days.
     */
    private static void testUpcomingServicesAlert() {
        Calculation calculation = new Calculation(buildSampleRecords());
        List<VehicleMaintenanceRecord> upcoming = calculation.getUpcomingServicesAlert(7);

        TestSupport.assertTrue(
                "Upcoming services alert",
                upcoming.size() == 2 &&
                        upcoming.get(0).getRecordId() == 201 &&
                        upcoming.get(1).getRecordId() == 202);
    }

    /*
     * Name: Karim Eldagwi
     * Classname: CEN-3024C
     * Date: March 24, 2026
     *
     * Explain: Builds a small sample data set used by calculation test cases.
     */
    private static ArrayList<VehicleMaintenanceRecord> buildSampleRecords() {
        ArrayList<VehicleMaintenanceRecord> records = new ArrayList<>();
        LocalDate today = LocalDate.now();

        records.add(new VehicleMaintenanceRecord(
                201,
                "Civic",
                "CIV201",
                "OilChange",
                today.minusDays(10),
                10000,
                100.0,
                "AutoHub",
                today.plusDays(2),
                "Soon"));

        records.add(new VehicleMaintenanceRecord(
                202,
                "Civic",
                "CIV202",
                "BrakeService",
                today.minusDays(5),
                11000,
                200.0,
                "AutoHub",
                today.plusDays(7),
                "Boundary"));

        records.add(new VehicleMaintenanceRecord(
                203,
                "Corolla",
                "COR203",
                "TireRotation",
                today.minusDays(3),
                12000,
                150.0,
                "QuickFix",
                today.plusDays(10),
                "Later"));

        return records;
    }
}
