package foodbridge.repository;

import foodbridge.model.*;
import foodbridge.util.DateUtils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository layer class managing file-based local persistence.
 * Reads and writes data to plain text files using a safe delimiter ';;'.
 * Automatically creates the 'data' directory and files if they do not exist.
 */
public class FileStorage {

    private static final String DATA_DIR = "data";
    private static final String DELIMITER = ";;";

    private static final String USERS_FILE = DATA_DIR + File.separator + "users.txt";
    private static final String DONATIONS_FILE = DATA_DIR + File.separator + "donations.txt";
    private static final String REQUESTS_FILE = DATA_DIR + File.separator + "requests.txt";
    private static final String DELIVERIES_FILE = DATA_DIR + File.separator + "deliveries.txt";
    private static final String COMPLAINTS_FILE = DATA_DIR + File.separator + "complaints.txt";
    private static final String NOTIFICATIONS_FILE = DATA_DIR + File.separator + "notifications.txt";
    private static final String ACTIVITY_FILE = DATA_DIR + File.separator + "activity_log.txt";

    public FileStorage() {
        initStorage();
    }

    /**
     * Ensures data directory and required files exist on startup.
     */
    private void initStorage() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            ensureFileExists(USERS_FILE);
            ensureFileExists(DONATIONS_FILE);
            ensureFileExists(REQUESTS_FILE);
            ensureFileExists(DELIVERIES_FILE);
            ensureFileExists(COMPLAINTS_FILE);
            ensureFileExists(NOTIFICATIONS_FILE);
            ensureFileExists(ACTIVITY_FILE);
        } catch (IOException e) {
            System.err.println("Error initializing storage directory: " + e.getMessage());
        }
    }

    private void ensureFileExists(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            Files.createFile(path);
        }
    }

    /**
     * Escapes a field so it can never collide with the ';;' delimiter or line breaks.
     * Unlike simple stripping this is lossless: decode() restores the exact original text
     * (important for passwords and free-text notes containing ';' characters).
     */
    private String sanitize(String input) {
        if (input == null) return "";
        return input.replace("%", "%25").replace(";", "%3B").replace("\n", "%0A").replace("\r", "%0D");
    }

    private String decode(String input) {
        if (input == null || input.indexOf('%') < 0) return input;
        return input.replace("%3B", ";").replace("%0A", "\n").replace("%0D", "\r").replace("%25", "%");
    }

    /** Splits a stored line into decoded fields. */
    private String[] split(String line) {
        String[] parts = line.split(DELIMITER, -1);
        for (int i = 0; i < parts.length; i++) parts[i] = decode(parts[i]);
        return parts;
    }

    /**
     * Opens a writer that writes to a temp file and atomically swaps it in on close,
     * so a crash mid-save can never leave a half-written (corrupt) data file.
     */
    private BufferedWriter open(String file) throws IOException {
        final Path target = Paths.get(file);
        final Path tmp = Paths.get(file + ".tmp");
        return new BufferedWriter(new OutputStreamWriter(Files.newOutputStream(tmp), StandardCharsets.UTF_8)) {
            private boolean closed = false;
            @Override
            public void close() throws IOException {
                if (closed) return;
                closed = true;
                super.close();
                try {
                    Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        };
    }

    // ==========================================
    // USER STORAGE (Demonstrates Polymorphism)
    // ==========================================

    public List<User> loadUsers() {
        List<User> list = new ArrayList<>();
        File file = new File(USERS_FILE);
        if (!file.exists()) return list;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = split(line);
                if (parts.length >= 8) {
                    String id = parts[0];
                    String name = parts[1];
                    String email = parts[2];
                    String password = parts[3];
                    String role = parts[4];
                    String phone = parts[5];
                    String address = parts[6];
                    String createdAt = parts[7];
                    String roleSpecific = parts.length > 8 ? parts[8] : "";

                    User user;
                    switch (role.toUpperCase()) {
                        case "ADMIN":
                            user = new Admin(id, name, email, password, phone, address, createdAt);
                            break;
                        case "DONOR":
                            user = new Donor(id, name, email, password, phone, address, roleSpecific, createdAt);
                            break;
                        case "NGO":
                            user = new NGO(id, name, email, password, phone, address, roleSpecific, createdAt);
                            break;
                        case "VOLUNTEER":
                            user = new Volunteer(id, name, email, password, phone, address, roleSpecific, createdAt);
                            break;
                        default:
                            continue;
                    }
                    list.add(user);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }

        // Seed default Admin if not present
        boolean adminExists = list.stream().anyMatch(u -> "admin@foodbridge.local".equalsIgnoreCase(u.getEmail()));
        if (!adminExists) {
            Admin defaultAdmin = new Admin("USR-ADMIN", "System Administrator", "admin@foodbridge.local",
                    "Admin@123", "+1234567890", "FoodBridge HQ", DateUtils.now());
            list.add(0, defaultAdmin);
            saveUsers(list);
        }

        return list;
    }

    public void saveUsers(List<User> users) {
        try (BufferedWriter writer = open(USERS_FILE)) {
            for (User u : users) {
                String roleSpecific = "";
                if (u instanceof Donor) {
                    roleSpecific = ((Donor) u).getOrganizationType();
                } else if (u instanceof NGO) {
                    roleSpecific = ((NGO) u).getRegistrationNumber();
                } else if (u instanceof Volunteer) {
                    roleSpecific = ((Volunteer) u).getVehicleType();
                }

                String line = String.join(DELIMITER,
                        sanitize(u.getId()),
                        sanitize(u.getName()),
                        sanitize(u.getEmail()),
                        sanitize(u.getPassword()),
                        sanitize(u.getRole()),
                        sanitize(u.getPhone()),
                        sanitize(u.getAddress()),
                        sanitize(u.getCreatedAt()),
                        sanitize(roleSpecific)
                );
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }

    // ==========================================
    // FOOD DONATIONS STORAGE
    // ==========================================

    public List<FoodDonation> loadDonations() {
        List<FoodDonation> list = new ArrayList<>();
        File file = new File(DONATIONS_FILE);
        if (!file.exists()) return list;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = split(line);
                if (parts.length >= 14) {
                    double qty = 0.0;
                    try {
                        qty = Double.parseDouble(parts[5]);
                    } catch (NumberFormatException ignored) {}

                    FoodDonation d = new FoodDonation(
                            parts[0], parts[1], parts[2], parts[3], parts[4],
                            qty, parts[6], parts[7], parts[8], parts[9],
                            parts[10], parts[11], parts[12], parts[13]
                    );
                    list.add(d);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading donations: " + e.getMessage());
        }
        return list;
    }

    public void saveDonations(List<FoodDonation> donations) {
        try (BufferedWriter writer = open(DONATIONS_FILE)) {
            for (FoodDonation d : donations) {
                String line = String.join(DELIMITER,
                        sanitize(d.getId()),
                        sanitize(d.getDonorId()),
                        sanitize(d.getDonorName()),
                        sanitize(d.getFoodName()),
                        sanitize(d.getCategory()),
                        String.valueOf(d.getQuantity()),
                        sanitize(d.getUnit()),
                        sanitize(d.getDescription()),
                        sanitize(d.getPickupLocation()),
                        sanitize(d.getPreparedDate()),
                        sanitize(d.getExpiryDate()),
                        sanitize(d.getPickupInstructions()),
                        sanitize(d.getStatus()),
                        sanitize(d.getCreatedAt())
                );
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving donations: " + e.getMessage());
        }
    }

    // ==========================================
    // DONATION REQUESTS STORAGE
    // ==========================================

    public List<DonationRequest> loadRequests() {
        List<DonationRequest> list = new ArrayList<>();
        File file = new File(REQUESTS_FILE);
        if (!file.exists()) return list;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = split(line);
                if (parts.length >= 9) {
                    double qty = 0.0;
                    try {
                        qty = Double.parseDouble(parts[5]);
                    } catch (NumberFormatException ignored) {}

                    DonationRequest r = new DonationRequest(
                            parts[0], parts[1], parts[2], parts[3], parts[4],
                            qty, parts[6], parts[7], parts[8]
                    );
                    list.add(r);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading requests: " + e.getMessage());
        }
        return list;
    }

    public void saveRequests(List<DonationRequest> requests) {
        try (BufferedWriter writer = open(REQUESTS_FILE)) {
            for (DonationRequest r : requests) {
                String line = String.join(DELIMITER,
                        sanitize(r.getId()),
                        sanitize(r.getDonationId()),
                        sanitize(r.getFoodName()),
                        sanitize(r.getNgoId()),
                        sanitize(r.getNgoName()),
                        String.valueOf(r.getQuantityRequested()),
                        sanitize(r.getStatus()),
                        sanitize(r.getRequestDate()),
                        sanitize(r.getNotes())
                );
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving requests: " + e.getMessage());
        }
    }

    // ==========================================
    // DELIVERIES STORAGE
    // ==========================================

    public List<Delivery> loadDeliveries() {
        List<Delivery> list = new ArrayList<>();
        File file = new File(DELIVERIES_FILE);
        if (!file.exists()) return list;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = split(line);
                if (parts.length >= 12) {
                    Delivery d = new Delivery(
                            parts[0], parts[1], parts[2], parts[3], parts[4],
                            parts[5], parts[6], parts[7], parts[8], parts[9],
                            parts[10], parts.length > 11 ? parts[11] : "",
                            parts.length > 12 ? parts[12] : ""
                    );
                    list.add(d);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading deliveries: " + e.getMessage());
        }
        return list;
    }

    public void saveDeliveries(List<Delivery> deliveries) {
        try (BufferedWriter writer = open(DELIVERIES_FILE)) {
            for (Delivery d : deliveries) {
                String line = String.join(DELIMITER,
                        sanitize(d.getId()),
                        sanitize(d.getRequestId()),
                        sanitize(d.getDonationId()),
                        sanitize(d.getFoodName()),
                        sanitize(d.getNgoName()),
                        sanitize(d.getVolunteerId()),
                        sanitize(d.getVolunteerName()),
                        sanitize(d.getPickupLocation()),
                        sanitize(d.getDeliveryLocation()),
                        sanitize(d.getStatus()),
                        sanitize(d.getAssignedDate()),
                        sanitize(d.getCompletedDate()),
                        sanitize(d.getNotes())
                );
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving deliveries: " + e.getMessage());
        }
    }

    // ==========================================
    // COMPLAINTS STORAGE
    // ==========================================

    public List<Complaint> loadComplaints() {
        List<Complaint> list = new ArrayList<>();
        File file = new File(COMPLAINTS_FILE);
        if (!file.exists()) return list;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = split(line);
                if (parts.length >= 9) {
                    Complaint c = new Complaint(
                            parts[0], parts[1], parts[2], parts[3], parts[4],
                            parts[5], parts[6], parts[7], parts[8]
                    );
                    list.add(c);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading complaints: " + e.getMessage());
        }
        return list;
    }

    public void saveComplaints(List<Complaint> complaints) {
        try (BufferedWriter writer = open(COMPLAINTS_FILE)) {
            for (Complaint c : complaints) {
                String line = String.join(DELIMITER,
                        sanitize(c.getId()),
                        sanitize(c.getUserId()),
                        sanitize(c.getUserName()),
                        sanitize(c.getUserRole()),
                        sanitize(c.getTitle()),
                        sanitize(c.getDescription()),
                        sanitize(c.getSubmissionDate()),
                        sanitize(c.getStatus()),
                        sanitize(c.getAdminRemarks())
                );
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving complaints: " + e.getMessage());
        }
    }

    // ==========================================
    // NOTIFICATIONS STORAGE
    // ==========================================

    public List<Notification> loadNotifications() {
        List<Notification> list = new ArrayList<>();
        File file = new File(NOTIFICATIONS_FILE);
        if (!file.exists()) return list;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = split(line);
                if (parts.length >= 6) {
                    boolean read = Boolean.parseBoolean(parts[5]);
                    Notification n = new Notification(
                            parts[0], parts[1], parts[2], parts[3], parts[4], read
                    );
                    list.add(n);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading notifications: " + e.getMessage());
        }
        return list;
    }

    public void saveNotifications(List<Notification> notifications) {
        try (BufferedWriter writer = open(NOTIFICATIONS_FILE)) {
            for (Notification n : notifications) {
                String line = String.join(DELIMITER,
                        sanitize(n.getId()),
                        sanitize(n.getUserId()),
                        sanitize(n.getTitle()),
                        sanitize(n.getMessage()),
                        sanitize(n.getTimestamp()),
                        String.valueOf(n.isRead())
                );
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving notifications: " + e.getMessage());
        }
    }

    // ==========================================
    // ACTIVITY LOG STORAGE
    // ==========================================

    public List<ActivityLog> loadActivityLogs() {
        List<ActivityLog> list = new ArrayList<>();
        File file = new File(ACTIVITY_FILE);
        if (!file.exists()) return list;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = split(line);
                if (parts.length >= 6) {
                    ActivityLog a = new ActivityLog(
                            parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]
                    );
                    list.add(a);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading activity logs: " + e.getMessage());
        }
        return list;
    }

    public void saveActivityLogs(List<ActivityLog> logs) {
        try (BufferedWriter writer = open(ACTIVITY_FILE)) {
            for (ActivityLog a : logs) {
                String line = String.join(DELIMITER,
                        sanitize(a.getId()),
                        sanitize(a.getTimestamp()),
                        sanitize(a.getActorId()),
                        sanitize(a.getActorName()),
                        sanitize(a.getAction()),
                        sanitize(a.getDetails())
                );
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving activity logs: " + e.getMessage());
        }
    }
}
