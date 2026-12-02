package foodbridge.controller;

import foodbridge.model.User;
import foodbridge.service.AuthenticationService;
import foodbridge.view.AppView;
import foodbridge.view.UIComponents;
import javafx.scene.control.Alert;

/**
 * Controller handling user login actions and validation.
 */
public class LoginController {
    private final AppView appView;
    private final AuthenticationService authService;

    public LoginController(AppView appView, AuthenticationService authService) {
        this.appView = appView;
        this.authService = authService;
    }

    public void handleLogin(String email, String password) {
        try {
            User user = authService.login(email, password);
            appView.showDashboard();
        } catch (Exception e) {
            UIComponents.showAlert(Alert.AlertType.ERROR, "Login Failed", e.getMessage());
        }
    }

    public void navigateToRegister() {
        appView.showRegister();
    }
}
