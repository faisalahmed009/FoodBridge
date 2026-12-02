package foodbridge.model;

/**
 * Model representing an NGO's request for a specific food donation.
 * Tracks quantity requested, workflow status, and NGO notes.
 */
public class DonationRequest {
    private String id;
    private String donationId;
    private String foodName;
    private String ngoId;
    private String ngoName;
    private double quantityRequested;
    private String status; // PENDING, APPROVED, REJECTED, CANCELLED, COMPLETED
    private String requestDate;
    private String notes;

    public DonationRequest() {
    }

    public DonationRequest(String id, String donationId, String foodName, String ngoId, String ngoName,
                           double quantityRequested, String status, String requestDate, String notes) {
        this.id = id;
        this.donationId = donationId;
        this.foodName = foodName;
        this.ngoId = ngoId;
        this.ngoName = ngoName;
        this.quantityRequested = quantityRequested;
        this.status = status;
        this.requestDate = requestDate;
        this.notes = notes;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getNgoId() {
        return ngoId;
    }

    public void setNgoId(String ngoId) {
        this.ngoId = ngoId;
    }

    public String getNgoName() {
        return ngoName;
    }

    public void setNgoName(String ngoName) {
        this.ngoName = ngoName;
    }

    public double getQuantityRequested() {
        return quantityRequested;
    }

    public void setQuantityRequested(double quantityRequested) {
        this.quantityRequested = quantityRequested;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(String requestDate) {
        this.requestDate = requestDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
