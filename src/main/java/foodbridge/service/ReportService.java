package foodbridge.service;

import foodbridge.model.FoodDonation;
import foodbridge.model.User;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service aggregating business metrics, system analytics, and administrative reports.
 * Used to supply statistics to dashboard cards, summary tables, and reports view.
 */
public class ReportService {
    private final AuthenticationService authService;
    private final DonationService donationService;
    private final RequestService requestService;
    private final DeliveryService deliveryService;
    private final ComplaintService complaintService;

    public ReportService(AuthenticationService authService, DonationService donationService,
                         RequestService requestService, DeliveryService deliveryService,
                         ComplaintService complaintService) {
        this.authService = authService;
        this.donationService = donationService;
        this.requestService = requestService;
        this.deliveryService = deliveryService;
        this.complaintService = complaintService;
    }

    public int getTotalUsers() {
        return authService.getAllUsers().size();
    }

    public int getTotalDonors() {
        return (int) authService.getAllUsers().stream().filter(u -> "DONOR".equalsIgnoreCase(u.getRole())).count();
    }

    public int getTotalNGOs() {
        return (int) authService.getAllUsers().stream().filter(u -> "NGO".equalsIgnoreCase(u.getRole())).count();
    }

    public int getTotalVolunteers() {
        return (int) authService.getAllUsers().stream().filter(u -> "VOLUNTEER".equalsIgnoreCase(u.getRole())).count();
    }

    public int getTotalDonations() {
        return donationService.getAllDonations().size();
    }

    public int getAvailableDonations() {
        return donationService.getAvailableDonations().size();
    }

    public int getApprovedDonations() {
        return (int) donationService.getAllDonations().stream().filter(d -> "RESERVED".equalsIgnoreCase(d.getStatus())).count();
    }

    public int getCompletedDonations() {
        return (int) donationService.getAllDonations().stream().filter(d -> "COMPLETED".equalsIgnoreCase(d.getStatus())).count();
    }

    public int getExpiredDonations() {
        return (int) donationService.getAllDonations().stream().filter(d -> "EXPIRED".equalsIgnoreCase(d.getStatus())).count();
    }

    public int getPendingRequests() {
        return (int) requestService.getAllRequests().stream().filter(r -> "PENDING".equalsIgnoreCase(r.getStatus())).count();
    }

    public int getActiveDeliveries() {
        return (int) deliveryService.getAllDeliveries().stream()
                .filter(d -> "ASSIGNED".equalsIgnoreCase(d.getStatus()) ||
                             "PICKED_UP".equalsIgnoreCase(d.getStatus()) ||
                             "IN_TRANSIT".equalsIgnoreCase(d.getStatus())).count();
    }

    public int getCompletedDeliveries() {
        return (int) deliveryService.getAllDeliveries().stream()
                .filter(d -> "DELIVERED".equalsIgnoreCase(d.getStatus())).count();
    }

    public int getTotalComplaints() {
        return complaintService.getAllComplaints().size();
    }

    public int getOpenComplaints() {
        return (int) complaintService.getAllComplaints().stream()
                .filter(c -> "OPEN".equalsIgnoreCase(c.getStatus()) || "IN_REVIEW".equalsIgnoreCase(c.getStatus())).count();
    }

    /**
     * Aggregates food count distribution per category.
     */
    public Map<String, Integer> getDonationsByCategory() {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (FoodDonation d : donationService.getAllDonations()) {
            map.put(d.getCategory(), map.getOrDefault(d.getCategory(), 0) + 1);
        }
        // Largest categories first
        Map<String, Integer> sorted = new LinkedHashMap<>();
        map.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue())
                .forEach(e -> sorted.put(e.getKey(), e.getValue()));
        return sorted;
    }

    /** Total quantity of food successfully delivered, grouped by unit (e.g. "servings" -> 45.0). */
    public Map<String, Double> getFoodRescuedByUnit() {
        Map<String, Double> map = new LinkedHashMap<>();
        for (FoodDonation d : donationService.getAllDonations()) {
            if ("COMPLETED".equalsIgnoreCase(d.getStatus())) {
                map.merge(d.getUnit(), d.getQuantity(), Double::sum);
            }
        }
        return map;
    }
}
