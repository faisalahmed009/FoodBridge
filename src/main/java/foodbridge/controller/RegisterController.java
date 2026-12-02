package foodbridge.controller;

import foodbridge.service.AuthenticationService;
import foodbridge.view.AppView;
import foodbridge.view.UIComponents;
import javafx.scene.control.Alert;

/**
 * Controller handling user registration inputs and validation.
 */
public class RegisterController {
    private final AppView appView;
    private final AuthenticationService authService;

    public RegisterController(AppView appView, AuthenticationService authService) {
        this.appView = appView;
        this.authService = authService;
    }

    public void handleRegister(String name, String email, String password, String confirmPassword,
                               String role, String phone, String address, String roleSpecific) {
        if (password == null || !password.equals(confirmPassword)) {
            UIComponents.showAlert(Alert.AlertType.ERROR, "Registration Error", "Passwords do not match.");
            return;
        }

        try {
            authService.register(name, email, password, role, phone, address, roleSpecific);
            UIComponents.showAlert(Alert.AlertType.INFORMATION, "Registration Successful",
                    "Your account has been created! Please log in.");
            appView.showLogin();
        } catch (Exception e) {
            UIComponents.showAlert(Alert.AlertType.ERROR, "Registration Error", e.getMessage());
        }
    }

    public void navigateToLogin() {
        appView.showLogin();
    }
}
