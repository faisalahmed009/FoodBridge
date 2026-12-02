package foodbridge.model;

/**
 * Model representing an audit log entry for system actions.
 * Records significant events such as logins, donations, requests, deliveries, and complaint resolutions.
 */
public class ActivityLog {
    private String id;
    private String timestamp;
    private String actorId;
    private String actorName;
    private String action;
    private String details;

    public ActivityLog() {
    }

    public ActivityLog(String id, String timestamp, String actorId, String actorName, String action, String details) {
        this.id = id;
        this.timestamp = timestamp;
        this.actorId = actorId;
        this.actorName = actorName;
        this.action = action;
        this.details = details;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getActorId() {
        return actorId;
    }

    public void setActorId(String actorId) {
        this.actorId = actorId;
    }

    public String getActorName() {
        return actorName;
    }

    public void setActorName(String actorName) {
        this.actorName = actorName;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}
