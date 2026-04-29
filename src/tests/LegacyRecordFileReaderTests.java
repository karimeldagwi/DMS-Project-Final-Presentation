package tests;

import java.io.File;
import java.util.ArrayList;

import helpers.LegacyRecordFileReader;
import models.VehicleMaintenanceRecord;

/**
 * Non-JUnit tests for the legacy record import reader.
 */
public class LegacyRecordFileReaderTests {
    /**
     * Runs all legacy file reader test cases.
     */
    public static void runAll() {
        System.out.println("[LegacyRecordFileReaderTests]");
        testOpenValidFile();
        testSkipInvalidRows();
        System.out.println();
    }

    private static void testOpenValidFile() {
        File file = new File("tests/fixtures/valid-records.txt");
        ArrayList<VehicleMaintenanceRecord> records = LegacyRecordFileReader.readRecords(file);

        TestSupport.assertTrue(
                "Open valid legacy import file",
                file.exists() &&
                        records.size() == 3 &&
                        records.get(0).getRecordId() == 1 &&
                        records.get(2).getVehicleModel().equals("Accord"));
    }

    private static void testSkipInvalidRows() {
        File file = new File("tests/fixtures/invalid-records.txt");
        ArrayList<VehicleMaintenanceRecord> records = LegacyRecordFileReader.readRecords(file);

        TestSupport.assertTrue(
                "Skip duplicate and malformed rows in legacy import file",
                records.size() == 1 &&
                        records.get(0).getRecordId() == 1);
    }
}
