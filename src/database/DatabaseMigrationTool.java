package database;

import java.io.File;
import java.util.ArrayList;

import helpers.LegacyRecordFileReader;
import models.VehicleMaintenanceRecord;
import repository.VehicleMaintenanceDao;

/**
 * Imports legacy text-file records into the configured database table.
 */
public class DatabaseMigrationTool {
    /**
     * Runs the migration process from a legacy export file into MySQL.
     *
     * @param args optional first argument specifying the source file path
     */
    public static void main(String[] args) {
        String filePath = args.length > 0 && args[0] != null && !args[0].isBlank()
                ? args[0]
                : "src/database/records.txt";

        File sourceFile = new File(filePath);
        if (!sourceFile.exists() || !sourceFile.isFile()) {
            System.out.println("Migration failed. Could not find file: " + sourceFile.getAbsolutePath());
            return;
        }

        ArrayList<VehicleMaintenanceRecord> records = LegacyRecordFileReader.readRecords(sourceFile);
        VehicleMaintenanceDao dao = new VehicleMaintenanceDao();

        int inserted = 0;
        int skipped = 0;

        for (VehicleMaintenanceRecord record : records) {
            if (dao.recordExists(record.getRecordId())) {
                skipped++;
                continue;
            }

            if (dao.addRecord(record)) {
                inserted++;
            }
        }

        System.out.println("Migration complete.");
        System.out.println("Source file: " + sourceFile.getAbsolutePath());
        System.out.println("Valid records found: " + records.size());
        System.out.println("Inserted: " + inserted);
        System.out.println("Skipped existing IDs: " + skipped);
    }
}
