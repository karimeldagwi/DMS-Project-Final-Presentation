package tests;

/**
 * Shared helpers for the project's lightweight console-based test suites.
 */
public class TestSupport {
    private static int passed = 0;
    private static int failed = 0;

    /**
     * Resets pass and fail counters for a new test run.
     */
    public static void reset() {
        passed = 0;
        failed = 0;
    }

    /**
     * Records and prints the result of a test assertion.
     *
     * @param testName name shown in the output
     * @param condition assertion result
     */
    public static void assertTrue(String testName, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS: " + testName);
        } else {
            failed++;
            System.out.println("FAIL: " + testName);
        }
    }

    /**
     * Prints the current test summary counts.
     */
    public static void printSummary() {
        System.out.println();
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
    }

    /**
     * Returns whether all executed tests passed.
     *
     * @return {@code true} when no failures have been recorded
     */
    public static boolean allPassed() {
        return failed == 0;
    }
}
