package screens;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;

import components.Alert;
import components.Button;
import components.JPane;
import components.Label;
import components.Table;
import models.VehicleMaintenanceRecord;
import repository.VehicleMaintenanceRepository;

/**
 * Main record-management screen for viewing, creating, updating, and deleting
 * maintenance records.
 */
public class RecordsScreen {
    static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private JFrame frame;
    private VehicleMaintenanceRepository repository;
    private DefaultTableModel tableModel;
    private JTable recordsTable;
    private JLabel countLabel;
    private JLabel selectionLabel;
    private javax.swing.JButton updateButton;
    private javax.swing.JButton deleteButton;

    /**
     * Creates and displays the records screen for the supplied repository.
     *
     * @param repository repository used to populate and mutate records
     */
    public RecordsScreen(VehicleMaintenanceRepository repository) {
        this.repository = repository;
        buildFrame();
    }

    private void buildFrame() {
        this.frame = new JFrame("DMS Records");
        this.frame.setSize(1200, 600);
        this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.frame.setLayout(new BorderLayout(12, 12));

        JPanel headerPanel = new JPane(new GridLayout(2, 1)).create();
        JLabel sourceLabel = new Label("Source: MySQL database").create();
        this.countLabel = new Label("Loaded records: " + getCurrentRecords().size()).create();
        headerPanel.add(sourceLabel);
        headerPanel.add(this.countLabel);

        JPanel actionsPanel = new JPane().create();
        actionsPanel.add(new Button("Create Record", e -> new CreateRecordScreen(
                this.repository,
                new Runnable() {
                    @Override
                    public void run() {
                        refreshTable();
                    }
                })).create());
        actionsPanel.add(new Button("Refresh", e -> refreshTable()).create());
        actionsPanel.add(new Button("View Reports", e -> new ReportsScreen(this.repository)).create());
        this.updateButton = new Button("Update Selected", e -> openUpdateScreen()).create();
        this.updateButton.setEnabled(false);
        actionsPanel.add(this.updateButton);

        this.deleteButton = new Button("Delete Selected", e -> deleteSelectedRecord()).create();
        this.deleteButton.setEnabled(false);
        actionsPanel.add(this.deleteButton);

        Table recordsTable = new Table(getColumnNames(), buildTableData());
        JScrollPane tableScrollPane = recordsTable.createInScrollPane();
        this.recordsTable = recordsTable.getTable();
        this.recordsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.recordsTable.getSelectionModel().addListSelectionListener(e -> updateSelectionState());
        this.tableModel = (DefaultTableModel) this.recordsTable.getModel();
        this.selectionLabel = new Label("Select a row to update or delete that record.").create();

        JPanel topPanel = new JPane(new BorderLayout()).create();
        topPanel.add(headerPanel, BorderLayout.CENTER);
        topPanel.add(actionsPanel, BorderLayout.SOUTH);

        this.frame.add(topPanel, BorderLayout.NORTH);
        this.frame.add(tableScrollPane, BorderLayout.CENTER);
        this.frame.add(this.selectionLabel, BorderLayout.SOUTH);
        this.frame.setLocationRelativeTo(null);
        this.frame.setVisible(true);
    }

    private void refreshTable() {
        ArrayList<VehicleMaintenanceRecord> records = getCurrentRecords();
        Object[][] tableData = buildTableData();
        this.tableModel.setRowCount(0);
        for (Object[] row : tableData) {
            this.tableModel.addRow(row);
        }

        this.recordsTable.clearSelection();
        this.countLabel.setText("Loaded records: " + records.size());
    }

    private void updateSelectionState() {
        int selectedRow = this.recordsTable.getSelectedRow();
        ArrayList<VehicleMaintenanceRecord> records = getCurrentRecords();
        boolean hasSelection = selectedRow >= 0 && selectedRow < records.size();

        this.updateButton.setEnabled(hasSelection);
        this.deleteButton.setEnabled(hasSelection);

        if (!hasSelection) {
            this.selectionLabel.setText("Select a row to update or delete that record.");
            return;
        }

        VehicleMaintenanceRecord selectedRecord = records.get(selectedRow);
        this.selectionLabel.setText("Selected record ID: " + selectedRecord.getRecordId());
    }

    private void openUpdateScreen() {
        int selectedRow = this.recordsTable.getSelectedRow();
        ArrayList<VehicleMaintenanceRecord> records = getCurrentRecords();
        if (selectedRow < 0 || selectedRow >= records.size()) {
            Alert.showWarning(this.frame, "No Row Selected", "Please select a row first.");
            return;
        }

        VehicleMaintenanceRecord selectedRecord = records.get(selectedRow);
        new CreateRecordScreen(
                this.repository,
                selectedRecord,
                new Runnable() {
                    @Override
                    public void run() {
                        refreshTable();
                    }
                });
    }

    private void deleteSelectedRecord() {
        int selectedRow = this.recordsTable.getSelectedRow();
        ArrayList<VehicleMaintenanceRecord> records = getCurrentRecords();
        if (selectedRow < 0 || selectedRow >= records.size()) {
            Alert.showWarning(this.frame, "No Row Selected", "Please select a row first.");
            return;
        }

        VehicleMaintenanceRecord selectedRecord = records.get(selectedRow);
        boolean confirmed = Alert.confirm(
                this.frame,
                "Delete Record",
                "Delete record ID " + selectedRecord.getRecordId() + "?");
        if (!confirmed) {
            return;
        }

        if (!this.repository.deleteRecordById(selectedRecord.getRecordId())) {
            Alert.showError(this.frame, "Delete Failed", "The selected record could not be deleted.");
            return;
        }

        try {
            refreshTable();
            Alert.showInfo(this.frame, "Deleted", "Record deleted and table refreshed.");
        } catch (RuntimeException exception) {
            Alert.showError(this.frame, "Database Error", exception.getMessage());
        }
    }

    private String[] getColumnNames() {
        return new String[] {
                "Record ID",
                "Vehicle Model",
                "License Plate",
                "Service Type",
                "Service Date",
                "Mileage",
                "Service Cost",
                "Service Center",
                "Next Service Due",
                "Notes"
        };
    }

    private Object[][] buildTableData() {
        ArrayList<VehicleMaintenanceRecord> records = getCurrentRecords();
        Object[][] tableData = new Object[records.size()][10];

        for (int i = 0; i < records.size(); i++) {
            VehicleMaintenanceRecord record = records.get(i);
            tableData[i][0] = record.getRecordId();
            tableData[i][1] = record.getVehicleModel();
            tableData[i][2] = record.getLicensePlate();
            tableData[i][3] = record.getServiceType();
            tableData[i][4] = record.getServiceDate().format(DATE_FORMAT);
            tableData[i][5] = record.getMileage();
            tableData[i][6] = String.format("%.2f", record.getServiceCost());
            tableData[i][7] = record.getServiceCenter();
            tableData[i][8] = record.getNextServiceDue().format(DATE_FORMAT);
            tableData[i][9] = record.getNotes();
        }

        return tableData;
    }

    private ArrayList<VehicleMaintenanceRecord> getCurrentRecords() {
        return this.repository.getRecords();
    }
}
