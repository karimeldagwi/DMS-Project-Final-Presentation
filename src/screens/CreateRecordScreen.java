package screens;

import java.time.LocalDate;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.GridLayout;
import java.awt.BorderLayout;

import components.Alert;
import components.Button;
import components.JPane;
import components.Label;
import components.TextField;
import helpers.Helper;
import models.VehicleMaintenanceRecord;
import repository.VehicleMaintenanceRepository;

/**
 * Swing form for creating new maintenance records or editing existing ones.
 */
public class CreateRecordScreen {
    private JFrame frame;
    private VehicleMaintenanceRepository repository;
    private Runnable onSave;
    private VehicleMaintenanceRecord existingRecord;

    /**
     * Creates and displays the form in create mode.
     *
     * @param repository repository used to save the new record
     * @param onSave callback invoked after a successful save
     */
    public CreateRecordScreen(
            VehicleMaintenanceRepository repository,
            Runnable onSave) {
        this.repository = repository;
        this.onSave = onSave;
        this.existingRecord = null;
        buildFrame();
    }

    /**
     * Creates and displays the form in update mode.
     *
     * @param repository repository used to save the updated record
     * @param existingRecord record whose current values should prefill the form
     * @param onSave callback invoked after a successful save
     */
    public CreateRecordScreen(
            VehicleMaintenanceRepository repository,
            VehicleMaintenanceRecord existingRecord,
            Runnable onSave) {
        this.repository = repository;
        this.onSave = onSave;
        this.existingRecord = existingRecord;
        buildFrame();
    }

    private void buildFrame() {
        boolean isEditMode = this.existingRecord != null;
        this.frame = new JFrame(isEditMode ? "Update Maintenance Record" : "Create Maintenance Record");
        this.frame.setSize(700, 500);
        this.frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.frame.setLayout(new BorderLayout(12, 12));

        JPanel formPanel = new JPane(new GridLayout(10, 2, 10, 10)).create();

        JTextField recordIdField = addField(formPanel, "Record ID", getRecordIdText());
        JTextField vehicleModelField = addField(formPanel, "Vehicle Model", getVehicleModelText());
        JTextField licensePlateField = addField(formPanel, "License Plate", getLicensePlateText());
        JTextField serviceTypeField = addField(formPanel, "Service Type", getServiceTypeText());
        JTextField serviceDateField = addField(formPanel, "Service Date [dd/MM/yyyy]", getServiceDateText());
        JTextField mileageField = addField(formPanel, "Mileage", getMileageText());
        JTextField serviceCostField = addField(formPanel, "Service Cost", getServiceCostText());
        JTextField serviceCenterField = addField(formPanel, "Service Center", getServiceCenterText());
        JTextField nextServiceDueField = addField(formPanel, "Next Service Due [dd/MM/yyyy]", getNextServiceDueText());
        if (isEditMode) {
            recordIdField.setEditable(false);
        }

        formPanel.add(new Label("Notes").create());
        JTextArea notesArea = new JTextArea(getNotesText());
        formPanel.add(notesArea);

        JPanel actionsPanel = new JPane().create();
        actionsPanel.add(new Button(isEditMode ? "Update Record" : "Save Record", e -> saveRecord(
                recordIdField,
                vehicleModelField,
                licensePlateField,
                serviceTypeField,
                serviceDateField,
                mileageField,
                serviceCostField,
                serviceCenterField,
                nextServiceDueField,
                notesArea)).create());
        actionsPanel.add(new Button("Close", e -> this.frame.dispose()).create());

        this.frame.add(formPanel, BorderLayout.CENTER);
        this.frame.add(actionsPanel, BorderLayout.SOUTH);
        this.frame.setLocationRelativeTo(null);
        this.frame.setVisible(true);
    }

    private JTextField addField(JPanel formPanel, String labelText, String value) {
        JLabel label = new Label(labelText).create();
        JTextField field = new TextField(value).create();
        formPanel.add(label);
        formPanel.add(field);
        return field;
    }

    private void saveRecord(
            JTextField recordIdField,
            JTextField vehicleModelField,
            JTextField licensePlateField,
            JTextField serviceTypeField,
            JTextField serviceDateField,
            JTextField mileageField,
            JTextField serviceCostField,
            JTextField serviceCenterField,
            JTextField nextServiceDueField,
            JTextArea notesArea) {
        try {
            int recordId = Integer.parseInt(recordIdField.getText().trim());
            if (recordId <= 0) {
                Alert.showError(this.frame, "Invalid Record ID", "Record ID must be greater than 0.");
                return;
            }

            String vehicleModel = vehicleModelField.getText().trim();
            String licensePlate = licensePlateField.getText().trim();
            String serviceType = serviceTypeField.getText().trim();
            String serviceCenter = serviceCenterField.getText().trim();
            String notes = notesArea.getText().trim();

            if (vehicleModel.isEmpty() || serviceType.isEmpty() || serviceCenter.isEmpty()) {
                Alert.showError(this.frame, "Missing Data", "Vehicle model, service type, and service center are required.");
                return;
            }

            if (!Helper.licensePlateFormatCheck(licensePlate)) {
                Alert.showError(this.frame, "Invalid License Plate", "Use the ABC123 format.");
                return;
            }

            LocalDate serviceDate = Helper.parseValidatedDate(serviceDateField.getText().trim());
            if (serviceDate == null) {
                Alert.showError(this.frame, "Invalid Service Date", "Use dd/MM/yyyy. " + Helper.getDateYearRangeMessage());
                return;
            }

            int mileage = Integer.parseInt(mileageField.getText().trim());
            if (mileage < 0) {
                Alert.showError(this.frame, "Invalid Mileage", "Mileage must be 0 or greater.");
                return;
            }

            double serviceCost = Double.parseDouble(serviceCostField.getText().trim());
            if (serviceCost < 0) {
                Alert.showError(this.frame, "Invalid Service Cost", "Service cost must be 0 or greater.");
                return;
            }

            LocalDate nextServiceDue = Helper.parseValidatedDate(nextServiceDueField.getText().trim());
            if (nextServiceDue == null) {
                Alert.showError(this.frame, "Invalid Next Service Date", "Use dd/MM/yyyy. " + Helper.getDateYearRangeMessage());
                return;
            }

            if (nextServiceDue.isBefore(serviceDate)) {
                Alert.showError(this.frame, "Invalid Next Service Date", "Next service due must be on or after the service date.");
                return;
            }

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

            if (this.existingRecord == null) {
                if (!this.repository.addRecord(record)) {
                    Alert.showError(this.frame, "Duplicate Record ID", "A record with that ID already exists.");
                    return;
                }
            } else {
                if (!this.repository.updateRecord(record)) {
                    Alert.showError(this.frame, "Update Failed", "The selected record could not be updated.");
                    return;
                }
            }

            if (this.onSave != null) {
                this.onSave.run();
            }
            this.frame.dispose();
        } catch (NumberFormatException e) {
            Alert.showError(this.frame, "Invalid Number", "Record ID, mileage, and service cost must be valid numbers.");
        } catch (RuntimeException exception) {
            Alert.showError(this.frame, "Database Error", exception.getMessage());
        }
    }

    private String getRecordIdText() {
        return this.existingRecord == null ? "" : String.valueOf(this.existingRecord.getRecordId());
    }

    private String getVehicleModelText() {
        return this.existingRecord == null ? "" : this.existingRecord.getVehicleModel();
    }

    private String getLicensePlateText() {
        return this.existingRecord == null ? "" : this.existingRecord.getLicensePlate();
    }

    private String getServiceTypeText() {
        return this.existingRecord == null ? "" : this.existingRecord.getServiceType();
    }

    private String getServiceDateText() {
        return this.existingRecord == null ? "" : this.existingRecord.getServiceDate().format(RecordsScreen.DATE_FORMAT);
    }

    private String getMileageText() {
        return this.existingRecord == null ? "" : String.valueOf(this.existingRecord.getMileage());
    }

    private String getServiceCostText() {
        return this.existingRecord == null ? "" : String.format("%.2f", this.existingRecord.getServiceCost());
    }

    private String getServiceCenterText() {
        return this.existingRecord == null ? "" : this.existingRecord.getServiceCenter();
    }

    private String getNextServiceDueText() {
        return this.existingRecord == null ? "" : this.existingRecord.getNextServiceDue().format(RecordsScreen.DATE_FORMAT);
    }

    private String getNotesText() {
        return this.existingRecord == null ? "" : this.existingRecord.getNotes();
    }
}
