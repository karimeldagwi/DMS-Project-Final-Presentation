package helpers;

import java.io.File;
import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;

import models.VehicleMaintenanceRecord;

/**
 * Reads legacy text-file exports and converts valid rows into maintenance
 * record objects.
 */
public class LegacyRecordFileReader {

    /**
     * Reads and validates maintenance records from a legacy flat file.
     *
     * @param file source file containing dash-delimited record rows
     * @return all valid records parsed from the file
     */
    public static ArrayList<VehicleMaintenanceRecord> readRecords(File file) {
        ArrayList<VehicleMaintenanceRecord> loaded = new ArrayList<>();
        Set<Integer> seenRecordIds = new HashSet<>();
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split("-", 10);
                if (parts.length != 10) {
                    continue;
                }

                try {
                    int recordId = Integer.parseInt(parts[0].trim());
                    if (recordId <= 0 || seenRecordIds.contains(recordId)) {
                        continue;
                    }

                    String vehicleModel = parts[1].trim();
                    String licensePlate = parts[2].trim();
                    String serviceType = parts[3].trim();
                    LocalDate serviceDate = Helper.parseValidatedDate(parts[4].trim());
                    int mileage = Integer.parseInt(parts[5].trim());
                    double serviceCost = Double.parseDouble(parts[6].trim());
                    if (serviceDate == null || mileage < 0 || serviceCost < 0) {
                        continue;
                    }

                    String serviceCenter = parts[7].trim();
                    LocalDate nextServiceDue = Helper.parseValidatedDate(parts[8].trim());
                    if (nextServiceDue == null || nextServiceDue.isBefore(serviceDate)) {
                        continue;
                    }

                    String notes = parts[9].trim();
                    loaded.add(new VehicleMaintenanceRecord(
                            recordId,
                            vehicleModel,
                            licensePlate,
                            serviceType,
                            serviceDate,
                            mileage,
                            serviceCost,
                            serviceCenter,
                            nextServiceDue,
                            notes));
                    seenRecordIds.add(recordId);
                } catch (NumberFormatException | DateTimeParseException exception) {
                    continue;
                }
            }
        } catch (FileNotFoundException exception) {
            System.out.println("ERROR: Could not find legacy import file: " + file.getAbsolutePath());
        }

        return loaded;
    }
}
