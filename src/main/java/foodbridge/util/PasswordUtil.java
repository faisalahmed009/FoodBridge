package foodbridge.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Salted SHA-256 password hashing (JDK only, no external libraries).
 * Stored format: {@code $sha256$<salt>$<hash>}. Anything not in that format is treated as a
 * legacy plain-text password so existing data files keep working and get upgraded on login.
 */
public final class PasswordUtil {
    private static final String PREFIX = "$sha256$";
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {}

    public static String hash(String password) {
        byte[] salt = new byte[12];
        RANDOM.nextBytes(salt);
        String saltStr = Base64.getUrlEncoder().withoutPadding().encodeToString(salt);
        return PREFIX + saltStr + "$" + digest(saltStr, password);
    }

    public static boolean isHashed(String stored) {
        return stored != null && stored.startsWith(PREFIX);
    }

    public static boolean matches(String password, String stored) {
        if (password == null || stored == null) return false;
        if (!isHashed(stored)) return stored.equals(password); // legacy plain-text
        String[] parts = stored.substring(PREFIX.length()).split("\\$", -1);
        return parts.length == 2 && MessageDigest.isEqual(
                digest(parts[0], password).getBytes(StandardCharsets.UTF_8),
                parts[1].getBytes(StandardCharsets.UTF_8));
    }

    private static String digest(String salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] out = md.digest((salt + ":" + password).getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(out);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
