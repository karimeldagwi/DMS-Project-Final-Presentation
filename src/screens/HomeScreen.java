package screens;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

import components.Alert;
import components.Button;
import components.JPane;
import components.Label;
import repository.VehicleMaintenanceDao;
import repository.VehicleMaintenanceRepository;

/**
 * Landing window for the Swing application.
 * <p>
 * This screen establishes the database-backed workflow and routes the user to
 * record management.
 */
public class HomeScreen {
    private JFrame frame;

    /**
     * Creates and displays the home screen.
     */
    public HomeScreen() {
        buildFrame();
    }

    private void buildFrame() {
        this.frame = new JFrame("DMS Home");
        this.frame.setSize(640, 260);
        this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.frame.setLayout(new BorderLayout());

        JPanel contentPanel = new JPane().create();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel actionPanel = new JPane(new FlowLayout(FlowLayout.CENTER, 0, 0)).create();
        JLabel titleLabel = new Label("Vehicle Maintenance Data Manager").create();
        JLabel infoLabel = new Label("Connect to the MySQL database and manage maintenance records directly.").create();
        JLabel formatLabel = new Label("The application now loads and saves records from the configured MySQL table.")
                .create();
        JLabel helperLabel = new Label("Start by opening the records screen.").create();

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(infoLabel);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(formatLabel);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(helperLabel);
        contentPanel.add(Box.createVerticalStrut(18));

        actionPanel.add(new Button("Open Records", e -> openRecordsScreen()).create());
        contentPanel.add(actionPanel);

        this.frame.add(contentPanel, BorderLayout.CENTER);
        this.frame.setLocationRelativeTo(null);
        this.frame.setVisible(true);
    }

    private void openRecordsScreen() {
        try {
            VehicleMaintenanceRepository repository = new VehicleMaintenanceRepository(new VehicleMaintenanceDao());
            Alert.showInfo(this.frame, "Database Connected",
                    "Loaded " + repository.getRecords().size() + " record(s) from MySQL.");
            this.frame.dispose();
            new RecordsScreen(repository);
        } catch (RuntimeException exception) {
            Alert.showError(this.frame, "Database Error", exception.getMessage());
        }
    }

    /**
     * Starts the Swing application.
     *
     * @param args command-line arguments; currently unused
     */
    public static void main(String[] args) {
        new HomeScreen();
    }
}
