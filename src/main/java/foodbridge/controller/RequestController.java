package foodbridge.controller;

import foodbridge.model.DonationRequest;
import foodbridge.model.FoodDonation;
import foodbridge.model.User;
import foodbridge.service.AuthenticationService;
import foodbridge.service.DonationService;
import foodbridge.service.RequestService;
import foodbridge.view.UIComponents;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.Optional;

/**
 * Controller handling donation request workflows: NGO submissions, donor approvals, and rejections.
 */
public class RequestController {
    private final RequestService requestService;
    private final DonationService donationService;
    private final AuthenticationService authService;

    public RequestController(RequestService requestService, DonationService donationService, AuthenticationService authService) {
        this.requestService = requestService;
        this.donationService = donationService;
        this.authService = authService;
    }

    /**
     * Opens request dialog for NGO to claim a portion or all of a food donation.
     */
    public boolean showRequestDialog(FoodDonation donation) {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Request Food Donation: " + donation.getFoodName());
        dialog.setHeaderText("From " + donation.getDonorName() + "  •  Available: " + donation.getQuantity() + " " + donation.getUnit());

        ButtonType submitBtnType = new ButtonType("Submit Request", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(submitBtnType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(20, 20, 10, 10));

        TextField qtyField = new TextField(String.valueOf(donation.getQuantity()).replaceAll("\\.0$", ""));
        TextArea notesArea = new TextArea();
        notesArea.setPromptText("State your community need or distribution plan...");
        notesArea.setPrefRowCount(3);

        grid.add(new Label("Food:"), 0, 0);
        grid.add(new Label(donation.getFoodName() + " (" + donation.getCategory() + ")"), 1, 0);
        grid.add(new Label("Quantity Needed:*"), 0, 1);
        grid.add(qtyField, 1, 1);
        grid.add(new Label("Notes/Message:"), 0, 2);
        grid.add(notesArea, 1, 2);

        dialog.getDialogPane().setContent(grid);

        UIComponents.bindDialogAction(dialog, submitBtnType, () -> {
            double qty = UIComponents.parsePositive(qtyField.getText(), "Quantity");
            requestService.submitRequest(
                    authService.getCurrentUser(),
                    donation.getId(),
                    qty,
                    notesArea.getText().trim()
            );
            UIComponents.toast("Request sent to " + donation.getDonorName() + "!");
        });

        Optional<Boolean> result = dialog.showAndWait();
        return result.orElse(false);
    }

    /**
     * Donor approves request.
     */
    public boolean handleApproveRequest(DonationRequest request) {
        boolean confirmed = UIComponents.showConfirmation(
                "Approve Request",
                "Approve request #" + request.getId() + " by " + request.getNgoName() + "?",
                "This will reserve the food and create an open delivery mission for volunteers."
        );

        if (confirmed) {
            try {
                requestService.approveRequest(request.getId(), authService.getCurrentUser());
                UIComponents.toast("Request approved - delivery mission dispatched!");
                return true;
            } catch (Exception e) {
                UIComponents.showAlert(Alert.AlertType.ERROR, "Approval Failed", e.getMessage());
            }
        }
        return false;
    }

    /**
     * Donor rejects request with an optional reason.
     */
    public boolean handleRejectRequest(DonationRequest request) {
        TextInputDialog dialog = new TextInputDialog("Already allocated to another group");
        dialog.setTitle("Reject Request");
        dialog.setHeaderText("Specify rejection reason for " + request.getNgoName() + ":");
        dialog.setContentText("Reason:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            try {
                requestService.rejectRequest(request.getId(), authService.getCurrentUser(), result.get());
                UIComponents.toast("Request rejected.");
                return true;
            } catch (Exception e) {
                UIComponents.showAlert(Alert.AlertType.ERROR, "Action Failed", e.getMessage());
            }
        }
        return false;
    }

    /**
     * NGO cancels their own pending request.
     */
    public boolean handleCancelRequest(DonationRequest request) {
        boolean confirmed = UIComponents.showConfirmation(
                "Cancel Request",
                "Are you sure you want to cancel request #" + request.getId() + "?",
                ""
        );

        if (confirmed) {
            try {
                requestService.cancelRequest(request.getId(), authService.getCurrentUser());
                UIComponents.toast("Your request has been cancelled.");
                return true;
            } catch (Exception e) {
                UIComponents.showAlert(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        }
        return false;
    }
}
