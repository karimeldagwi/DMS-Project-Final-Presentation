package tests;

/**
 * Entry point for running only the database integration test suite.
 */
public class DatabaseTestRunner {
    /**
     * Runs the database-only test suite and prints a summary.
     *
     * @param args command-line arguments; currently unused
     */
    public static void main(String[] args) {
        System.out.println("=== Running DMS Database Tests ===");
        System.out.println();
        TestSupport.reset();

        DatabaseIntegrationTests.runAll();

        TestSupport.printSummary();
        System.out.println();
        System.out.println(TestSupport.allPassed()
                ? "=== Database Test Run Complete: PASS ==="
                : "=== Database Test Run Complete: FAIL ===");
    }
}
