package foodbridge.view;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import javafx.stage.Popup;
import javafx.stage.Window;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * Reusable UI helper component factory.
 * Provides consistent styling, cards, status badges, buttons, and dialogs.
 */
public class UIComponents {

    /** An action that may fail with a user-readable message. */
    @FunctionalInterface
    public interface DialogAction {
        void run() throws Exception;
    }

    private static Window owner;

    public static void setOwner(Window window) {
        owner = window;
    }

    /**
     * Wires a dialog's OK button to an action. If the action throws, the message is shown and the
     * dialog STAYS OPEN so the user keeps everything they typed; otherwise the dialog closes.
     */
    public static void bindDialogAction(Dialog<Boolean> dialog, ButtonType okType, DialogAction action) {
        dialog.setResultConverter(btn -> btn == okType);
        Node okButton = dialog.getDialogPane().lookupButton(okType);
        okButton.addEventFilter(ActionEvent.ACTION, ev -> {
            try {
                action.run();
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.WARNING, "Check your input", "Please enter valid numbers (e.g. 12 or 2.5).");
                ev.consume();
            } catch (Exception ex) {
                showAlert(Alert.AlertType.WARNING, "Please check", ex.getMessage());
                ev.consume();
            }
        });
    }

    /** Parses a strictly positive number with a friendly error. */
    public static double parsePositive(String text, String fieldName) throws Exception {
        try {
            double v = Double.parseDouble(text == null ? "" : text.trim().replace(',', '.'));
            if (Double.isNaN(v) || Double.isInfinite(v) || v <= 0) throw new NumberFormatException();
            return v;
        } catch (NumberFormatException e) {
            throw new Exception(fieldName + " must be a number greater than zero.");
        }
    }

    /** Non-blocking confirmation message that fades away on its own. */
    public static void toast(String message) {
        Platform.runLater(() -> {
            Window w = owner;
            if (w == null || !w.isShowing()) return;
            Label lbl = new Label("✔  " + message);
            lbl.getStyleClass().add("toast");
            lbl.setWrapText(true);
            lbl.setMaxWidth(420);
            Popup popup = new Popup();
            popup.getContent().add(lbl);
            popup.show(w);
            popup.setX(w.getX() + (w.getWidth() - popup.getWidth()) / 2);
            popup.setY(w.getY() + w.getHeight() - popup.getHeight() - 60);
            PauseTransition wait = new PauseTransition(Duration.seconds(2.4));
            wait.setOnFinished(e -> {
                FadeTransition fade = new FadeTransition(Duration.millis(400), lbl);
                fade.setToValue(0);
                fade.setOnFinished(ev -> popup.hide());
                fade.play();
            });
            wait.play();
        });
    }

    /** Colour-coded "expires in N days" label. */
    public static Label createExpiryLabel(String expiryDate, String status) {
        Label l = new Label();
        if (!"AVAILABLE".equalsIgnoreCase(status)) {
            l.setText(expiryDate);
            return l;
        }
        try {
            long days = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(expiryDate.trim()));
            if (days < 0) { l.setText("Expired"); l.setStyle("-fx-text-fill: #B91C1C; -fx-font-weight: bold;"); }
            else if (days == 0) { l.setText("⚠ Expires today"); l.setStyle("-fx-text-fill: #B91C1C; -fx-font-weight: bold;"); }
            else if (days == 1) { l.setText("⏰ Tomorrow"); l.setStyle("-fx-text-fill: #B45309; -fx-font-weight: bold;"); }
            else if (days <= 3) { l.setText("⏰ " + days + " days left"); l.setStyle("-fx-text-fill: #B45309;"); }
            else { l.setText(expiryDate + "  (" + days + "d)"); l.setStyle("-fx-text-fill: #166534;"); }
        } catch (Exception e) {
            l.setText(expiryDate);
        }
        return l;
    }

    public static VBox createEmptyState(String icon, String title, String hint) {
        VBox box = new VBox(6);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));
        Label i = new Label(icon);
        i.setStyle("-fx-font-size: 34px;");
        Label t = new Label(title);
        t.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #334155;");
        Label h = new Label(hint);
        h.setStyle("-fx-text-fill: #64748B;");
        h.setWrapText(true);
        h.setAlignment(Pos.CENTER);
        box.getChildren().addAll(i, t, h);
        return box;
    }

    public static VBox createBanner(String title, String subtitle) {
        VBox banner = new VBox(4);
        banner.getStyleClass().add("banner");
        Label t = new Label(title);
        t.getStyleClass().add("banner-title");
        Label s = new Label(subtitle);
        s.getStyleClass().add("banner-subtitle");
        s.setWrapText(true);
        banner.getChildren().addAll(t, s);
        return banner;
    }

    public static VBox createStatCard(String icon, String label, String value) {
        VBox card = new VBox(6);
        card.getStyleClass().add("stat-card");
        HBox.setHgrow(card, Priority.ALWAYS);

        Label iconLbl = new Label(icon);
        iconLbl.getStyleClass().add("stat-icon");

        Label valLbl = new Label(value);
        valLbl.getStyleClass().add("stat-value");

        Label labelLbl = new Label(label);
        labelLbl.getStyleClass().add("stat-label");

        card.getChildren().addAll(iconLbl, valLbl, labelLbl);
        return card;
    }

    public static VBox createCard(String title, String subtitle, Node content) {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");

        if (title != null && !title.isEmpty()) {
            VBox header = new VBox(2);
            Label titleLbl = new Label(title);
            titleLbl.getStyleClass().add("card-title");
            header.getChildren().add(titleLbl);

            if (subtitle != null && !subtitle.isEmpty()) {
                Label subtitleLbl = new Label(subtitle);
                subtitleLbl.getStyleClass().add("card-subtitle");
                header.getChildren().add(subtitleLbl);
            }
            card.getChildren().add(header);
        }

        if (content != null) {
            VBox.setVgrow(content, Priority.ALWAYS);
            card.getChildren().add(content);
        }
        return card;
    }

    public static Label createBadge(String status) {
        if (status == null) status = "UNKNOWN";
        String s = status.toUpperCase();
        Label badge = new Label(s.replace('_', ' '));
        badge.getStyleClass().add("badge");
        String cls;
        switch (s) {
            case "AVAILABLE": case "APPROVED": case "DELIVERED": case "RESOLVED": cls = "badge-available"; break;
            case "PENDING": case "ASSIGNED": case "IN_REVIEW": case "OPEN": cls = "badge-pending"; break;
            case "RESERVED": case "IN_TRANSIT": case "PICKED_UP": cls = "badge-reserved"; break;
            case "COMPLETED": cls = "badge-completed"; break;
            case "REJECTED": case "CANCELLED": case "EXPIRED": cls = "badge-rejected"; break;
            case "ADMIN": cls = "badge-role-admin"; break;
            case "DONOR": cls = "badge-role-donor"; break;
            case "NGO": cls = "badge-role-ngo"; break;
            case "VOLUNTEER": cls = "badge-role-volunteer"; break;
            default: cls = "badge-pending";
        }
        badge.getStyleClass().add(cls);
        return badge;
    }

    public static Button createPrimaryButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("btn-primary");
        return btn;
    }

    public static Button createSecondaryButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("btn-secondary");
        return btn;
    }

    public static Button createDangerButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("btn-danger");
        return btn;
    }

    public static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static boolean showConfirmation(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
}
