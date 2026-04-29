package screens;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;

import components.JPane;
import components.Label;
import components.Table;
import helpers.Calculation;
import models.VehicleMaintenanceRecord;
import repository.VehicleMaintenanceRepository;

/**
 * Swing screen that displays maintenance summaries and analytics in tabs.
 */
public class ReportsScreen {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private JFrame frame;
    private VehicleMaintenanceRepository repository;
    private Calculation calculation;

    /**
     * Creates and displays the reports screen.
     *
     * @param repository repository that supplies the current maintenance records
     */
    public ReportsScreen(VehicleMaintenanceRepository repository) {
        this.repository = repository;
        this.calculation = new Calculation(repository.getRecords());
        buildFrame();
    }

    private void buildFrame() {
        this.frame = new JFrame("DMS Reports");
        this.frame.setSize(1100, 650);
        this.frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.frame.setLayout(new BorderLayout(12, 12));

        JPanel headerPanel = new JPane(new BorderLayout()).create();
        headerPanel.add(new Label("Reports and analytics based on the loaded maintenance records.").create(),
                BorderLayout.CENTER);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Summary", buildSummaryTab());
        tabs.addTab("Total Costs", buildTotalCostsTab());
        tabs.addTab("Category Costs", buildCategoryCostsTab());
        tabs.addTab("Service Metrics", buildServiceMetricsTab());
        tabs.addTab("Upcoming", buildUpcomingTab());

        this.frame.add(headerPanel, BorderLayout.NORTH);
        this.frame.add(tabs, BorderLayout.CENTER);
        this.frame.setLocationRelativeTo(null);
        this.frame.setVisible(true);
    }

    private JScrollPane buildSummaryTab() {
        JTextArea reportArea = new JTextArea(this.repository.generateReportText());
        reportArea.setEditable(false);
        reportArea.setCaretPosition(0);
        return new JScrollPane(reportArea);
    }

    private JScrollPane buildTotalCostsTab() {
        String[] columns = { "Vehicle Model", "Total Cost" };
        Map<String, Double> totalCostByVehicle = new TreeMap<>(this.calculation.getTotalCostByVehicle());
        Object[][] data = new Object[totalCostByVehicle.size()][2];

        int row = 0;
        for (Map.Entry<String, Double> entry : totalCostByVehicle.entrySet()) {
            data[row][0] = entry.getKey();
            data[row][1] = String.format("%.2f", entry.getValue());
            row++;
        }

        return new Table(columns, data).createInScrollPane();
    }

    private JScrollPane buildCategoryCostsTab() {
        String[] columns = { "Vehicle Model", "Service Type", "Total Cost" };
        Map<String, java.util.HashMap<String, Double>> categoryCosts = new TreeMap<>(this.calculation.getCostByVehicleCategory());

        int totalRows = 0;
        for (Map<String, Double> serviceMap : categoryCosts.values()) {
            totalRows += serviceMap.size();
        }

        Object[][] data = new Object[totalRows][3];
        int row = 0;
        for (Map.Entry<String, java.util.HashMap<String, Double>> vehicleEntry : categoryCosts.entrySet()) {
            Map<String, Double> serviceMap = new TreeMap<>(vehicleEntry.getValue());
            for (Map.Entry<String, Double> categoryEntry : serviceMap.entrySet()) {
                data[row][0] = vehicleEntry.getKey();
                data[row][1] = categoryEntry.getKey();
                data[row][2] = String.format("%.2f", categoryEntry.getValue());
                row++;
            }
        }

        return new Table(columns, data).createInScrollPane();
    }

    private JScrollPane buildServiceMetricsTab() {
        String[] columns = { "Service Type", "Count", "Distribution %" };
        Map<String, Integer> serviceCounts = new TreeMap<>(this.calculation.getServiceCount());
        Map<String, Double> serviceDistribution = new TreeMap<>(this.calculation.getServiceTypeDistribution());
        Object[][] data = new Object[serviceCounts.size()][3];

        int row = 0;
        for (Map.Entry<String, Integer> entry : serviceCounts.entrySet()) {
            data[row][0] = entry.getKey();
            data[row][1] = entry.getValue();
            data[row][2] = String.format("%.2f", serviceDistribution.getOrDefault(entry.getKey(), 0.0));
            row++;
        }

        return new Table(columns, data).createInScrollPane();
    }

    private JScrollPane buildUpcomingTab() {
        String[] columns = { "Record ID", "Vehicle Model", "License Plate", "Service Type", "Next Service Due" };
        List<VehicleMaintenanceRecord> upcoming = this.calculation.getUpcomingServicesAlert();
        Object[][] data = new Object[upcoming.size()][5];

        for (int i = 0; i < upcoming.size(); i++) {
            VehicleMaintenanceRecord record = upcoming.get(i);
            data[i][0] = record.getRecordId();
            data[i][1] = record.getVehicleModel();
            data[i][2] = record.getLicensePlate();
            data[i][3] = record.getServiceType();
            data[i][4] = record.getNextServiceDue().format(DATE_FORMAT);
        }

        return new Table(columns, data).createInScrollPane();
    }
}
