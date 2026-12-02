package foodbridge.service;

import foodbridge.model.Complaint;
import foodbridge.model.User;
import foodbridge.repository.FileStorage;
import foodbridge.util.DateUtils;
import foodbridge.util.IDGenerator;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service managing user grievance and feedback complaints.
 * Supports submission by any registered user and review/resolution by administrators.
 */
public class ComplaintService {
    private final FileStorage storage;
    private final NotificationService notificationService;
    private final AuthenticationService authService;
    private final List<Complaint> complaints;

    public ComplaintService(FileStorage storage, NotificationService notificationService, AuthenticationService authService) {
        this.storage = storage;
        this.notificationService = notificationService;
        this.authService = authService;
        this.complaints = storage.loadComplaints();
    }

    /**
     * Submits a new user complaint.
     */
    public synchronized Complaint submitComplaint(User user, String title, String description) throws Exception {
        if (title == null || title.trim().isEmpty()) throw new Exception("Title is required.");
        if (description == null || description.trim().isEmpty()) throw new Exception("Description is required.");

        String id = IDGenerator.generate("CMP");
        Complaint complaint = new Complaint(
                id,
                user.getId(),
                user.getName(),
                user.getRole(),
                title.trim(),
                description.trim(),
                DateUtils.now(),
                "OPEN",
                "Awaiting review"
        );

        complaints.add(0, complaint);
        storage.saveComplaints(complaints);

        notificationService.sendNotification(user.getId(), "Complaint Submitted",
                "Your complaint '" + title + "' (Ref: " + id + ") has been submitted to the Admin team.");
        authService.logActivity(user.getId(), user.getName(), "COMPLAINT_SUBMITTED",
                "Submitted complaint #" + id + ": " + title);

        return complaint;
    }

    /**
     * Admin updates complaint status and response remarks.
     */
    public synchronized void updateComplaintStatus(String complaintId, String newStatus, String adminRemarks, User admin) throws Exception {
        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new Exception("Only administrators can update complaint resolutions.");
        }

        Complaint complaint = findById(complaintId)
                .orElseThrow(() -> new Exception("Complaint not found."));

        complaint.setStatus(newStatus.toUpperCase());
        if (adminRemarks != null && !adminRemarks.trim().isEmpty()) {
            complaint.setAdminRemarks(adminRemarks.trim());
        }

        storage.saveComplaints(complaints);

        notificationService.sendNotification(complaint.getUserId(), "Complaint Update",
                "Your complaint #" + complaint.getId() + " is now " + newStatus + ". Remark: " + complaint.getAdminRemarks());
        authService.logActivity(admin.getId(), admin.getName(), "COMPLAINT_STATUS_UPDATE",
                "Updated complaint #" + complaint.getId() + " status to " + newStatus);
    }

    public synchronized Optional<Complaint> findById(String id) {
        return complaints.stream().filter(c -> c.getId().equalsIgnoreCase(id)).findFirst();
    }

    public synchronized List<Complaint> getAllComplaints() {
        return complaints;
    }

    public synchronized List<Complaint> getComplaintsByUser(String userId) {
        return complaints.stream()
                .filter(c -> c.getUserId().equalsIgnoreCase(userId))
                .collect(Collectors.toList());
    }

    public synchronized List<Complaint> searchComplaints(String query, String status) {
        return complaints.stream().filter(c -> {
            boolean matchesStatus = status == null || status.equalsIgnoreCase("ALL") || c.getStatus().equalsIgnoreCase(status);
            boolean matchesQuery = query == null || query.trim().isEmpty() ||
                    c.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                    c.getUserName().toLowerCase().contains(query.toLowerCase()) ||
                    c.getDescription().toLowerCase().contains(query.toLowerCase());
            return matchesStatus && matchesQuery;
        }).collect(Collectors.toList());
    }
}
