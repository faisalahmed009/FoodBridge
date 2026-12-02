package foodbridge.view;

import foodbridge.controller.DashboardController;
import foodbridge.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

/**
 * Modern dashboard view with responsive sidebar navigation and dynamic content staging.
 */
public class DashboardView {
    private final DashboardController controller;
    private final User currentUser;

    private Label headerTitleLbl;
    private Label notifCountBadge;
    private ScrollPane contentScrollPane;
    private VBox contentContainer;
    private final List<Button> navButtons = new ArrayList<>();
    private final Map<String, Button> navByKey = new HashMap<>();

    public DashboardView(DashboardController controller, User currentUser) {
        this.controller = controller;
        this.currentUser = currentUser;
    }

    public Parent getView() {
        BorderPane root = new BorderPane();

        // 1. Sidebar Navigation (Left)
        VBox sidebar = buildSidebar();
        root.setLeft(sidebar);

        // 2. Main Layout (Center)
        BorderPane mainArea = new BorderPane();

        // 2a. Top Header
        HBox header = buildHeader();
        mainArea.setTop(header);

        // 2b. Scrollable Content Area
        contentContainer = new VBox(20);
        contentContainer.getStyleClass().add("content-area");

        contentScrollPane = new ScrollPane(contentContainer);
        contentScrollPane.setFitToWidth(true);
        contentScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        mainArea.setCenter(contentScrollPane);

        root.setCenter(mainArea);
        return root;
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.getStyleClass().add("sidebar");

        // Brand Logo & Title
        VBox brandBox = new VBox(4);
        brandBox.setPadding(new Insets(0, 0, 16, 0));
        Label logo = new Label("🌱 FoodBridge");
        logo.getStyleClass().add("sidebar-brand-title");
        Label subtitle = new Label("Community Food Platform");
        subtitle.getStyleClass().add("sidebar-brand-subtitle");
        brandBox.getChildren().addAll(logo, subtitle);
        sidebar.getChildren().add(brandBox);

        // Navigation Sections
        Label menuLabel = new Label("NAVIGATION");
        menuLabel.getStyleClass().add("sidebar-section-label");
        sidebar.getChildren().add(menuLabel);

        // Common: Overview
        Button overviewBtn = createNavButton("overview", "📊  Overview", () -> controller.loadOverview());
        sidebar.getChildren().add(overviewBtn);

        String role = currentUser.getRole().toUpperCase();
        if ("ADMIN".equals(role)) {
            sidebar.getChildren().add(createNavButton("users", "👥  User Directory", () -> controller.loadUsers()));
            sidebar.getChildren().add(createNavButton("donations", "🍲  All Donations", () -> controller.loadDonations()));
            sidebar.getChildren().add(createNavButton("requests", "📋  All Requests", () -> controller.loadRequests()));
            sidebar.getChildren().add(createNavButton("deliveries", "🚚  All Deliveries", () -> controller.loadDeliveries()));
            sidebar.getChildren().add(createNavButton("complaints", "⚠️  Complaints Support", () -> controller.loadComplaints()));
            sidebar.getChildren().add(createNavButton("reports", "📈  System Reports", () -> controller.loadReports()));
        } else if ("DONOR".equals(role)) {
            sidebar.getChildren().add(createNavButton("donations", "🍲  My Food Listings", () -> controller.loadDonations()));
            sidebar.getChildren().add(createNavButton("requests", "📋  Incoming Requests", () -> controller.loadRequests()));
            sidebar.getChildren().add(createNavButton("complaints", "⚠️  Support Tickets", () -> controller.loadComplaints()));
        } else if ("NGO".equals(role)) {
            sidebar.getChildren().add(createNavButton("donations", "🍲  Browse Food", () -> controller.loadDonations()));
            sidebar.getChildren().add(createNavButton("requests", "📋  My Requests", () -> controller.loadRequests()));
            sidebar.getChildren().add(createNavButton("deliveries", "🚚  Delivery Status", () -> controller.loadDeliveries()));
            sidebar.getChildren().add(createNavButton("complaints", "⚠️  Support Tickets", () -> controller.loadComplaints()));
        } else if ("VOLUNTEER".equals(role)) {
            sidebar.getChildren().add(createNavButton("deliveries", "🚚  Delivery Missions", () -> controller.loadDeliveries()));
            sidebar.getChildren().add(createNavButton("complaints", "⚠️  Support Tickets", () -> controller.loadComplaints()));
        }

        // Notifications
        sidebar.getChildren().add(createNavButton("notifications", "🔔  Notifications", () -> controller.loadNotifications()));

        // Spacer pushing logout to bottom
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().add(spacer);

        // User info footer in sidebar
        VBox userFooter = new VBox(4);
        userFooter.setPadding(new Insets(12, 4, 8, 4));
        Label userName = new Label(currentUser.getName());
        userName.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 13px;");
        Label userRole = new Label(currentUser.getRole());
        userRole.setStyle("-fx-text-fill: #86EFAC; -fx-font-size: 11px;");
        userFooter.getChildren().addAll(userName, userRole);
        sidebar.getChildren().add(userFooter);

        // Logout Button
        Button logoutBtn = new Button("🚪  Sign Out");
        logoutBtn.getStyleClass().add("sidebar-logout-btn");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> controller.handleLogout());
        sidebar.getChildren().add(logoutBtn);

        // Default active to overview
        setActiveNav(overviewBtn);
        return sidebar;
    }

    private Button createNavButton(String key, String text, Runnable action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("sidebar-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnAction(e -> {
            setActiveNav(btn);
            action.run();
        });
        navButtons.add(btn);
        navByKey.put(key, btn);
        return btn;
    }

    private void setActiveNav(Button target) {
        for (Button btn : navButtons) {
            btn.getStyleClass().remove("sidebar-btn-active");
        }
        if (!target.getStyleClass().contains("sidebar-btn-active")) {
            target.getStyleClass().add("sidebar-btn-active");
        }
    }

    private HBox buildHeader() {
        HBox header = new HBox(16);
        header.getStyleClass().add("top-header");
        header.setAlignment(Pos.CENTER_LEFT);

        headerTitleLbl = new Label("Dashboard Overview");
        headerTitleLbl.getStyleClass().add("header-page-title");
        header.getChildren().add(headerTitleLbl);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().add(spacer);

        // Role Badge
        Label roleBadge = new Label(currentUser.getRole());
        roleBadge.getStyleClass().add("header-user-badge");

        // Notification Icon Pill
        Button notifBtn = new Button("🔔");
        notifBtn.setStyle("-fx-background-color: #F1F5F9; -fx-background-radius: 20px; -fx-cursor: hand; -fx-font-size: 13px;");
        notifBtn.setTooltip(new javafx.scene.control.Tooltip("Notifications"));
        notifBtn.setOnAction(e -> { highlight("notifications"); controller.loadNotifications(); });

        notifCountBadge = new Label("");
        notifCountBadge.setStyle("-fx-background-color: #DC2626; -fx-text-fill: white; -fx-font-size: 10px; -fx-padding: 1px 6px; -fx-background-radius: 10px;");
        notifCountBadge.setVisible(false);
        notifCountBadge.setManaged(false);

        HBox notifBox = new HBox(4, notifBtn, notifCountBadge);
        notifBox.setAlignment(Pos.CENTER);

        HBox userInfo = new HBox(10, notifBox, roleBadge);
        userInfo.setAlignment(Pos.CENTER);
        header.getChildren().add(userInfo);

        return header;
    }

    public void setHeaderTitle(String title) {
        if (headerTitleLbl != null) {
            headerTitleLbl.setText(title);
        }
    }

    public void setContent(Node node) {
        if (contentContainer != null) {
            contentContainer.getChildren().clear();
            contentContainer.getChildren().add(node);
            contentScrollPane.setVvalue(0);
        }
    }

    /** Highlights the sidebar entry for the view currently displayed. */
    public void highlight(String key) {
        Button b = navByKey.get(key);
        if (b != null) setActiveNav(b);
    }

    /** Shows the live unread-notification count next to the bell. */
    public void refreshNotificationBadge() {
        if (notifCountBadge == null) return;
        int n = controller.getUnreadCount();
        notifCountBadge.setText(n > 99 ? "99+" : String.valueOf(n));
        notifCountBadge.setVisible(n > 0);
        notifCountBadge.setManaged(n > 0);
    }
}
