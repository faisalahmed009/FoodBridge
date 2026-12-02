package foodbridge.service;

import foodbridge.model.FoodDonation;
import foodbridge.model.User;
import foodbridge.repository.FileStorage;
import foodbridge.util.DateUtils;
import foodbridge.util.IDGenerator;

import java.util.List;
import java.util.function.Consumer;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service managing food donation lifecycle.
 * Handles creation, status changes, expiry validation, editing, and searches.
 */
public class DonationService {
    private final FileStorage storage;
    private final NotificationService notificationService;
    private final AuthenticationService authService;
    private final List<FoodDonation> donations;
    private Consumer<FoodDonation> removalListener = d -> {};

    public DonationService(FileStorage storage, NotificationService notificationService, AuthenticationService authService) {
        this.storage = storage;
        this.notificationService = notificationService;
        this.authService = authService;
        this.donations = storage.loadDonations();
        checkAndRefreshExpiry();
    }

    /** Lets other services react when a donation is deleted (e.g. cancel its pending requests). */
    public void setRemovalListener(Consumer<FoodDonation> listener) {
        this.removalListener = listener != null ? listener : d -> {};
    }

    /**
     * Checks if any donation has expired and marks it accordingly.
     */
    public synchronized void checkAndRefreshExpiry() {
        boolean changed = false;
        for (FoodDonation d : donations) {
            if ("AVAILABLE".equalsIgnoreCase(d.getStatus()) && DateUtils.isExpired(d.getExpiryDate())) {
                d.setStatus("EXPIRED");
                changed = true;
            }
        }
        if (changed) {
            storage.saveDonations(donations);
        }
    }

    /**
     * Creates a new donation entry.
     */
    public synchronized FoodDonation createDonation(User donor, String foodName, String category,
                                                   double quantity, String unit, String description,
                                                   String pickupLocation, String preparedDate,
                                                   String expiryDate, String instructions) throws Exception {
        if (foodName == null || foodName.trim().isEmpty()) throw new Exception("Food name is required.");
        if (quantity <= 0) throw new Exception("Quantity must be greater than zero.");
        if (expiryDate == null || !DateUtils.isValidDate(expiryDate)) throw new Exception("Please pick a valid expiry date.");
        if (DateUtils.isExpired(expiryDate)) throw new Exception("Expiry date cannot be in the past.");
        if (preparedDate != null && DateUtils.isValidDate(preparedDate)
                && java.time.LocalDate.parse(preparedDate.trim()).isAfter(java.time.LocalDate.parse(expiryDate.trim())))
            throw new Exception("Prepared date cannot be after the expiry date.");
        if (pickupLocation == null || pickupLocation.trim().isEmpty()) {
            pickupLocation = donor.getAddress();
        }
        if (pickupLocation == null || pickupLocation.trim().isEmpty()) throw new Exception("Pickup location is required.");

        String id = IDGenerator.generate("DON");
        FoodDonation donation = new FoodDonation(
                id,
                donor.getId(),
                donor.getName(),
                foodName.trim(),
                category,
                quantity,
                unit,
                description != null ? description.trim() : "",
                pickupLocation.trim(),
                (preparedDate != null && !preparedDate.trim().isEmpty()) ? preparedDate.trim() : DateUtils.today(),
                expiryDate.trim(),
                instructions != null ? instructions.trim() : "",
                "AVAILABLE",
                DateUtils.now()
        );

        donations.add(0, donation);
        storage.saveDonations(donations);

        notificationService.sendNotification(donor.getId(), "Donation Listed",
                "Your donation '" + foodName + "' (" + quantity + " " + unit + ") is now available.");
        authService.logActivity(donor.getId(), donor.getName(), "DONATION_CREATED",
                "Created donation: " + foodName + " (" + quantity + " " + unit + ")");

        return donation;
    }

    /**
     * Validates and applies edits to an existing donation. Nothing is modified unless every check passes.
     */
    public synchronized void updateDonation(String donationId, User donor, String foodName, double quantity,
                                            String pickupLocation, String description, String instructions) throws Exception {
        FoodDonation donation = findById(donationId).orElseThrow(() -> new Exception("Donation not found."));
        if (!donation.getDonorId().equals(donor.getId()) && !"ADMIN".equalsIgnoreCase(donor.getRole())) {
            throw new Exception("You do not have permission to edit this donation.");
        }
        if (!"AVAILABLE".equalsIgnoreCase(donation.getStatus())) {
            throw new Exception("Only AVAILABLE donations can be edited (current status: " + donation.getStatus() + ").");
        }
        if (foodName == null || foodName.trim().isEmpty()) throw new Exception("Food name is required.");
        if (quantity <= 0) throw new Exception("Quantity must be greater than zero.");
        if (pickupLocation == null || pickupLocation.trim().isEmpty()) throw new Exception("Pickup location is required.");

        donation.setFoodName(foodName.trim());
        donation.setQuantity(quantity);
        donation.setPickupLocation(pickupLocation.trim());
        donation.setDescription(description == null ? "" : description.trim());
        donation.setPickupInstructions(instructions == null ? "" : instructions.trim());

        storage.saveDonations(donations);
        authService.logActivity(donor.getId(), donor.getName(), "DONATION_UPDATED",
                "Updated donation details: " + donation.getFoodName());
    }

    /** Persists a status change made by another service (reserve, complete...). */
    public synchronized void setStatus(String donationId, String status) {
        findById(donationId).ifPresent(d -> {
            d.setStatus(status);
            storage.saveDonations(donations);
        });
    }

    /**
     * Deletes a donation if it is in AVAILABLE or CANCELLED status.
     */
    public synchronized void deleteDonation(String donationId, User donor) throws Exception {
        FoodDonation target = findById(donationId)
                .orElseThrow(() -> new Exception("Donation not found."));

        if (!target.getDonorId().equals(donor.getId()) && !"ADMIN".equalsIgnoreCase(donor.getRole())) {
            throw new Exception("You do not have permission to delete this donation.");
        }

        if ("RESERVED".equalsIgnoreCase(target.getStatus())) {
            throw new Exception("Cannot delete a donation with an active reservation.");
        }
        if ("COMPLETED".equalsIgnoreCase(target.getStatus())) {
            throw new Exception("Completed donations are kept as part of the delivery history and cannot be deleted.");
        }

        donations.remove(target);
        removalListener.accept(target);
        storage.saveDonations(donations);
        authService.logActivity(donor.getId(), donor.getName(), "DONATION_DELETED",
                "Deleted donation: " + target.getFoodName());
    }

    public synchronized Optional<FoodDonation> findById(String id) {
        return donations.stream().filter(d -> d.getId().equalsIgnoreCase(id)).findFirst();
    }

    public synchronized List<FoodDonation> getAllDonations() {
        checkAndRefreshExpiry();
        return donations;
    }

    public synchronized List<FoodDonation> getDonationsByDonor(String donorId) {
        checkAndRefreshExpiry();
        return donations.stream()
                .filter(d -> d.getDonorId().equalsIgnoreCase(donorId))
                .collect(Collectors.toList());
    }

    public synchronized List<FoodDonation> getAvailableDonations() {
        checkAndRefreshExpiry();
        return donations.stream()
                .filter(d -> "AVAILABLE".equalsIgnoreCase(d.getStatus()))
                .collect(Collectors.toList());
    }

    public synchronized List<FoodDonation> searchDonations(String query, String category, String status) {
        checkAndRefreshExpiry();
        return donations.stream().filter(d -> {
            boolean matchesCategory = category == null || category.equalsIgnoreCase("ALL") || d.getCategory().equalsIgnoreCase(category);
            boolean matchesStatus = status == null || status.equalsIgnoreCase("ALL") || d.getStatus().equalsIgnoreCase(status);
            boolean matchesQuery = query == null || query.trim().isEmpty() ||
                    d.getFoodName().toLowerCase().contains(query.toLowerCase()) ||
                    d.getPickupLocation().toLowerCase().contains(query.toLowerCase()) ||
                    d.getDonorName().toLowerCase().contains(query.toLowerCase());
            return matchesCategory && matchesStatus && matchesQuery;
        }).collect(Collectors.toList());
    }
}
