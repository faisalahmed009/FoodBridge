package foodbridge.model;

/**
 * Model representing a Delivery Volunteer.
 * Extends User and encapsulates volunteer-specific fields like vehicle type.
 */
public class Volunteer extends User {
    private String vehicleType; // e.g. "Car", "Motorcycle", "Bicycle", "Van", "None"

    public Volunteer() {
        super();
        setRole("VOLUNTEER");
    }

    public Volunteer(String id, String name, String email, String password, String phone, String address, String vehicleType, String createdAt) {
        super(id, name, email, password, "VOLUNTEER", phone, address, createdAt);
        this.vehicleType = vehicleType;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    @Override
    public String getRoleSpecificDetails() {
        return "Volunteer Vehicle: " + (vehicleType != null ? vehicleType : "Standard Transport");
    }
}
