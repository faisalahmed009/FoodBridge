package foodbridge.service;

import foodbridge.model.Delivery;
import foodbridge.model.DonationRequest;
import foodbridge.model.FoodDonation;
import foodbridge.model.User;
import foodbridge.repository.FileStorage;
import foodbridge.util.DateUtils;
import foodbridge.util.IDGenerator;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service managing NGO donation requests and donor approval workflows.
 * Coordinates between donation stock, NGO requests, and automatic delivery creation.
 */
public class RequestService {
    private final FileStorage storage;
    private final DonationService donationService;
    private final DeliveryService deliveryService;
    private final NotificationService notificationService;
    private final AuthenticationService authService;
    private final List<DonationRequest> requests;

    public RequestService(FileStorage storage, DonationService donationService, DeliveryService deliveryService,
                          NotificationService notificationService, AuthenticationService authService) {
        this.storage = storage;
        this.donationService = donationService;
        this.deliveryService = deliveryService;
        this.notificationService = notificationService;
        this.authService = authService;
        this.requests = storage.loadRequests();

        // Keep requests/donations in sync with delivery progress and with deleted donations
        deliveryService.setStatusListener(this::onDeliveryStatusChanged);
        donationService.setRemovalListener(this::cancelPendingForDonation);
    }

    private synchronized void onDeliveryStatusChanged(Delivery delivery, String status) {
        DonationRequest request = findById(delivery.getRequestId()).orElse(null);
        if (request == null) return;
        String msg;
        switch (status) {
            case "PICKED_UP":  msg = "A volunteer picked up '" + delivery.getFoodName() + "' and is getting ready to head your way."; break;
            case "IN_TRANSIT": msg = "'" + delivery.getFoodName() + "' is on its way to you now."; break;
            case "DELIVERED":  msg = "'" + delivery.getFoodName() + "' was delivered. Thank you for serving your community!"; break;
            default: return;
        }
        notificationService.sendNotification(request.getNgoId(), "Delivery Update: " + status.replace('_', ' '), msg);
        if ("DELIVERED".equals(status)) {
            request.setStatus("COMPLETED");
            storage.saveRequests(requests);
            donationService.setStatus(request.getDonationId(), "COMPLETED");
            donationService.findById(request.getDonationId()).ifPresent(d ->
                    notificationService.sendNotification(d.getDonorId(), "Donation Delivered",
                            "Your donation '" + d.getFoodName() + "' reached " + request.getNgoName() + ". Thank you!"));
        }
    }

    private synchronized void cancelPendingForDonation(FoodDonation donation) {
        boolean changed = false;
        for (DonationRequest r : requests) {
            if (r.getDonationId().equalsIgnoreCase(donation.getId()) && "PENDING".equalsIgnoreCase(r.getStatus())) {
                r.setStatus("CANCELLED");
                changed = true;
                notificationService.sendNotification(r.getNgoId(), "Request Cancelled",
                        "'" + donation.getFoodName() + "' was withdrawn by the donor, so your request was cancelled.");
            }
        }
        if (changed) storage.saveRequests(requests);
    }

    /**
     * Submits an NGO request for a food donation.
     */
    public synchronized DonationRequest submitRequest(User ngo, String donationId, double quantityRequested, String notes) throws Exception {
        if (!"NGO".equalsIgnoreCase(ngo.getRole())) throw new Exception("Only NGO accounts can request food.");
        FoodDonation donation = donationService.findById(donationId)
                .orElseThrow(() -> new Exception("Donation not found."));

        if (!"AVAILABLE".equalsIgnoreCase(donation.getStatus())) {
            throw new Exception("This donation is currently not available (Status: " + donation.getStatus() + ").");
        }

        if (DateUtils.isExpired(donation.getExpiryDate())) {
            donationService.setStatus(donation.getId(), "EXPIRED");
            throw new Exception("This donation has expired and cannot be requested.");
        }

        if (quantityRequested <= 0 || quantityRequested > donation.getQuantity()) {
            throw new Exception("Requested quantity must be greater than 0 and at most " + donation.getQuantity() + " " + donation.getUnit() + ".");
        }

        // Prevent duplicate active requests from same NGO for this donation
        boolean duplicate = requests.stream().anyMatch(r ->
                r.getDonationId().equalsIgnoreCase(donationId) &&
                r.getNgoId().equalsIgnoreCase(ngo.getId()) &&
                ("PENDING".equalsIgnoreCase(r.getStatus()) || "APPROVED".equalsIgnoreCase(r.getStatus())));

        if (duplicate) {
            throw new Exception("You already have an active request for this donation.");
        }

        String id = IDGenerator.generate("REQ");
        DonationRequest request = new DonationRequest(
                id,
                donationId,
                donation.getFoodName(),
                ngo.getId(),
                ngo.getName(),
                quantityRequested,
                "PENDING",
                DateUtils.now(),
                notes != null ? notes.trim() : ""
        );

        requests.add(0, request);
        storage.saveRequests(requests);

        // Notify donor
        notificationService.sendNotification(donation.getDonorId(), "New Food Request",
                ngo.getName() + " requested " + quantityRequested + " " + donation.getUnit() + " of '" + donation.getFoodName() + "'");

        authService.logActivity(ngo.getId(), ngo.getName(), "REQUEST_SUBMITTED",
                "Requested " + quantityRequested + " " + donation.getUnit() + " of " + donation.getFoodName());

        return request;
    }

    /**
     * Donor approves the request. Marks donation as RESERVED and creates an available Delivery mission.
     */
    public synchronized void approveRequest(String requestId, User donor) throws Exception {
        DonationRequest request = findById(requestId)
                .orElseThrow(() -> new Exception("Request not found."));

        FoodDonation donation = donationService.findById(request.getDonationId())
                .orElseThrow(() -> new Exception("Related donation not found."));

        if (!donation.getDonorId().equals(donor.getId()) && !"ADMIN".equalsIgnoreCase(donor.getRole())) {
            throw new Exception("You are not authorized to approve requests for this donation.");
        }

        if (!"PENDING".equalsIgnoreCase(request.getStatus())) {
            throw new Exception("Only PENDING requests can be approved (this one is " + request.getStatus() + ").");
        }
        if (!"AVAILABLE".equalsIgnoreCase(donation.getStatus()) || DateUtils.isExpired(donation.getExpiryDate())) {
            throw new Exception("This donation is no longer available (status: " + donation.getStatus() + ").");
        }

        request.setStatus("APPROVED");
        donationService.setStatus(donation.getId(), "RESERVED");

        // The food is now reserved, so politely decline any competing pending requests
        for (DonationRequest other : requests) {
            if (other != request && other.getDonationId().equalsIgnoreCase(donation.getId())
                    && "PENDING".equalsIgnoreCase(other.getStatus())) {
                other.setStatus("REJECTED");
                other.setNotes(other.getNotes() + " [Auto-declined: donation allocated to another NGO]");
                notificationService.sendNotification(other.getNgoId(), "Request Declined",
                        "'" + donation.getFoodName() + "' was allocated to another organisation.");
            }
        }
        storage.saveRequests(requests);

        String destination = authService.findUserById(request.getNgoId())
                .map(User::getAddress).orElse("NGO address on file");

        // Create delivery assignment for volunteers
        deliveryService.createDeliveryMission(
                request.getId(),
                donation.getId(),
                donation.getFoodName(),
                request.getNgoName(),
                donation.getPickupLocation(),
                destination
        );

        // Let volunteers know a new mission is open
        for (User u : authService.getAllUsers()) {
            if ("VOLUNTEER".equalsIgnoreCase(u.getRole())) {
                notificationService.sendNotification(u.getId(), "New Delivery Mission",
                        "Pick up '" + donation.getFoodName() + "' from " + donation.getPickupLocation() + " and deliver to " + request.getNgoName() + ".");
            }
        }

        // Notify NGO
        notificationService.sendNotification(request.getNgoId(), "Request Approved!",
                "Your request for '" + donation.getFoodName() + "' was approved! A delivery mission has been scheduled.");

        authService.logActivity(donor.getId(), donor.getName(), "REQUEST_APPROVED",
                "Approved request #" + request.getId() + " by " + request.getNgoName());
    }

    /**
     * Donor rejects the request.
     */
    public synchronized void rejectRequest(String requestId, User donor, String reason) throws Exception {
        DonationRequest request = findById(requestId)
                .orElseThrow(() -> new Exception("Request not found."));

        FoodDonation donation = donationService.findById(request.getDonationId())
                .orElseThrow(() -> new Exception("Related donation not found."));

        if (!donation.getDonorId().equals(donor.getId()) && !"ADMIN".equalsIgnoreCase(donor.getRole())) {
            throw new Exception("You are not authorized to reject requests for this donation.");
        }

        if (!"PENDING".equalsIgnoreCase(request.getStatus())) {
            throw new Exception("Only PENDING requests can be rejected (this one is " + request.getStatus() + ").");
        }
        request.setStatus("REJECTED");
        if (reason != null && !reason.trim().isEmpty()) {
            request.setNotes(request.getNotes() + " [Donor Note: " + reason.trim() + "]");
        }

        storage.saveRequests(requests);

        // Notify NGO
        notificationService.sendNotification(request.getNgoId(), "Request Rejected",
                "Your request for '" + donation.getFoodName() + "' was declined. Reason: " + (reason != null && !reason.trim().isEmpty() ? reason.trim() : "Unavailable"));

        authService.logActivity(donor.getId(), donor.getName(), "REQUEST_REJECTED",
                "Rejected request #" + request.getId());
    }

    /**
     * NGO cancels a pending request.
     */
    public synchronized void cancelRequest(String requestId, User ngo) throws Exception {
        DonationRequest request = findById(requestId)
                .orElseThrow(() -> new Exception("Request not found."));

        if (!request.getNgoId().equals(ngo.getId()) && !"ADMIN".equalsIgnoreCase(ngo.getRole())) {
            throw new Exception("You can only cancel your own requests.");
        }

        if (!"PENDING".equalsIgnoreCase(request.getStatus())) {
            throw new Exception("Only PENDING requests can be cancelled.");
        }

        request.setStatus("CANCELLED");
        storage.saveRequests(requests);

        authService.logActivity(ngo.getId(), ngo.getName(), "REQUEST_CANCELLED",
                "Cancelled request #" + request.getId());
    }

    public synchronized Optional<DonationRequest> findById(String id) {
        return requests.stream().filter(r -> r.getId().equalsIgnoreCase(id)).findFirst();
    }

    public synchronized List<DonationRequest> getAllRequests() {
        return requests;
    }

    public synchronized List<DonationRequest> getRequestsByNgo(String ngoId) {
        return requests.stream()
                .filter(r -> r.getNgoId().equalsIgnoreCase(ngoId))
                .collect(Collectors.toList());
    }

    public synchronized List<DonationRequest> getRequestsForDonor(String donorId) {
        List<String> donorDonationIds = donationService.getDonationsByDonor(donorId).stream()
                .map(FoodDonation::getId)
                .collect(Collectors.toList());

        return requests.stream()
                .filter(r -> donorDonationIds.contains(r.getDonationId()))
                .collect(Collectors.toList());
    }
}
