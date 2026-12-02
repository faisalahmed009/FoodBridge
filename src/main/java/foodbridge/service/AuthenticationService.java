package foodbridge.service;

import foodbridge.model.*;
import foodbridge.repository.FileStorage;
import foodbridge.util.DateUtils;
import foodbridge.util.IDGenerator;
import foodbridge.util.PasswordUtil;

import java.util.Optional;
import java.util.regex.Pattern;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service managing user authentication, sessions, registration, and user listings.
 * Validates credentials, uniqueness of email addresses, and maintains current session.
 */
public class AuthenticationService {
    private final FileStorage storage;
    private final List<User> users;
    private final List<ActivityLog> activityLogs;
    private static final int MAX_LOG_ENTRIES = 1000;
    private User currentUser;
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s;]+@[^@\\s;]+\\.[^@\\s;]{2,}$");

    public AuthenticationService(FileStorage storage) {
        this.storage = storage;
        this.users = storage.loadUsers();
        this.activityLogs = storage.loadActivityLogs();
    }

    /**
     * Authenticates a user by email and password.
     */
    public synchronized User login(String email, String password) throws Exception {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new Exception("Email and password are required.");
        }

        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email.trim()) && PasswordUtil.matches(password, user.getPassword())) {
                if (!PasswordUtil.isHashed(user.getPassword())) {
                    // Transparently upgrade legacy plain-text passwords to salted hashes
                    user.setPassword(PasswordUtil.hash(password));
                    storage.saveUsers(users);
                }
                this.currentUser = user;
                logActivity(user.getId(), user.getName(), "USER_LOGIN", "Logged into system.");
                return user;
            }
        }
        throw new Exception("Invalid email or password.");
    }

    /**
     * Registers a new user with email uniqueness check.
     */
    public synchronized User register(String name, String email, String password, String role,
                                      String phone, String address, String roleSpecific) throws Exception {
        if (name == null || name.trim().isEmpty()) throw new Exception("Name is required.");
        if (email == null || !EMAIL.matcher(email.trim()).matches()) throw new Exception("Please enter a valid email address (e.g. name@example.com).");
        if (password == null || password.length() < 6) throw new Exception("Password must be at least 6 characters.");
        if (role == null || role.trim().isEmpty()) throw new Exception("Please select a role.");
        if (phone == null || phone.trim().isEmpty()) throw new Exception("Phone number is required.");
        if (address == null || address.trim().isEmpty()) throw new Exception("Address is required.");
        phone = phone.trim();
        address = address.trim();
        roleSpecific = roleSpecific == null ? "" : roleSpecific.trim();

        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) {
                throw new Exception("Email is already registered.");
            }
        }

        String hashed = PasswordUtil.hash(password);
        String id = IDGenerator.generate("USR");
        String now = DateUtils.now();
        User newUser;

        switch (role.toUpperCase()) {
            case "DONOR":
                newUser = new Donor(id, name.trim(), email.trim(), hashed, phone, address, roleSpecific, now);
                break;
            case "NGO":
                newUser = new NGO(id, name.trim(), email.trim(), hashed, phone, address, roleSpecific, now);
                break;
            case "VOLUNTEER":
                newUser = new Volunteer(id, name.trim(), email.trim(), hashed, phone, address, roleSpecific, now);
                break;
            default:
                throw new Exception("Invalid role selected.");
        }

        users.add(newUser);
        storage.saveUsers(users);
        logActivity(newUser.getId(), newUser.getName(), "USER_REGISTER", "Registered as " + role);
        return newUser;
    }

    public synchronized void logout() {
        if (currentUser != null) {
            logActivity(currentUser.getId(), currentUser.getName(), "USER_LOGOUT", "Logged out of system.");
            this.currentUser = null;
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public synchronized Optional<User> findUserById(String id) {
        if (id == null) return Optional.empty();
        return users.stream().filter(u -> u.getId().equalsIgnoreCase(id)).findFirst();
    }

    public synchronized List<User> getAllUsers() {
        return users;
    }

    public synchronized List<User> searchUsers(String query, String roleFilter) {
        return users.stream().filter(u -> {
            boolean matchesRole = roleFilter == null || roleFilter.equalsIgnoreCase("ALL") || u.getRole().equalsIgnoreCase(roleFilter);
            boolean matchesQuery = query == null || query.trim().isEmpty() ||
                    u.getName().toLowerCase().contains(query.toLowerCase()) ||
                    u.getEmail().toLowerCase().contains(query.toLowerCase()) ||
                    (u.getPhone() != null && u.getPhone().toLowerCase().contains(query.toLowerCase()));
            return matchesRole && matchesQuery;
        }).collect(Collectors.toList());
    }

    public synchronized void logActivity(String actorId, String actorName, String action, String details) {
        ActivityLog log = new ActivityLog(
                IDGenerator.generate("ACT"),
                DateUtils.now(),
                actorId,
                actorName,
                action,
                details
        );
        activityLogs.add(0, log);
        while (activityLogs.size() > MAX_LOG_ENTRIES) activityLogs.remove(activityLogs.size() - 1);
        storage.saveActivityLogs(activityLogs);
    }

    public synchronized List<ActivityLog> getActivityLogs() {
        return activityLogs;
    }
}
