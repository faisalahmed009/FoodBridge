package foodbridge.util;

import java.util.UUID;

/**
 * Utility class to generate unique, human-readable IDs for application entities.
 * Demonstrates static utility methods and clean identifier formatting.
 */
public class IDGenerator {

    /**
     * Generates a unique ID with a specified prefix.
     * Example: generate("DON") returns "DON-a1b2c3d4"
     *
     * @param prefix Prefix indicating entity type (e.g., USR, DON, REQ)
     * @return Formatted unique identifier
     */
    public static String generate(String prefix) {
        String randomPart = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return prefix + "-" + randomPart;
    }
}
