package foodbridge.model;

/**
 * Abstract base class representing a generic user in the FoodBridge system.
 * Demonstrates Core OOP Principles:
 * - Abstraction: Cannot be instantiated directly; provides common template.
 * - Encapsulation: All fields are private, accessed via public getters and setters.
 * - Polymorphism: Defines abstract method getRoleSpecificDetails() overridden by subclasses.
 */
public abstract class User {
    private String id;
    private String name;
    private String email;
    private String password;
    private String role; // "ADMIN", "DONOR", "NGO", "VOLUNTEER"
    private String phone;
    private String address;
    private String createdAt;

    /**
     * Default constructor for serialization/reflection.
     */
    public User() {
    }

    /**
     * Parameterized constructor initializing common user attributes.
     */
    public User(String id, String name, String email, String password, String role, String phone, String address, String createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.phone = phone;
        this.address = address;
        this.createdAt = createdAt;
    }

    // Abstract method demonstrating polymorphism - implemented differently by each role
    public abstract String getRoleSpecificDetails();

    // Getters and Setters (Encapsulation)
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return name + " (" + role + ") - " + email;
    }
}
