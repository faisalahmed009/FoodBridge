package foodbridge.model;

/**
 * Model representing an Administrator in the system.
 * Inherits all general user properties from User.
 */
public class Admin extends User {

    public Admin() {
        super();
        setRole("ADMIN");
    }

    public Admin(String id, String name, String email, String password, String phone, String address, String createdAt) {
        super(id, name, email, password, "ADMIN", phone, address, createdAt);
    }

    @Override
    public String getRoleSpecificDetails() {
        return "System Administrator - Full Access Rights";
    }
}
