package foodbridge.controller;

import foodbridge.model.Complaint;
import foodbridge.model.User;
import foodbridge.service.AuthenticationService;
import foodbridge.service.ComplaintService;
import foodbridge.view.UIComponents;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.Optional;

/**
 * Controller handling complaint submissions and administrative resolutions.
 */
public class ComplaintController {
    private final ComplaintService complaintService;
    private final AuthenticationService authService;

    public ComplaintController(ComplaintService complaintService, AuthenticationService authService) {
        this.complaintService = complaintService;
        this.authService = authService;
    }

    /**
     * Opens modal dialog for any authenticated user to register a complaint.
     */
    public boolean showSubmitComplaintDialog() {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Submit Issue or Complaint");
        dialog.setHeaderText("Let us know about delivery issues, food quality concerns, or platform bugs.");

        ButtonType submitBtnType = new ButtonType("Submit Ticket", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(submitBtnType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(20, 20, 10, 10));

        TextField titleField = new TextField();
        titleField.setPromptText("Brief subject line...");

        TextArea descArea = new TextArea();
        descArea.setPromptText("Provide comprehensive details regarding the issue...");
        descArea.setPrefRowCount(4);
        descArea.setWrapText(true);

        grid.add(new Label("Title:*"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Description:*"), 0, 1);
        grid.add(descArea, 1, 1);

        dialog.getDialogPane().setContent(grid);

        UIComponents.bindDialogAction(dialog, submitBtnType, () -> {
            complaintService.submitComplaint(
                    authService.getCurrentUser(),
                    titleField.getText().trim(),
                    descArea.getText().trim()
            );
            UIComponents.toast("Ticket submitted - the admin team will review it.");
        });

        Optional<Boolean> result = dialog.showAndWait();
        return result.orElse(false);
    }

    /**
     * Admin review and resolution dialog.
     */
    public boolean showAdminResolveDialog(Complaint complaint) {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Resolve Ticket: " + complaint.getTitle());
        dialog.setHeaderText("From: " + complaint.getUserName() + " (" + complaint.getUserRole() + ")");

        ButtonType saveBtnType = new ButtonType("Update Resolution", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(20, 20, 10, 10));

        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("OPEN", "IN_REVIEW", "RESOLVED", "REJECTED");
        statusBox.setValue(complaint.getStatus());

        TextArea remarksArea = new TextArea(complaint.getAdminRemarks());
        remarksArea.setPromptText("Administrator response or action taken...");
        remarksArea.setPrefRowCount(4);

        grid.add(new Label("Ticket Status:"), 0, 0);
        grid.add(statusBox, 1, 0);
        grid.add(new Label("Admin Remarks:"), 0, 1);
        grid.add(remarksArea, 1, 1);

        dialog.getDialogPane().setContent(grid);

        UIComponents.bindDialogAction(dialog, saveBtnType, () -> {
            complaintService.updateComplaintStatus(
                    complaint.getId(),
                    statusBox.getValue(),
                    remarksArea.getText().trim(),
                    authService.getCurrentUser()
            );
            UIComponents.toast("Ticket updated.");
        });

        Optional<Boolean> result = dialog.showAndWait();
        return result.orElse(false);
    }
}
