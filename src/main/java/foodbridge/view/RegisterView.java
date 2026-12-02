package foodbridge.view;

import foodbridge.controller.RegisterController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Modern registration view with role-specific profile configuration.
 */
public class RegisterView {
    private final RegisterController controller;
    private final AppView appView;

    public RegisterView(RegisterController controller, AppView appView) {
        this.controller = controller;
        this.appView = appView;
    }

    public Parent getView() {
        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("auth-bg");
        root.setPadding(new Insets(24));

        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("auth-bg");
        scroll.setStyle("-fx-background-color: transparent;");

        VBox contentBox = new VBox();
        contentBox.setAlignment(Pos.CENTER);

        VBox card = new VBox(16);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(480);
        card.setAlignment(Pos.TOP_LEFT);

        Label title = new Label("Join FoodBridge");
        title.getStyleClass().add("auth-title");

        Label subtitle = new Label("Create an account to start sharing or requesting surplus food.");
        subtitle.getStyleClass().add("auth-subtitle");

        // Role Selector
        VBox roleBox = new VBox(6);
        Label roleLbl = new Label("Select Your Role:*");
        roleLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("DONOR", "NGO", "VOLUNTEER");
        roleCombo.setValue("DONOR");
        roleCombo.setMaxWidth(Double.MAX_VALUE);
        roleBox.getChildren().addAll(roleLbl, roleCombo);

        // Name
        VBox nameBox = new VBox(6);
        Label nameLbl = new Label("Full Name / Organization Name:*");
        nameLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        TextField nameField = new TextField();
        nameField.setPromptText("e.g. Green Bakery or John Doe");
        nameBox.getChildren().addAll(nameLbl, nameField);

        // Email
        VBox emailBox = new VBox(6);
        Label emailLbl = new Label("Email Address:*");
        emailLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        TextField emailField = new TextField();
        emailField.setPromptText("e.g. contact@domain.com");
        emailBox.getChildren().addAll(emailLbl, emailField);

        // Password & Confirm
        HBox passRow = new HBox(12);
        VBox p1Box = new VBox(6);
        Label p1Lbl = new Label("Password:*");
        p1Lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Min 6 characters");
        p1Box.getChildren().addAll(p1Lbl, passField);
        HBox.setHgrow(p1Box, Priority.ALWAYS);

        VBox p2Box = new VBox(6);
        Label p2Lbl = new Label("Confirm Password:*");
        p2Lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        PasswordField confirmPassField = new PasswordField();
        confirmPassField.setPromptText("Repeat password");
        p2Box.getChildren().addAll(p2Lbl, confirmPassField);
        HBox.setHgrow(p2Box, Priority.ALWAYS);
        passRow.getChildren().addAll(p1Box, p2Box);

        Label passHint = new Label("Use at least 6 characters.");
        passHint.getStyleClass().add("field-hint");
        Runnable checkPass = () -> {
            String a = passField.getText(), b = confirmPassField.getText();
            passHint.getStyleClass().removeAll("field-hint", "field-hint-ok", "field-hint-bad");
            if (a.length() < 6) {
                passHint.setText("Use at least 6 characters.");
                passHint.getStyleClass().add("field-hint");
            } else if (!b.isEmpty() && !a.equals(b)) {
                passHint.setText("Passwords do not match yet.");
                passHint.getStyleClass().add("field-hint-bad");
            } else {
                passHint.setText(b.isEmpty() ? "Looks good - now confirm it." : "Passwords match ✔");
                passHint.getStyleClass().add("field-hint-ok");
            }
        };
        passField.textProperty().addListener((o, ov, nv) -> checkPass.run());
        confirmPassField.textProperty().addListener((o, ov, nv) -> checkPass.run());

        // Phone
        VBox phoneBox = new VBox(6);
        Label phoneLbl = new Label("Phone Number:*");
        phoneLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        TextField phoneField = new TextField();
        phoneField.setPromptText("e.g. +1 555-0199");
        phoneBox.getChildren().addAll(phoneLbl, phoneField);

        // Address
        VBox addressBox = new VBox(6);
        Label addressLbl = new Label("Physical Address / Operation Base:*");
        addressLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        TextField addressField = new TextField();
        addressField.setPromptText("Street, City, Postal Code");
        addressBox.getChildren().addAll(addressLbl, addressField);

        // Role-Specific Dynamic Field
        VBox specificBox = new VBox(6);
        Label specificLbl = new Label("Business / Organization Type:");
        specificLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        TextField specificField = new TextField();
        specificField.setPromptText("e.g. Restaurant, Bakery, Supermarket, Individual");
        specificBox.getChildren().addAll(specificLbl, specificField);

        // Dynamic listener for Role change
        roleCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if ("DONOR".equalsIgnoreCase(newVal)) {
                specificLbl.setText("Business / Organization Type:");
                specificField.setPromptText("e.g. Restaurant, Bakery, Supermarket, Individual");
            } else if ("NGO".equalsIgnoreCase(newVal)) {
                specificLbl.setText("NGO Registration / License Number:");
                specificField.setPromptText("e.g. NGO-REG-948271");
            } else if ("VOLUNTEER".equalsIgnoreCase(newVal)) {
                specificLbl.setText("Vehicle / Transport Mode:");
                specificField.setPromptText("e.g. Car, Motorcycle, Bicycle, Van");
            }
        });

        // Register Button
        Button registerBtn = UIComponents.createPrimaryButton("Create Account");
        registerBtn.setMaxWidth(Double.MAX_VALUE);
        registerBtn.setDefaultButton(true);
        registerBtn.setOnAction(e -> {
            controller.handleRegister(
                    nameField.getText(),
                    emailField.getText(),
                    passField.getText(),
                    confirmPassField.getText(),
                    roleCombo.getValue(),
                    phoneField.getText(),
                    addressField.getText(),
                    specificField.getText()
            );
        });

        HBox loginLinkBox = new HBox(6);
        loginLinkBox.setAlignment(Pos.CENTER);
        Label hasAccLbl = new Label("Already registered?");
        hasAccLbl.setStyle("-fx-text-fill: #64748B;");
        Hyperlink loginLink = new Hyperlink("Sign In Here");
        loginLink.setStyle("-fx-text-fill: #166534; -fx-font-weight: bold;");
        loginLink.setOnAction(e -> controller.navigateToLogin());
        loginLinkBox.getChildren().addAll(hasAccLbl, loginLink);

        card.getChildren().addAll(
                title, subtitle, roleBox, nameBox, emailBox, passRow, passHint,
                phoneBox, addressBox, specificBox, registerBtn, loginLinkBox
        );

        contentBox.getChildren().add(card);
        scroll.setContent(contentBox);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        root.getChildren().add(scroll);
        return root;
    }
}
