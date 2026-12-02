package foodbridge.model;

/**
 * Model representing a user dispute, feedback, or grievance complaint.
 * Allows users to register issues and administrators to review and update status.
 */
public class Complaint {
    private String id;
    private String userId;
    private String userName;
    private String userRole;
    private String title;
    private String description;
    private String submissionDate;
    private String status; // OPEN, IN_REVIEW, RESOLVED, REJECTED
    private String adminRemarks;

    public Complaint() {
    }

    public Complaint(String id, String userId, String userName, String userRole, String title,
                     String description, String submissionDate, String status, String adminRemarks) {
        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.userRole = userRole;
        this.title = title;
        this.description = description;
        this.submissionDate = submissionDate;
        this.status = status;
        this.adminRemarks = adminRemarks;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserRole() {
        return userRole;
    }

    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSubmissionDate() {
        return submissionDate;
    }

    public void setSubmissionDate(String submissionDate) {
        this.submissionDate = submissionDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAdminRemarks() {
        return adminRemarks;
    }

    public void setAdminRemarks(String adminRemarks) {
        this.adminRemarks = adminRemarks;
    }
}
