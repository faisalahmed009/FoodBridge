package foodbridge.model;

/**
 * Model representing a Non-Governmental Organization (NGO).
 * Extends User and encapsulates NGO-specific attributes like official registration number.
 */
public class NGO extends User {
    private String registrationNumber; // Official legal registration or license number

    public NGO() {
        super();
        setRole("NGO");
    }

    public NGO(String id, String name, String email, String password, String phone, String address, String registrationNumber, String createdAt) {
        super(id, name, email, password, "NGO", phone, address, createdAt);
        this.registrationNumber = registrationNumber;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    @Override
    public String getRoleSpecificDetails() {
        return "NGO Registration No: " + (registrationNumber != null ? registrationNumber : "N/A");
    }
}
