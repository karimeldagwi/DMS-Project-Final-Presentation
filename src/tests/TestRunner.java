package tests;

import tests.CalculationTests;
import tests.DatabaseIntegrationTests;
import tests.RepositoryTests;

/**
 * Entry point for running the application's non-JUnit test suites.
 */
public class TestRunner {
    /**
     * Runs the configured test suites and prints a summary.
     *
     * @param args command-line arguments; currently unused
     */
    public static void main(String[] args) {
        System.out.println("=== Running DMS Tests ===");
        System.out.println();
        TestSupport.reset();

        RepositoryTests.runAll();
        CalculationTests.runAll();
        if ("true".equalsIgnoreCase(System.getenv("DMS_RUN_DB_TESTS"))) {
            DatabaseIntegrationTests.runAll();
        }

        TestSupport.printSummary();
        System.out.println();
        System.out.println(TestSupport.allPassed() ? "=== Test Run Complete: PASS ===" : "=== Test Run Complete: FAIL ===");
    }
}
