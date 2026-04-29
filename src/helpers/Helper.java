package helpers;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;

/**
 * Utility methods for user input validation and date parsing.
 */
public class Helper {
    private static final int MIN_ALLOWED_YEAR = 1900;
    private static final int MAX_YEAR_OFFSET = 10;

    /**
     * Validates that a license plate matches the expected {@code ABC123} format.
     *
     * @param licensePlate value to validate
     * @return {@code true} when the value matches the required format; otherwise
     *         {@code false}
     */
    public static boolean licensePlateFormatCheck(String licensePlate) {
        if (licensePlate == null) {
            return false;
        }

        String normalized = licensePlate.trim();
        return normalized.matches("^[A-Za-z]{3}\\d{3}$");
    }

    /**
     * Checks whether text represents a valid date in {@code dd/MM/yyyy} format.
     *
     * @param dateText text to validate
     * @return {@code true} when the text parses as a valid supported date;
     *         otherwise {@code false}
     */
    public static boolean dateFormatCheck(String dateText) {
        return parseValidatedDate(dateText) != null;
    }

    /**
     * Parses a supported date in {@code dd/MM/yyyy} format.
     *
     * @param dateText text to parse
     * @return the parsed date, or {@code null} when the value is invalid or
     *         outside the supported year range
     */
    public static LocalDate parseValidatedDate(String dateText) {
        if (dateText == null) {
            return null;
        }

        String normalized = dateText.trim();
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                .withResolverStyle(ResolverStyle.STRICT);

        try {
            LocalDate parsedDate = LocalDate.parse(normalized, dateFormat);
            int maxAllowedYear = LocalDate.now().getYear() + MAX_YEAR_OFFSET;

            if (parsedDate.getYear() < MIN_ALLOWED_YEAR || parsedDate.getYear() > maxAllowedYear) {
                return null;
            }

            return parsedDate;
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Returns the supported year range used in validation messages.
     *
     * @return a human-readable year range message
     */
    public static String getDateYearRangeMessage() {
        return "Year must be between " + MIN_ALLOWED_YEAR + " and " + (LocalDate.now().getYear() + MAX_YEAR_OFFSET) + ".";
    }

    /**
     * Reads an integer from the console, repeating until valid input is entered.
     *
     * @param input scanner used to read console input
     * @param prompt prompt shown before each attempt
     * @param invalidMessage message shown after invalid input
     * @return the parsed integer value
     */
    public static int readInt(Scanner input, String prompt, String invalidMessage) {
        while (true) {
            System.out.println(prompt);
            String userInput = input.nextLine().trim();

            try {
                return Integer.parseInt(userInput);
            } catch (NumberFormatException e) {
                System.out.println(invalidMessage);
            }
        }
    }

    /**
     * Reads a non-negative integer from the console.
     *
     * @param input scanner used to read console input
     * @param prompt prompt shown before each attempt
     * @param invalidMessage message shown after invalid input
     * @return the first non-negative integer entered
     */
    public static int readNonNegativeInt(Scanner input, String prompt, String invalidMessage) {
        while (true) {
            int value = readInt(input, prompt, invalidMessage);
            if (value >= 0) {
                return value;
            }

            System.out.println("Value must be 0 or greater.");
        }
    }

    /**
     * Reads a non-negative decimal number from the console.
     *
     * @param input scanner used to read console input
     * @param prompt prompt shown before each attempt
     * @param invalidMessage message shown after invalid input
     * @return the first non-negative decimal value entered
     */
    public static double readNonNegativeDouble(Scanner input, String prompt, String invalidMessage) {
        while (true) {
            System.out.println(prompt);
            String userInput = input.nextLine().trim();

            try {
                double value = Double.parseDouble(userInput);
                if (value >= 0) {
                    return value;
                }

                System.out.println("Value must be 0 or greater.");
            } catch (NumberFormatException e) {
                System.out.println(invalidMessage);
            }
        }
    }
}
