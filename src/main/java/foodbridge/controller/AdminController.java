package foodbridge.controller;

import foodbridge.model.User;
import foodbridge.service.AuthenticationService;
import foodbridge.service.ReportService;
import foodbridge.view.UIComponents;
import javafx.scene.control.Alert;

import java.util.List;

/**
 * Controller handling administrator specific operations and report aggregation.
 */
public class AdminController {
    private final AuthenticationService authService;
    private final ReportService reportService;

    public AdminController(AuthenticationService authService, ReportService reportService) {
        this.authService = authService;
        this.reportService = reportService;
    }

    public List<User> searchUsers(String query, String role) {
        return authService.searchUsers(query, role);
    }

    public void showUserDetails(User u) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("User Profile: " + u.getName());
        alert.setHeaderText(u.getName() + " (" + u.getRole() + ")");
        String details = "ID: " + u.getId() + "\n"
                + "Email: " + u.getEmail() + "\n"
                + "Role: " + u.getRole() + "\n"
                + "Phone: " + u.getPhone() + "\n"
                + "Address: " + u.getAddress() + "\n"
                + "Details: " + u.getRoleSpecificDetails() + "\n"
                + "Joined: " + u.getCreatedAt();
        alert.setContentText(details);
        alert.showAndWait();
    }
}
