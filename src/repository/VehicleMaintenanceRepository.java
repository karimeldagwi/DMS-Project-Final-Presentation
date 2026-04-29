package repository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

import helpers.Calculation;
import helpers.Helper;
import models.VehicleMaintenanceRecord;

/**
 * Repository layer that manages maintenance records in memory or through the
 * database DAO.
 */
public class VehicleMaintenanceRepository {
    private ArrayList<VehicleMaintenanceRecord> data;
    private VehicleMaintenanceDao dao;

    /**
     * Creates a repository backed by an in-memory record list.
     *
     * @param data mutable list used as the repository data source
     */
    public VehicleMaintenanceRepository(ArrayList<VehicleMaintenanceRecord> data) {
        this.data = data;
        this.dao = null;
    }

    /**
     * Creates a repository backed by a database DAO and loads current records.
     *
     * @param dao DAO used for persistence and queries
     * @throws RuntimeException if the initial database refresh fails
     */
    public VehicleMaintenanceRepository(VehicleMaintenanceDao dao) {
        this.dao = dao;
        this.data = new ArrayList<>();
        refreshFromDatabase();
    }

    /**
     * Prints all current maintenance records, or a message when none exist.
     *
     * @throws RuntimeException if the database refresh fails
     */
    public void getAllRecords() {
        refreshFromDatabase();
        if (this.data.isEmpty()) {
            System.out.println("No records available.");
            return;
        }

        for (VehicleMaintenanceRecord record : this.data) {
            System.out.println(record);
        }
    }

    /**
     * Reads validated user input from the console and adds a new record.
     *
     * @param input scanner used to read console input
     * @throws RuntimeException if persistence fails
     */
    public void addRecord(Scanner input) {
        int recordId = Helper.readInt(
                input,
                "Enter record id: ",
                "Invalid record id. Please enter a whole number.");
        while (recordId <= 0) {
            System.out.println("Record id must be greater than 0.");
            recordId = Helper.readInt(
                    input,
                    "Enter record id: ",
                    "Invalid record id. Please enter a whole number.");
        }
        if (_findRecordIndexById(recordId) != -1) {
            System.out.println("A record with that id already exists.");
            return;
        }

        System.out.println("Enter vehicle model: ");
        String vehicleModel = input.nextLine();

        System.out.println("Enter license plate number [ABC123]: ");
        String licensePlate = input.nextLine();
        while (!Helper.licensePlateFormatCheck(licensePlate)) {
            System.out.println("Invalid license plate format. Use [ABC123]: ");
            licensePlate = input.nextLine();
        }

        System.out.println("Enter service type like oil change: ");
        String serviceType = input.nextLine();

        System.out.println("Enter service date [dd/MM/yyyy]: ");
        String serviceDateInput = input.nextLine();
        LocalDate serviceDate = Helper.parseValidatedDate(serviceDateInput);
        while (serviceDate == null) {
            System.out.println("Invalid service date. Use [dd/MM/yyyy]. " + Helper.getDateYearRangeMessage());
            serviceDateInput = input.nextLine();
            serviceDate = Helper.parseValidatedDate(serviceDateInput);
        }

        int mileage = Helper.readNonNegativeInt(
                input,
                "Enter mileage: ",
                "Invalid mileage. Please enter a whole number.");

        double serviceCost = Helper.readNonNegativeDouble(
                input,
                "Enter service cost: ",
                "Invalid service cost. Please enter a number.");

        System.out.println("Enter service center: ");
        String serviceCenter = input.nextLine();

        System.out.println("Enter next service due [dd/MM/yyyy]: ");
        String nextServiceDueInput = input.nextLine();
        LocalDate nextServiceDue = Helper.parseValidatedDate(nextServiceDueInput);
        while (nextServiceDue == null || nextServiceDue.isBefore(serviceDate)) {
            if (nextServiceDue == null) {
                System.out.println(
                        "Invalid next service date. Use [dd/MM/yyyy]. " + Helper.getDateYearRangeMessage());
            } else {
                System.out.println("Next service due must be on or after the service date.");
            }
            nextServiceDueInput = input.nextLine();
            nextServiceDue = Helper.parseValidatedDate(nextServiceDueInput);
        }

        System.out.println("Enter notes: ");
        String notes = input.nextLine();

        VehicleMaintenanceRecord record = new VehicleMaintenanceRecord(
                recordId,
                vehicleModel,
                licensePlate,
                serviceType,
                serviceDate,
                mileage,
                serviceCost,
                serviceCenter,
                nextServiceDue,
                notes);

        if (addRecord(record)) {
            System.out.println("Record added successfully.");
        } else {
            System.out.println("A record with that id already exists.");
        }
    }

    /**
     * Reads validated user input from the console and updates an existing record.
     *
     * @param input scanner used to read console input
     * @throws RuntimeException if persistence fails
     */
    public void updateRecord(Scanner input) {
        int recordId = Helper.readInt(
                input,
                "Enter record id to update: ",
                "Invalid record id. Please enter a whole number.");

        int index = _findRecordIndexById(recordId);
        if (index == -1) {
            System.out.println("Record not found.");
            return;
        }

        System.out.println("Enter vehicle model: ");
        String vehicleModel = input.nextLine();

        System.out.println("Enter license plate number [ABC123]: ");
        String licensePlate = input.nextLine();
        while (!Helper.licensePlateFormatCheck(licensePlate)) {
            System.out.println("Invalid license plate format. Use [ABC123]: ");
            licensePlate = input.nextLine();
        }

        System.out.println("Enter service type like oil change: ");
        String serviceType = input.nextLine();

        System.out.println("Enter service date [dd/MM/yyyy]: ");
        String serviceDateInput = input.nextLine();
        LocalDate serviceDate = Helper.parseValidatedDate(serviceDateInput);
        while (serviceDate == null) {
            System.out.println("Invalid service date. Use [dd/MM/yyyy]. " + Helper.getDateYearRangeMessage());
            serviceDateInput = input.nextLine();
            serviceDate = Helper.parseValidatedDate(serviceDateInput);
        }

        int mileage = Helper.readNonNegativeInt(
                input,
                "Enter mileage: ",
                "Invalid mileage. Please enter a whole number.");

        double serviceCost = Helper.readNonNegativeDouble(
                input,
                "Enter service cost: ",
                "Invalid service cost. Please enter a number.");

        System.out.println("Enter service center: ");
        String serviceCenter = input.nextLine();

        System.out.println("Enter next service due [dd/MM/yyyy]: ");
        String nextServiceDueInput = input.nextLine();
        LocalDate nextServiceDue = Helper.parseValidatedDate(nextServiceDueInput);
        while (nextServiceDue == null || nextServiceDue.isBefore(serviceDate)) {
            if (nextServiceDue == null) {
                System.out.println(
                        "Invalid next service date. Use [dd/MM/yyyy]. " + Helper.getDateYearRangeMessage());
            } else {
                System.out.println("Next service due must be on or after the service date.");
            }
            nextServiceDueInput = input.nextLine();
            nextServiceDue = Helper.parseValidatedDate(nextServiceDueInput);
        }

        System.out.println("Enter notes: ");
        String notes = input.nextLine();

        VehicleMaintenanceRecord updatedRecord = new VehicleMaintenanceRecord(
                recordId,
                vehicleModel,
                licensePlate,
                serviceType,
                serviceDate,
                mileage,
                serviceCost,
                serviceCenter,
                nextServiceDue,
                notes);

        if (updateRecord(updatedRecord)) {
            System.out.println("Record updated successfully.");
        } else {
            System.out.println("Record not found.");
        }
    }

    /**
     * Reads a record ID from the console and deletes the matching record.
     *
     * @param input scanner used to read console input
     * @throws RuntimeException if persistence fails
     */
    public void deleteRecord(Scanner input) {
        int recordId = Helper.readInt(
                input,
                "Enter record id to delete: ",
                "Invalid record id. Please enter a whole number.");

        if (deleteRecordById(recordId)) {
            System.out.println("Record deleted successfully.");
        } else {
            System.out.println("Record not found.");
        }
    }

    /**
     * Adds a record directly to the repository when its ID is unique.
     *
     * @param record record to add
     * @return {@code true} when the record is added; otherwise {@code false}
     * @throws RuntimeException if database-backed persistence fails
     */
    public boolean addRecord(VehicleMaintenanceRecord record) {
        if (record == null) {
            return false;
        }

        if (this.dao == null) {
            if (_findRecordIndexById(record.getRecordId()) != -1) {
                return false;
            }

            this.data.add(record);
            return true;
        }

        if (this.dao.recordExists(record.getRecordId())) {
            return false;
        }

        boolean added = this.dao.addRecord(record);
        if (added) {
            refreshFromDatabase();
        }
        return added;
    }

    /**
     * Deletes a record by ID.
     *
     * @param recordId record ID to delete
     * @return {@code true} when the record is deleted; otherwise {@code false}
     * @throws RuntimeException if database-backed deletion fails
     */
    public boolean deleteRecordById(int recordId) {
        if (this.dao != null) {
            boolean deleted = this.dao.deleteRecordById(recordId);
            if (deleted) {
                refreshFromDatabase();
            }
            return deleted;
        }

        int index = _findRecordIndexById(recordId);
        if (index == -1) {
            return false;
        }

        this.data.remove(index);
        return true;
    }

    /**
     * Replaces an existing record that matches the updated record ID.
     *
     * @param updatedRecord replacement record values
     * @return {@code true} when an existing record is updated; otherwise
     *         {@code false}
     * @throws RuntimeException if database-backed persistence fails
     */
    public boolean updateRecord(VehicleMaintenanceRecord updatedRecord) {
        if (updatedRecord == null) {
            return false;
        }

        if (this.dao != null) {
            boolean updated = this.dao.updateRecord(updatedRecord);
            if (updated) {
                refreshFromDatabase();
            }
            return updated;
        }

        int index = _findRecordIndexById(updatedRecord.getRecordId());
        if (index == -1) {
            return false;
        }

        this.data.set(index, updatedRecord);
        return true;
    }

    /**
     * Reads search text from the console and prints matching records.
     *
     * @param input scanner used to read console input
     * @throws RuntimeException if the search fails
     */
    public void searchRecords(Scanner input) {
        System.out.println("Search is automatic based on:");
        System.out.println("1. Vehicle Model");
        System.out.println("2. License Plate");
        System.out.println("3. Service Type");
        System.out.println("Enter search text: ");
        String searchText = input.nextLine().trim().toLowerCase();

        if (this.dao != null) {
            printRecords(this.dao.searchRecords(searchText));
            return;
        }

        boolean found = false;
        for (VehicleMaintenanceRecord record : this.data) {
            boolean vehicleMatch = record.getVehicleModel() != null &&
                    record.getVehicleModel().toLowerCase().contains(searchText);
            boolean plateMatch = record.getLicensePlate() != null &&
                    record.getLicensePlate().toLowerCase().contains(searchText);
            boolean serviceTypeMatch = record.getServiceType() != null &&
                    record.getServiceType().toLowerCase().contains(searchText);

            if (vehicleMatch || plateMatch || serviceTypeMatch) {
                System.out.println(record);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching records found.");
        }
    }

    /**
     * Reads filter criteria from the console and prints matching records.
     *
     * @param input scanner used to read console input
     * @throws RuntimeException if the filter operation fails
     */
    public void filterRecords(Scanner input) {
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        System.out.println("Enter start date [dd/MM/yyyy] (or press Enter to skip): ");
        String startDateInput = input.nextLine();
        while (!startDateInput.isBlank() && !Helper.dateFormatCheck(startDateInput)) {
            System.out.println("Invalid date format. Use [dd/MM/yyyy]: ");
            startDateInput = input.nextLine();
        }
        LocalDate startDate = startDateInput.isBlank() ? null : LocalDate.parse(startDateInput, dateFormat);

        System.out.println("Enter end date [dd/MM/yyyy] (or press Enter to skip): ");
        String endDateInput = input.nextLine();
        while (!endDateInput.isBlank() && !Helper.dateFormatCheck(endDateInput)) {
            System.out.println("Invalid date format. Use [dd/MM/yyyy]: ");
            endDateInput = input.nextLine();
        }
        LocalDate endDate = endDateInput.isBlank() ? null : LocalDate.parse(endDateInput, dateFormat);

        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            System.out.println("End date must be on or after start date.");
            return;
        }

        System.out.println("Enter vehicle model filter (or press Enter to skip): ");
        String vehicleFilter = input.nextLine().trim().toLowerCase();

        System.out.println("Enter service type filter (or press Enter to skip): ");
        String serviceTypeFilter = input.nextLine().trim().toLowerCase();

        if (this.dao != null) {
            printRecords(this.dao.filterRecords(startDate, endDate, vehicleFilter, serviceTypeFilter));
            return;
        }

        boolean found = false;
        for (VehicleMaintenanceRecord record : this.data) {
            boolean startDateMatch = startDate == null || !record.getServiceDate().isBefore(startDate);
            boolean endDateMatch = endDate == null || !record.getServiceDate().isAfter(endDate);
            boolean vehicleMatch = vehicleFilter.isEmpty() ||
                    (record.getVehicleModel() != null &&
                            record.getVehicleModel().toLowerCase().contains(vehicleFilter));
            boolean serviceTypeMatch = serviceTypeFilter.isEmpty() ||
                    (record.getServiceType() != null &&
                            record.getServiceType().toLowerCase().contains(serviceTypeFilter));

            if (startDateMatch && endDateMatch && vehicleMatch && serviceTypeMatch) {
                System.out.println(record);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching records found.");
        }
    }

    /**
     * Returns the current records, refreshing from the database when needed.
     *
     * @return the current repository record list
     * @throws RuntimeException if the database refresh fails
     */
    public ArrayList<VehicleMaintenanceRecord> getRecords() {
        refreshFromDatabase();
        return this.data;
    }

    /**
     * Prints the generated maintenance report to the console.
     *
     * @throws RuntimeException if the underlying records cannot be loaded
     */
    public void generateReport() {
        System.out.println(generateReportText());
    }


    /**
     * Builds a formatted maintenance summary report.
     *
     * @return the report text
     * @throws RuntimeException if the underlying records cannot be loaded
     */
    public String generateReportText() {
        refreshFromDatabase();
        StringBuilder report = new StringBuilder();

        if (this.data.isEmpty()) {
            report.append("=== Maintenance Report ===\n");
            report.append("No records available.\n");
            return report.toString();
        }

        Calculation calculation = new Calculation(this.data);
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        HashMap<String, Double> totalCostByVehicle = calculation.getTotalCostByVehicle();
        HashMap<String, HashMap<String, Double>> categoryCostByVehicle = calculation.getCostByVehicleCategory();
        HashMap<String, Integer> vehicleServiceCount = calculation.getServiceCount();
        HashMap<String, Double> serviceDistribution = calculation.getServiceTypeDistribution();
        List<VehicleMaintenanceRecord> upcomingServices = calculation.getUpcomingServicesAlert();

        report.append("=== Maintenance Report ===\n");
        report.append("Generated on: ").append(LocalDate.now().format(dateFormat)).append("\n\n");

        report.append("1.1) Total Maintenance Cost by Vehicle\n");
        for (Map.Entry<String, Double> entry : new TreeMap<>(totalCostByVehicle).entrySet()) {
            report.append(String.format("   - %-20s : %.2f%n", entry.getKey(), entry.getValue()));
        }
        report.append("\n");

        report.append("1.2) Cost Breakdown by Vehicle and Service Category\n");
        for (Map.Entry<String, HashMap<String, Double>> vehicleEntry : new TreeMap<>(categoryCostByVehicle)
                .entrySet()) {
            report.append("   ").append(vehicleEntry.getKey()).append(":\n");
            for (Map.Entry<String, Double> categoryEntry : new TreeMap<>(vehicleEntry.getValue()).entrySet()) {
                report.append(String.format("      * %-18s : %.2f%n", categoryEntry.getKey(), categoryEntry.getValue()));
            }
        }
        report.append("\n");

        report.append("2) Service Count Metrics\n");
        for (Map.Entry<String, Integer> entry : new TreeMap<>(vehicleServiceCount).entrySet()) {
            report.append(String.format("   - %-20s : %2d%n", entry.getKey(), entry.getValue()));
        }

        report.append("\n");

        report.append("3) Service Type Distribution\n");
        for (Map.Entry<String, Double> entry : new TreeMap<>(serviceDistribution).entrySet()) {
            report.append(String.format("   - %-20s : %.2f%%%n", entry.getKey(), entry.getValue()));
        }
        report.append("\n");

        report.append("4) Upcoming Services Alert (Next 7 Days)\n");
        if (upcomingServices.isEmpty()) {
            report.append("   No services due in the next 7 days.\n");
            return report.toString();
        }

        for (VehicleMaintenanceRecord record : upcomingServices) {
            report.append(String.format("   - ID:%d | Vehicle:%s | Plate:%s | Service:%s | Due:%s%n",
                    record.getRecordId(),
                    record.getVehicleModel(),
                    record.getLicensePlate(),
                    record.getServiceType(),
                    record.getNextServiceDue().format(dateFormat)));
        }

        return report.toString();
    }

    /*
    /*
     * Name: Karim Eldagwi
     * Classname: CEN-3024C
     * Date: March 9, 2026
     * 
     * Explain: Finds the array index of a record by record ID, or returns -1 if not
     * found.
     */
    private int _findRecordIndexById(int recordId) {
        for (int i = 0; i < this.data.size(); i++) {
            if (this.data.get(i).getRecordId() == recordId) {
                return i;
            }
        }
        return -1;
    }

    private void refreshFromDatabase() {
        if (this.dao == null) {
            return;
        }

        this.data = this.dao.getAllRecords();
    }

    private void printRecords(ArrayList<VehicleMaintenanceRecord> records) {
        if (records.isEmpty()) {
            System.out.println("No matching records found.");
            return;
        }

        for (VehicleMaintenanceRecord record : records) {
            System.out.println(record);
        }
    }

}
