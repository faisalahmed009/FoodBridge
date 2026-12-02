package foodbridge.view;

import foodbridge.controller.*;
import foodbridge.repository.FileStorage;
import foodbridge.service.*;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main application coordinator and scene navigator.
 * Initializes all core services and swaps views between Login, Register, and Dashboard.
 */
public class AppView {
    private final Stage primaryStage;

    // Services
    private final FileStorage storage;
    private final NotificationService notificationService;
    private final AuthenticationService authService;
    private final DonationService donationService;
    private final DeliveryService deliveryService;
    private final RequestService requestService;
    private final ComplaintService complaintService;
    private final ReportService reportService;

    // Controllers
    private final LoginController loginController;
    private final RegisterController registerController;
    private final DashboardController dashboardController;
    private final DonationController donationController;
    private final RequestController requestController;
    private final DeliveryController deliveryController;
    private final ComplaintController complaintController;
    private final AdminController adminController;

    private static final String CSS_PATH = "/foodbridge/css/style.css";

    public AppView(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.primaryStage.setMinWidth(900);
        this.primaryStage.setMinHeight(600);
        UIComponents.setOwner(primaryStage);

        // Initialize Services
        this.storage = new FileStorage();
        this.notificationService = new NotificationService(storage);
        this.authService = new AuthenticationService(storage);
        this.donationService = new DonationService(storage, notificationService, authService);
        this.deliveryService = new DeliveryService(storage, notificationService, authService);
        this.requestService = new RequestService(storage, donationService, deliveryService, notificationService, authService);
        this.complaintService = new ComplaintService(storage, notificationService, authService);
        this.reportService = new ReportService(authService, donationService, requestService, deliveryService, complaintService);

        // Initialize Specialized Controllers
        this.loginController = new LoginController(this, authService);
        this.registerController = new RegisterController(this, authService);
        this.donationController = new DonationController(donationService, authService);
        this.requestController = new RequestController(requestService, donationService, authService);
        this.deliveryController = new DeliveryController(deliveryService, authService);
        this.complaintController = new ComplaintController(complaintService, authService);
        this.adminController = new AdminController(authService, reportService);
        this.dashboardController = new DashboardController(
                this, authService, reportService, donationService,
                requestService, deliveryService, complaintService, notificationService,
                donationController, requestController, deliveryController, complaintController, adminController
        );
    }

    public void showLogin() {
        LoginView loginView = new LoginView(loginController, this);
        Scene scene = new Scene(loginView.getView(), 1050, 680);
        applyStyles(scene);
        primaryStage.setTitle("FoodBridge - Login");
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public void showRegister() {
        RegisterView registerView = new RegisterView(registerController, this);
        Scene scene = new Scene(registerView.getView(), 1050, 720);
        applyStyles(scene);
        primaryStage.setTitle("FoodBridge - Register");
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public void showDashboard() {
        DashboardView dashboardView = new DashboardView(dashboardController, authService.getCurrentUser());
        // Build the UI first, THEN hand it to the controller (otherwise the first page renders into nothing)
        Scene scene = new Scene(dashboardView.getView(), 1200, 780);
        dashboardController.setView(dashboardView);
        applyStyles(scene);
        primaryStage.setTitle("FoodBridge - Dashboard [" + authService.getCurrentUser().getRole() + "]");
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    private void applyStyles(Scene scene) {
        if (getClass().getResource(CSS_PATH) != null) {
            scene.getStylesheets().add(getClass().getResource(CSS_PATH).toExternalForm());
        }
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public AuthenticationService getAuthService() {
        return authService;
    }

    public NotificationService getNotificationService() {
        return notificationService;
    }
}
