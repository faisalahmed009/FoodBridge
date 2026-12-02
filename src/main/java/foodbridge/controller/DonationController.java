package foodbridge.controller;

import foodbridge.model.FoodDonation;
import foodbridge.model.User;
import foodbridge.service.AuthenticationService;
import foodbridge.service.DonationService;
import foodbridge.view.UIComponents;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.Optional;

/**
 * Controller managing donation operations: creation, updates, deletion, and dialogs.
 */
public class DonationController {
    private final DonationService donationService;
    private final AuthenticationService authService;

    public DonationController(DonationService donationService, AuthenticationService authService) {
        this.donationService = donationService;
        this.authService = authService;
    }

    /**
     * Opens a modern modal dialog to add a new food donation.
     */
    public boolean showAddDonationDialog() {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("List New Surplus Food Donation");
        dialog.setHeaderText("Enter surplus food details to share with NGOs.");

        ButtonType saveBtnType = new ButtonType("Publish Donation", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(20, 20, 10, 10));

        TextField foodNameField = new TextField();
        foodNameField.setPromptText("e.g. Fresh Baked Bagels");

        ComboBox<String> categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll("Cooked Food", "Fruits", "Vegetables", "Bakery", "Packaged Food", "Other");
        categoryBox.setValue("Cooked Food");

        TextField quantityField = new TextField();
        quantityField.setPromptText("e.g. 25");

        ComboBox<String> unitBox = new ComboBox<>();
        unitBox.getItems().addAll("kg", "servings", "boxes", "items", "packets");
        unitBox.setValue("servings");

        DatePicker preparedDatePicker = new DatePicker();
        preparedDatePicker.setValue(java.time.LocalDate.now());

        DatePicker expiryDatePicker = new DatePicker();
        expiryDatePicker.setValue(java.time.LocalDate.now().plusDays(2));

        expiryDatePicker.setDayCellFactory(p -> new DateCell() {
            @Override
            public void updateItem(java.time.LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(java.time.LocalDate.now()));
            }
        });

        TextField pickupLocField = new TextField();
        pickupLocField.setText(authService.getCurrentUser().getAddress());

        TextArea descArea = new TextArea();
        descArea.setPromptText("Brief description of food quality and ingredients...");
        descArea.setPrefRowCount(2);

        TextArea instrArea = new TextArea();
        instrArea.setPromptText("Pickup times, contact person, or storage instructions...");
        instrArea.setPrefRowCount(2);

        grid.add(new Label("Food Name:*"), 0, 0);
        grid.add(foodNameField, 1, 0);
        grid.add(new Label("Category:*"), 0, 1);
        grid.add(categoryBox, 1, 1);
        grid.add(new Label("Quantity:*"), 0, 2);
        grid.add(quantityField, 1, 2);
        grid.add(new Label("Unit:*"), 0, 3);
        grid.add(unitBox, 1, 3);
        grid.add(new Label("Prepared Date:"), 0, 4);
        grid.add(preparedDatePicker, 1, 4);
        grid.add(new Label("Expiry Date:*"), 0, 5);
        grid.add(expiryDatePicker, 1, 5);
        grid.add(new Label("Pickup Location:*"), 0, 6);
        grid.add(pickupLocField, 1, 6);
        grid.add(new Label("Description:"), 0, 7);
        grid.add(descArea, 1, 7);
        grid.add(new Label("Instructions:"), 0, 8);
        grid.add(instrArea, 1, 8);

        dialog.getDialogPane().setContent(grid);

        UIComponents.bindDialogAction(dialog, saveBtnType, () -> {
            double qty = UIComponents.parsePositive(quantityField.getText(), "Quantity");
            if (expiryDatePicker.getValue() == null) throw new Exception("Please pick an expiry date.");
            String prepDate = preparedDatePicker.getValue() != null ? preparedDatePicker.getValue().toString() : "";

            donationService.createDonation(
                    authService.getCurrentUser(),
                    foodNameField.getText().trim(),
                    categoryBox.getValue(),
                    qty,
                    unitBox.getValue(),
                    descArea.getText().trim(),
                    pickupLocField.getText().trim(),
                    prepDate,
                    expiryDatePicker.getValue().toString(),
                    instrArea.getText().trim()
            );
            UIComponents.toast("Donation published - NGOs can now request it!");
        });

        Optional<Boolean> result = dialog.showAndWait();
        return result.orElse(false);
    }

    /**
     * Opens a modal dialog to edit an existing food donation.
     */
    public boolean showEditDonationDialog(FoodDonation donation) {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Edit Donation: " + donation.getFoodName());
        dialog.setHeaderText("Update details for this donation.");

        ButtonType updateBtnType = new ButtonType("Save Changes", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(updateBtnType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(20, 20, 10, 10));

        TextField foodNameField = new TextField(donation.getFoodName());
        TextField quantityField = new TextField(String.valueOf(donation.getQuantity()));
        TextField pickupLocField = new TextField(donation.getPickupLocation());
        TextArea descArea = new TextArea(donation.getDescription());
        descArea.setWrapText(true);
        descArea.setPrefRowCount(2);
        TextArea instrArea = new TextArea(donation.getPickupInstructions());
        instrArea.setPrefRowCount(2);

        grid.add(new Label("Food Name:"), 0, 0);
        grid.add(foodNameField, 1, 0);
        grid.add(new Label("Quantity:"), 0, 1);
        grid.add(quantityField, 1, 1);
        grid.add(new Label("Pickup Location:"), 0, 2);
        grid.add(pickupLocField, 1, 2);
        grid.add(new Label("Description:"), 0, 3);
        grid.add(descArea, 1, 3);
        grid.add(new Label("Instructions:"), 0, 4);
        grid.add(instrArea, 1, 4);

        dialog.getDialogPane().setContent(grid);

        UIComponents.bindDialogAction(dialog, updateBtnType, () -> {
            double qty = UIComponents.parsePositive(quantityField.getText(), "Quantity");
            donationService.updateDonation(donation.getId(), authService.getCurrentUser(),
                    foodNameField.getText(), qty, pickupLocField.getText(),
                    descArea.getText(), instrArea.getText());
            UIComponents.toast("Donation updated.");
        });

        Optional<Boolean> result = dialog.showAndWait();
        return result.orElse(false);
    }

    /**
     * Deletes a donation after user confirmation.
     */
    public boolean handleDeleteDonation(FoodDonation donation) {
        boolean confirmed = UIComponents.showConfirmation(
                "Delete Donation",
                "Are you sure you want to delete '" + donation.getFoodName() + "'?",
                "This action cannot be undone."
        );

        if (confirmed) {
            try {
                donationService.deleteDonation(donation.getId(), authService.getCurrentUser());
                UIComponents.toast("Donation deleted.");
                return true;
            } catch (Exception e) {
                UIComponents.showAlert(Alert.AlertType.ERROR, "Delete Failed", e.getMessage());
            }
        }
        return false;
    }

    /**
     * Displays a clean details view of a food donation.
     */
    public void showDonationDetails(FoodDonation d) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Donation Details: " + d.getFoodName());
        alert.setHeaderText(d.getFoodName() + " (" + d.getCategory() + ")");
        String details = "ID: " + d.getId() + "\n"
                + "Donor: " + d.getDonorName() + "\n"
                + "Quantity: " + d.getQuantity() + " " + d.getUnit() + "\n"
                + "Status: " + d.getStatus() + "\n"
                + "Prepared Date: " + d.getPreparedDate() + "\n"
                + "Expiry Date: " + d.getExpiryDate() + "\n"
                + "Pickup Location: " + d.getPickupLocation() + "\n"
                + "Description: " + (d.getDescription() == null || d.getDescription().isEmpty() ? "N/A" : d.getDescription()) + "\n"
                + "Instructions: " + (d.getPickupInstructions() == null || d.getPickupInstructions().isEmpty() ? "N/A" : d.getPickupInstructions()) + "\n"
                + "Listed At: " + d.getCreatedAt();
        alert.setContentText(details);
        alert.getDialogPane().setMinWidth(420);
        alert.showAndWait();
    }
}
