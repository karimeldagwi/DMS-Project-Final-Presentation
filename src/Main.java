import java.util.Scanner;

import repository.VehicleMaintenanceDao;
import repository.VehicleMaintenanceRepository;

/**
 * Application entry point for the vehicle maintenance data manager.
 * <p>
 * This class starts the console-based menu loop and routes user actions to the
 * repository layer.
 */
public class Main {
    /**
     * Starts the console application, initializes the repository, and processes
     * menu selections until the user exits.
     *
     * @param args command-line arguments; currently unused
     */
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        VehicleMaintenanceRepository repository;
        try {
            repository = new VehicleMaintenanceRepository(new VehicleMaintenanceDao());
        } catch (RuntimeException exception) {
            System.out.println("ERROR: " + exception.getMessage());
            input.close();
            return;
        }

        boolean running = true;
        while (running) {
            displayMenu();
            System.out.print("Choose an option: ");
            String choice = input.nextLine().trim();

            switch (choice) {
                case "1":
                    runRepositoryAction(() -> repository.addRecord(input));
                    break;
                case "2":
                    runRepositoryAction(() -> repository.deleteRecord(input));
                    break;
                case "3":
                    runRepositoryAction(() -> repository.updateRecord(input));
                    break;
                case "4":
                    runRepositoryAction(() -> repository.searchRecords(input));
                    break;
                case "5":
                    runRepositoryAction(() -> repository.filterRecords(input));
                    break;
                case "6":
                    runRepositoryAction(() -> repository.generateReport());
                    break;
                case "7":
                    runRepositoryAction(() -> repository.getAllRecords());
                    break;
                case "8":
                    running = false;
                    System.out.println("Good Bye!");
                    break;
                default:
                    System.out.println("Invalid option. Choose 1-8.");
            }
            System.out.println();
        }

        input.close();
    }

    /**
     * Prints the available console menu options.
     */
    public static void displayMenu() {
        System.out.println("==== DMS Menu ====");
        System.out.println("1) Add record");
        System.out.println("2) Remove record");
        System.out.println("3) Update record");
        System.out.println("4) Search records");
        System.out.println("5) Filter records");
        System.out.println("6) Generate report");
        System.out.println("7) Print all records");
        System.out.println("8) Exit");
        System.out.println("==================");
    }

    private static void runRepositoryAction(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            System.out.println("ERROR: " + exception.getMessage());
        }
    }
}
