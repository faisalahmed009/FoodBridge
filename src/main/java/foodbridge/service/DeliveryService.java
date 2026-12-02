package foodbridge.service;

import foodbridge.model.Delivery;
import foodbridge.model.User;
import foodbridge.repository.FileStorage;
import foodbridge.util.DateUtils;
import foodbridge.util.IDGenerator;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service managing volunteer delivery operations.
 * Coordinates dispatching, assigning, transit updates, and delivery confirmations.
 */
public class DeliveryService {
    private final FileStorage storage;
    private final NotificationService notificationService;
    private final AuthenticationService authService;
    private final List<Delivery> deliveries;
    private BiConsumer<Delivery, String> statusListener = (d, st) -> {};

    public DeliveryService(FileStorage storage, NotificationService notificationService, AuthenticationService authService) {
        this.storage = storage;
        this.notificationService = notificationService;
        this.authService = authService;
        this.deliveries = storage.loadDeliveries();
    }

    /** Registered by RequestService so request/donation state follows delivery progress. */
    public void setStatusListener(BiConsumer<Delivery, String> listener) {
        this.statusListener = listener != null ? listener : (d, st) -> {};
    }

    /** The only valid next progress step(s) for a delivery currently in the given status. */
    public static List<String> nextStatuses(String current) {
        if (current == null) return List.of();
        switch (current.toUpperCase()) {
            case "ASSIGNED":   return List.of("PICKED_UP");
            case "PICKED_UP":  return List.of("IN_TRANSIT");
            case "IN_TRANSIT": return List.of("DELIVERED");
            default:           return List.of();
        }
    }

    /** Progress 0..1 used by progress bars in the UI. */
    public static double progressOf(String status) {
        if (status == null) return 0;
        switch (status.toUpperCase()) {
            case "ASSIGNED":   return 0.25;
            case "PICKED_UP":  return 0.5;
            case "IN_TRANSIT": return 0.75;
            case "DELIVERED":  return 1.0;
            default:           return 0;
        }
    }

    /**
     * Creates an unassigned available delivery mission once a request is approved.
     */
    public synchronized Delivery createDeliveryMission(String requestId, String donationId, String foodName,
                                                      String ngoName, String pickupLocation, String deliveryLocation) {
        String id = IDGenerator.generate("DEL");
        Delivery delivery = new Delivery(
                id,
                requestId,
                donationId,
                foodName,
                ngoName,
                "", // unassigned volunteerId
                "Unassigned", // volunteerName
                pickupLocation,
                deliveryLocation,
                "AVAILABLE",
                "",
                "",
                "Awaiting volunteer assignment"
        );
        deliveries.add(0, delivery);
        storage.saveDeliveries(deliveries);
        return delivery;
    }

    /**
     * Volunteer claims an available delivery mission.
     */
    public synchronized void claimDelivery(String deliveryId, User volunteer) throws Exception {
        Delivery delivery = findById(deliveryId)
                .orElseThrow(() -> new Exception("Delivery mission not found."));

        if (!"VOLUNTEER".equalsIgnoreCase(volunteer.getRole())) {
            throw new Exception("Only volunteers can accept delivery missions.");
        }
        if (!"AVAILABLE".equalsIgnoreCase(delivery.getStatus())) {
            throw new Exception("This delivery is no longer available.");
        }

        delivery.setVolunteerId(volunteer.getId());
        delivery.setVolunteerName(volunteer.getName());
        delivery.setStatus("ASSIGNED");
        delivery.setAssignedDate(DateUtils.now());
        delivery.setNotes("Assigned to " + volunteer.getName() + " (" + volunteer.getPhone() + ")");

        storage.saveDeliveries(deliveries);

        notificationService.sendNotification(volunteer.getId(), "Delivery Assigned",
                "You have accepted delivery mission #" + delivery.getId() + " for " + delivery.getFoodName());
        authService.logActivity(volunteer.getId(), volunteer.getName(), "DELIVERY_ASSIGNED",
                "Accepted delivery mission #" + delivery.getId());
    }

    /**
     * Moves a delivery one step forward: ASSIGNED -> PICKED_UP -> IN_TRANSIT -> DELIVERED.
     */
    public synchronized void updateDeliveryStatus(String deliveryId, User volunteer, String newStatus, String notes) throws Exception {
        Delivery delivery = findById(deliveryId)
                .orElseThrow(() -> new Exception("Delivery not found."));

        if (!volunteer.getId().equals(delivery.getVolunteerId()) && !"ADMIN".equalsIgnoreCase(volunteer.getRole())) {
            throw new Exception("You are not authorized to update this delivery.");
        }
        if (newStatus == null || !nextStatuses(delivery.getStatus()).contains(newStatus.toUpperCase())) {
            throw new Exception("A delivery that is " + delivery.getStatus() + " cannot be moved to " + newStatus + ".");
        }

        delivery.setStatus(newStatus.toUpperCase());
        if (notes != null && !notes.trim().isEmpty()) {
            delivery.setNotes(notes.trim());
        }

        if ("DELIVERED".equalsIgnoreCase(newStatus)) {
            delivery.setCompletedDate(DateUtils.now());
            notificationService.sendNotification(delivery.getVolunteerId(), "Delivery Completed",
                    "Great job! Mission #" + delivery.getId() + " marked as DELIVERED. Thank you for fighting food waste!");
        }

        storage.saveDeliveries(deliveries);
        authService.logActivity(volunteer.getId(), volunteer.getName(), "DELIVERY_STATUS_UPDATE",
                "Updated delivery #" + delivery.getId() + " to " + delivery.getStatus());
        statusListener.accept(delivery, delivery.getStatus());
    }

    /**
     * A volunteer who can no longer do a mission (before pickup) puts it back in the open pool.
     */
    public synchronized void releaseDelivery(String deliveryId, User volunteer) throws Exception {
        Delivery delivery = findById(deliveryId)
                .orElseThrow(() -> new Exception("Delivery not found."));
        if (!volunteer.getId().equals(delivery.getVolunteerId()) && !"ADMIN".equalsIgnoreCase(volunteer.getRole())) {
            throw new Exception("You are not authorized to release this delivery.");
        }
        if (!"ASSIGNED".equalsIgnoreCase(delivery.getStatus())) {
            throw new Exception("Only missions that have not been picked up yet can be released.");
        }
        String oldName = delivery.getVolunteerName();
        delivery.setVolunteerId("");
        delivery.setVolunteerName("Unassigned");
        delivery.setStatus("AVAILABLE");
        delivery.setAssignedDate("");
        delivery.setNotes("Released by " + oldName + " - awaiting a new volunteer");
        storage.saveDeliveries(deliveries);
        authService.logActivity(volunteer.getId(), volunteer.getName(), "DELIVERY_RELEASED",
                "Released delivery #" + delivery.getId() + " back to the pool");
    }

    public synchronized Optional<Delivery> findById(String id) {
        return deliveries.stream().filter(d -> d.getId().equalsIgnoreCase(id)).findFirst();
    }

    public synchronized List<Delivery> getAllDeliveries() {
        return deliveries;
    }

    public synchronized List<Delivery> getAvailableDeliveries() {
        return deliveries.stream()
                .filter(d -> "AVAILABLE".equalsIgnoreCase(d.getStatus()))
                .collect(Collectors.toList());
    }

    public synchronized List<Delivery> getDeliveriesByVolunteer(String volunteerId) {
        return deliveries.stream()
                .filter(d -> d.getVolunteerId().equalsIgnoreCase(volunteerId))
                .collect(Collectors.toList());
    }

    public synchronized Optional<Delivery> getDeliveryByRequestId(String requestId) {
        return deliveries.stream()
                .filter(d -> d.getRequestId().equalsIgnoreCase(requestId))
                .findFirst();
    }
}
