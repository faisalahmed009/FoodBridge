package foodbridge.model;

/**
 * Model representing a surplus food donation entry.
 * Encapsulates all details regarding food type, quantity, dates, and allocation status.
 */
public class FoodDonation {
    private String id;
    private String donorId;
    private String donorName;
    private String foodName;
    private String category; // Cooked Food, Fruits, Vegetables, Bakery, Packaged Food, Other
    private double quantity;
    private String unit; // kg, servings, boxes, items
    private String description;
    private String pickupLocation;
    private String preparedDate;
    private String expiryDate;
    private String pickupInstructions;
    private String status; // AVAILABLE, RESERVED, COMPLETED, CANCELLED, EXPIRED
    private String createdAt;

    public FoodDonation() {
    }

    public FoodDonation(String id, String donorId, String donorName, String foodName, String category,
                        double quantity, String unit, String description, String pickupLocation,
                        String preparedDate, String expiryDate, String pickupInstructions,
                        String status, String createdAt) {
        this.id = id;
        this.donorId = donorId;
        this.donorName = donorName;
        this.foodName = foodName;
        this.category = category;
        this.quantity = quantity;
        this.unit = unit;
        this.description = description;
        this.pickupLocation = pickupLocation;
        this.preparedDate = preparedDate;
        this.expiryDate = expiryDate;
        this.pickupInstructions = pickupInstructions;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDonorId() {
        return donorId;
    }

    public void setDonorId(String donorId) {
        this.donorId = donorId;
    }

    public String getDonorName() {
        return donorName;
    }

    public void setDonorName(String donorName) {
        this.donorName = donorName;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public String getPreparedDate() {
        return preparedDate;
    }

    public void setPreparedDate(String preparedDate) {
        this.preparedDate = preparedDate;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getPickupInstructions() {
        return pickupInstructions;
    }

    public void setPickupInstructions(String pickupInstructions) {
        this.pickupInstructions = pickupInstructions;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
