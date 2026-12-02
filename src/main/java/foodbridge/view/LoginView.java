package foodbridge.view;

import foodbridge.controller.LoginController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Modern split-screen authentication view for user login.
 */
public class LoginView {
    private final LoginController controller;
    private final AppView appView;

    public LoginView(LoginController controller, AppView appView) {
        this.controller = controller;
        this.appView = appView;
    }

    public Parent getView() {
        HBox root = new HBox();
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("auth-bg");

        // ---------------- Left Hero Pane ----------------
        VBox heroPane = new VBox(20);
        heroPane.getStyleClass().add("auth-hero-pane");
        heroPane.setAlignment(Pos.CENTER_LEFT);
        heroPane.setPrefWidth(460);

        Label logo = new Label("🌱 FoodBridge");
        logo.getStyleClass().add("auth-hero-title");

        Label tagline = new Label("Connecting Surplus Food to Communities in Need");
        tagline.getStyleClass().add("auth-hero-desc");
        tagline.setWrapText(true);

        VBox featureList = new VBox(14);
        featureList.setPadding(new Insets(24, 0, 0, 0));

        featureList.getChildren().addAll(
                createHeroFeature("🍲 Eliminate Food Waste", "Restaurants & businesses share edible surplus easily."),
                createHeroFeature("🤝 Empower NGOs", "Shelters & charities request meals with one click."),
                createHeroFeature("🚚 Volunteer Deliveries", "Community couriers deliver food safely & reliably."),
                createHeroFeature("📊 Transparency", "End-to-end tracking from kitchen to dining table.")
        );

        heroPane.getChildren().addAll(logo, tagline, featureList);
        HBox.setHgrow(heroPane, Priority.NEVER);

        // ---------------- Right Form Pane ----------------
        VBox formPane = new VBox(24);
        formPane.setAlignment(Pos.CENTER);
        formPane.setPadding(new Insets(40));
        HBox.setHgrow(formPane, Priority.ALWAYS);

        VBox card = new VBox(18);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(420);
        card.setAlignment(Pos.TOP_LEFT);

        Label title = new Label("Sign In");
        title.getStyleClass().add("auth-title");

        Label subtitle = new Label("Welcome back! Enter your credentials to continue.");
        subtitle.getStyleClass().add("auth-subtitle");

        VBox emailBox = new VBox(6);
        Label emailLbl = new Label("Email Address");
        emailLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        TextField emailField = new TextField();
        emailField.setPromptText("e.g. name@example.com");
        emailBox.getChildren().addAll(emailLbl, emailField);

        VBox passBox = new VBox(6);
        Label passLbl = new Label("Password");
        passLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        PasswordField passField = new PasswordField();
                passField.setPromptText("Enter password");
        passBox.getChildren().addAll(passLbl, passField);

        Button loginBtn = UIComponents.createPrimaryButton("Sign In to Account");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setDefaultButton(true); // pressing Enter signs in
        loginBtn.setOnAction(e -> controller.handleLogin(emailField.getText(), passField.getText()));

        // One-click demo accounts (handy for trying every role)
        Label demoTitle = new Label("Try a demo account:");
        demoTitle.getStyleClass().add("field-hint");
        FlowPane chips = new FlowPane(8, 8);
        String[][] demos = {
                {"🛡 Admin", "admin@foodbridge.local", "Admin@123"},
                {"🏪 Donor", "donor@bistro.local", "Donor@123"},
                {"🏢 NGO", "ngo@hopebank.local", "NGO@123"},
                {"🚴 Volunteer", "volunteer@courier.local", "Volunteer@123"}
        };
        for (String[] d : demos) {
            Button chip = new Button(d[0]);
            chip.getStyleClass().add("demo-chip");
            chip.setOnAction(e -> {
                emailField.setText(d[1]);
                passField.setText(d[2]);
                controller.handleLogin(d[1], d[2]);
            });
            chips.getChildren().add(chip);
        }
        VBox adminHint = new VBox(6, demoTitle, chips);

        HBox registerLinkBox = new HBox(6);
        registerLinkBox.setAlignment(Pos.CENTER);
        Label noAccLbl = new Label("Don't have an account?");
        noAccLbl.setStyle("-fx-text-fill: #64748B;");
        Hyperlink regLink = new Hyperlink("Register Now");
        regLink.setStyle("-fx-text-fill: #166534; -fx-font-weight: bold;");
        regLink.setOnAction(e -> controller.navigateToRegister());
        registerLinkBox.getChildren().addAll(noAccLbl, regLink);

        card.getChildren().addAll(title, subtitle, emailBox, passBox, loginBtn, adminHint, registerLinkBox);
        formPane.getChildren().add(card);

        root.getChildren().addAll(heroPane, formPane);
        return root;
    }

    private VBox createHeroFeature(String title, String desc) {
        VBox box = new VBox(2);
        Label t = new Label(title);
        t.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 14px;");
        Label d = new Label(desc);
        d.setStyle("-fx-text-fill: #DCFCE7; -fx-font-size: 12px;");
        box.getChildren().addAll(t, d);
        return box;
    }
}
