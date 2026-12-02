package foodbridge.model;

/**
 * Model representing a delivery dispatch mission.
 * Created when a donor approves an NGO request, then picked up and completed by a volunteer.
 */
public class Delivery {
    private String id;
    private String requestId;
    private String donationId;
    private String foodName;
    private String ngoName;
    private String volunteerId; // Empty or ID of assigned volunteer
    private String volunteerName;
    private String pickupLocation;
    private String deliveryLocation;
    private String status; // AVAILABLE, ASSIGNED, PICKED_UP, IN_TRANSIT, DELIVERED, CANCELLED
    private String assignedDate;
    private String completedDate;
    private String notes;

    public Delivery() {
    }

    public Delivery(String id, String requestId, String donationId, String foodName, String ngoName,
                    String volunteerId, String volunteerName, String pickupLocation, String deliveryLocation,
                    String status, String assignedDate, String completedDate, String notes) {
        this.id = id;
        this.requestId = requestId;
        this.donationId = donationId;
        this.foodName = foodName;
        this.ngoName = ngoName;
        this.volunteerId = volunteerId;
        this.volunteerName = volunteerName;
        this.pickupLocation = pickupLocation;
        this.deliveryLocation = deliveryLocation;
        this.status = status;
        this.assignedDate = assignedDate;
        this.completedDate = completedDate;
        this.notes = notes;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getDonationId() {
        return donationId;
    }

    public void setDonationId(String donationId) {
        this.donationId = donationId;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getNgoName() {
        return ngoName;
    }

    public void setNgoName(String ngoName) {
        this.ngoName = ngoName;
    }

    public String getVolunteerId() {
        return volunteerId;
    }

    public void setVolunteerId(String volunteerId) {
        this.volunteerId = volunteerId;
    }

    public String getVolunteerName() {
        return volunteerName;
    }

    public void setVolunteerName(String volunteerName) {
        this.volunteerName = volunteerName;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public String getDeliveryLocation() {
        return deliveryLocation;
    }

    public void setDeliveryLocation(String deliveryLocation) {
        this.deliveryLocation = deliveryLocation;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAssignedDate() {
        return assignedDate;
    }

    public void setAssignedDate(String assignedDate) {
        this.assignedDate = assignedDate;
    }

    public String getCompletedDate() {
        return completedDate;
    }

    public void setCompletedDate(String completedDate) {
        this.completedDate = completedDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
