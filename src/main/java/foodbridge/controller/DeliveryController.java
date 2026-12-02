package foodbridge.controller;

import foodbridge.model.Delivery;
import foodbridge.service.AuthenticationService;
import foodbridge.service.DeliveryService;
import foodbridge.view.UIComponents;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.Optional;

/**
 * Controller managing volunteer deliveries, acceptance, and transit status transitions.
 */
public class DeliveryController {
    private final DeliveryService deliveryService;
    private final AuthenticationService authService;

    public DeliveryController(DeliveryService deliveryService, AuthenticationService authService) {
        this.deliveryService = deliveryService;
        this.authService = authService;
    }

    /**
     * Volunteer claims an open delivery assignment.
     */
    public boolean handleClaimDelivery(Delivery delivery) {
        boolean confirmed = UIComponents.showConfirmation(
                "Accept Delivery Assignment",
                "Accept delivery mission #" + delivery.getId() + " (" + delivery.getFoodName() + ")?",
                "You will be responsible for picking up the food and delivering it to " + delivery.getNgoName() + "."
        );

        if (confirmed) {
            try {
                deliveryService.claimDelivery(delivery.getId(), authService.getCurrentUser());
                UIComponents.toast("Mission accepted - head to the pickup location!");
                return true;
            } catch (Exception e) {
                UIComponents.showAlert(Alert.AlertType.ERROR, "Assignment Failed", e.getMessage());
            }
        }
        return false;
    }

    /**
     * Opens modal dialog for volunteer to update transit progress.
     */
    public boolean showUpdateDeliveryDialog(Delivery delivery) {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Update Delivery Progress: #" + delivery.getId());
        dialog.setHeaderText("Current Status: " + delivery.getStatus());

        ButtonType updateBtnType = new ButtonType("Update Progress", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(updateBtnType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(20, 20, 10, 10));

        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll(DeliveryService.nextStatuses(delivery.getStatus()));
        final String RELEASE = "RELEASE MISSION (return to pool)";
        if ("ASSIGNED".equalsIgnoreCase(delivery.getStatus())) {
            statusBox.getItems().add(RELEASE);
        }
        statusBox.getSelectionModel().selectFirst();
        statusBox.setMaxWidth(Double.MAX_VALUE);

        TextArea notesArea = new TextArea(delivery.getNotes());
        notesArea.setPromptText("Transit updates or delivery proof notes...");
        notesArea.setPrefRowCount(3);

        grid.add(new Label("New Status:"), 0, 0);
        grid.add(statusBox, 1, 0);
        grid.add(new Label("Notes/Remarks:"), 0, 1);
        grid.add(notesArea, 1, 1);

        dialog.getDialogPane().setContent(grid);

        UIComponents.bindDialogAction(dialog, updateBtnType, () -> {
            String choice = statusBox.getValue();
            if (choice == null) throw new Exception("There is no further step for this delivery.");
            if (choice.equals(RELEASE)) {
                deliveryService.releaseDelivery(delivery.getId(), authService.getCurrentUser());
                UIComponents.toast("Mission released back to the pool.");
            } else {
                deliveryService.updateDeliveryStatus(delivery.getId(), authService.getCurrentUser(),
                        choice, notesArea.getText().trim());
                UIComponents.toast("Delivery marked " + choice.replace('_', ' ') + ".");
            }
        });

        Optional<Boolean> result = dialog.showAndWait();
        return result.orElse(false);
    }
}
