package models;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single vehicle maintenance record stored and displayed by the
 * system.
 * <p>
 * A record captures identifying information, service details, cost, scheduling,
 * and notes for one maintenance event.
 */
public class VehicleMaintenanceRecord {

    private int recordId;
    private String vehicleModel;
    private String licensePlate;
    private String serviceType;
    private LocalDate serviceDate;
    private int mileage;
    private double serviceCost;
    private String serviceCenter;
    private LocalDate nextServiceDue;
    private String notes;

    /**
     * Creates a maintenance record with all persisted fields populated.
     *
     * @param recordId unique record identifier
     * @param vehicleModel vehicle model associated with the service
     * @param licensePlate vehicle license plate in application format
     * @param serviceType type of maintenance service performed
     * @param serviceDate date the service was performed
     * @param mileage vehicle mileage recorded at the time of service
     * @param serviceCost total cost charged for the service
     * @param serviceCenter service center that performed the work
     * @param nextServiceDue next scheduled maintenance date
     * @param notes free-form notes for the record
     */
    public VehicleMaintenanceRecord(
            int recordId,
            String vehicleModel,
            String licensePlate,
            String serviceType,
            LocalDate serviceDate,
            int mileage,
            double serviceCost,
            String serviceCenter,
            LocalDate nextServiceDue,
            String notes) {
        this.recordId = recordId;
        this.vehicleModel = vehicleModel;
        this.licensePlate = licensePlate;
        this.serviceType = serviceType;
        this.serviceDate = serviceDate;
        this.mileage = mileage;
        this.serviceCost = serviceCost;
        this.serviceCenter = serviceCenter;
        this.nextServiceDue = nextServiceDue;
        this.notes = notes;
    }

    /**
     * Returns the record's license plate.
     *
     * @return the stored license plate value
     */
    public String getLicensePlate() {
        return licensePlate;
    }

    /**
     * Returns the mileage captured for this service event.
     *
     * @return the service mileage
     */
    public int getMileage() {
        return mileage;
    }

    /**
     * Returns the next scheduled service date.
     *
     * @return the next service due date
     */
    public LocalDate getNextServiceDue() {
        return nextServiceDue;
    }

    /**
     * Returns the notes associated with the record.
     *
     * @return the record notes
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Returns the unique record identifier.
     *
     * @return the record ID
     */
    public int getRecordId() {
        return recordId;
    }

    /**
     * Returns the service center that handled the maintenance.
     *
     * @return the service center name
     */
    public String getServiceCenter() {
        return serviceCenter;
    }

    /**
     * Returns the monetary cost of the service.
     *
     * @return the service cost
     */
    public double getServiceCost() {
        return serviceCost;
    }

    /**
     * Returns the date the service was completed.
     *
     * @return the service date
     */
    public LocalDate getServiceDate() {
        return serviceDate;
    }

    /**
     * Returns the type of maintenance performed.
     *
     * @return the service type
     */
    public String getServiceType() {
        return serviceType;
    }

    /**
     * Returns the vehicle model associated with the record.
     *
     * @return the vehicle model
     */
    public String getVehicleModel() {
        return vehicleModel;
    }

    /**
     * Builds a formatted string representation suitable for console output.
     *
     * @return a printable record summary
     */
    @Override
    public String toString() {
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return String.format(
                "RecordId: %07d | VehicleModel: %-12s | LicensePlate: %-12s | ServiceType: %-15s | ServiceDate: %-10s | Mileage: %7d | ServiceCost: $%7.2f | ServiceCenter: %-12s | NextServiceDue: %-10s | Notes: %s\n",
                this.recordId, this.vehicleModel, this.licensePlate, this.serviceType,
                this.serviceDate.format(dateFormat),
                this.mileage, this.serviceCost, this.serviceCenter, this.nextServiceDue.format(dateFormat), this.notes);
    }

}
