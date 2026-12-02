package foodbridge.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Utility class for consistent date and time formatting, parsing, and validation.
 * Keeps business logic clean and avoids repeated date formatting boilerplate.
 */
public class DateUtils {

    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Returns the current date as a string in yyyy-MM-dd format.
     */
    public static String today() {
        return LocalDate.now().format(DATE_FORMATTER);
    }

    /**
     * Returns the current date-time as a string in yyyy-MM-dd HH:mm format.
     */
    public static String now() {
        return LocalDateTime.now().format(DATE_TIME_FORMATTER);
    }

    /**
     * Checks if a given expiry date string (yyyy-MM-dd) is in the past compared to today.
     *
     * @param dateString Expiry date to test
     * @return true if expired or invalid date format, false otherwise
     */
    public static boolean isExpired(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) {
            return true;
        }
        try {
            LocalDate date = LocalDate.parse(dateString.trim(), DATE_FORMATTER);
            return date.isBefore(LocalDate.now());
        } catch (DateTimeParseException e) {
            return true;
        }
    }

    /**
     * Validates whether a given string is a valid yyyy-MM-dd format.
     */
    public static boolean isValidDate(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) {
            return false;
        }
        try {
            LocalDate.parse(dateString.trim(), DATE_FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
