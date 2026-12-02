package foodbridge.model;

/**
 * Model representing a Food Donor (e.g., Restaurant, Supermarket, Individual).
 * Extends User and encapsulates donor-specific attributes like business/organization type.
 */
public class Donor extends User {
    private String organizationType; // e.g. "Restaurant", "Supermarket", "Bakery", "Individual"

    public Donor() {
        super();
        setRole("DONOR");
    }

    public Donor(String id, String name, String email, String password, String phone, String address, String organizationType, String createdAt) {
        super(id, name, email, password, "DONOR", phone, address, createdAt);
        this.organizationType = organizationType;
    }

    public String getOrganizationType() {
        return organizationType;
    }

    public void setOrganizationType(String organizationType) {
        this.organizationType = organizationType;
    }

    @Override
    public String getRoleSpecificDetails() {
        return "Donor Organization Type: " + (organizationType != null ? organizationType : "Individual");
    }
}
