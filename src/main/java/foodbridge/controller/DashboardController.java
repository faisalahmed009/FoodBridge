package foodbridge.controller;

import foodbridge.model.*;
import foodbridge.service.*;
import foodbridge.view.AppView;
import foodbridge.view.DashboardView;
import foodbridge.view.UIComponents;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Main Controller orchestrating role-based dashboard navigation and view switching.
 */
public class DashboardController {
    private final AppView appView;
    private final AuthenticationService authService;
    private final ReportService reportService;
    private final DonationService donationService;
    private final RequestService requestService;
    private final DeliveryService deliveryService;
    private final ComplaintService complaintService;
    private final NotificationService notificationService;

    // Sub-controllers
    private final DonationController donationController;
    private final RequestController requestController;
    private final DeliveryController deliveryController;
    private final ComplaintController complaintController;
    private final AdminController adminController;

    private DashboardView dashboardView;

    public DashboardController(AppView appView, AuthenticationService authService, ReportService reportService,
                               DonationService donationService, RequestService requestService,
                               DeliveryService deliveryService, ComplaintService complaintService,
                               NotificationService notificationService, DonationController donationController,
                               RequestController requestController, DeliveryController deliveryController,
                               ComplaintController complaintController, AdminController adminController) {
        this.appView = appView;
        this.authService = authService;
        this.reportService = reportService;
        this.donationService = donationService;
        this.requestService = requestService;
        this.deliveryService = deliveryService;
        this.complaintService = complaintService;
        this.notificationService = notificationService;
        this.donationController = donationController;
        this.requestController = requestController;
        this.deliveryController = deliveryController;
        this.complaintController = complaintController;
        this.adminController = adminController;
    }

    /** Re-runs whichever view is currently on screen (used after any action changes data). */
    private Runnable currentReload = null;

    private void refresh() {
        if (currentReload != null) currentReload.run();
    }

    public int getUnreadCount() {
        User u = authService.getCurrentUser();
        return u == null ? 0 : notificationService.getUnreadCount(u.getId());
    }

    /** Common start-of-view bookkeeping: title, sidebar highlight and notification badge. */
    private void beginView(String key, String title, Runnable reload) {
        this.currentReload = reload;
        dashboardView.setHeaderTitle(title);
        dashboardView.highlight(key);
        dashboardView.refreshNotificationBadge();
    }

    private static String greeting() {
        int h = LocalTime.now().getHour();
        return h < 12 ? "Good morning" : (h < 18 ? "Good afternoon" : "Good evening");
    }

    private static String fmt(double v) {
        return v == Math.floor(v) ? String.valueOf((long) v) : String.format(Locale.US, "%.1f", v);
    }

    public void setView(DashboardView view) {
        this.dashboardView = view;
        loadOverview();
    }

    public void handleLogout() {
        boolean confirmed = UIComponents.showConfirmation("Logout", "Are you sure you want to log out?", "");
        if (confirmed) {
            authService.logout();
            appView.showLogin();
        }
    }

    // ==========================================
    // 1. OVERVIEW VIEW
    // ==========================================
    public void loadOverview() {
        beginView("overview", "Dashboard Overview", this::loadOverview);
        User user = authService.getCurrentUser();
        VBox root = new VBox(20);
        String today = java.time.LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH));
        String role = user.getRole().toUpperCase();

        // Food rescued so far (completed donations)
        Map<String, Double> rescued = reportService.getFoodRescuedByUnit();
        String rescuedText = rescued.isEmpty() ? "None yet" :
                rescued.entrySet().stream().map(e -> fmt(e.getValue()) + " " + e.getKey()).collect(Collectors.joining(" • "));

        if ("ADMIN".equals(role)) {
            root.getChildren().add(UIComponents.createBanner(greeting() + ", " + user.getName() + " 👋",
                    today + "  •  Food rescued so far: " + rescuedText));

            HBox row1 = new HBox(14);
            row1.getChildren().addAll(
                    UIComponents.createStatCard("👥", "Total Users", String.valueOf(reportService.getTotalUsers())),
                    UIComponents.createStatCard("🏪", "Donors", String.valueOf(reportService.getTotalDonors())),
                    UIComponents.createStatCard("🏢", "NGOs", String.valueOf(reportService.getTotalNGOs())),
                    UIComponents.createStatCard("🚴", "Volunteers", String.valueOf(reportService.getTotalVolunteers()))
            );

            HBox row2 = new HBox(14);
            row2.getChildren().addAll(
                    UIComponents.createStatCard("🍲", "Total Donations", String.valueOf(reportService.getTotalDonations())),
                    UIComponents.createStatCard("✅", "Available", String.valueOf(reportService.getAvailableDonations())),
                    UIComponents.createStatCard("⏳", "Pending Requests", String.valueOf(reportService.getPendingRequests())),
                    UIComponents.createStatCard("🚚", "Active Deliveries", String.valueOf(reportService.getActiveDeliveries())),
                    UIComponents.createStatCard("🎉", "Completed Deliveries", String.valueOf(reportService.getCompletedDeliveries()))
            );

            TableView<ActivityLog> actTable = createActivityTable(authService.getActivityLogs().stream().limit(15).collect(Collectors.toList()));
            VBox actCard = UIComponents.createCard("Recent System Activity", "The latest 15 actions across the platform (full history under System Reports)", actTable);

            root.getChildren().addAll(row1, row2, actCard);
        } else if ("DONOR".equals(role)) {
            List<FoodDonation> myDonations = donationService.getDonationsByDonor(user.getId());
            long availableCount = myDonations.stream().filter(d -> "AVAILABLE".equalsIgnoreCase(d.getStatus())).count();
            long completedCount = myDonations.stream().filter(d -> "COMPLETED".equalsIgnoreCase(d.getStatus())).count();
            List<DonationRequest> pending = requestService.getRequestsForDonor(user.getId()).stream()
                    .filter(r -> "PENDING".equalsIgnoreCase(r.getStatus())).collect(Collectors.toList());

            String sub = pending.isEmpty() ? "You're all caught up - no requests waiting. " + today
                    : "You have " + pending.size() + " request(s) waiting for your decision.";
            root.getChildren().add(UIComponents.createBanner(greeting() + ", " + user.getName() + " 👋", sub));

            HBox stats = new HBox(16);
            stats.getChildren().addAll(
                    UIComponents.createStatCard("🍲", "My Total Donations", String.valueOf(myDonations.size())),
                    UIComponents.createStatCard("🟢", "Active Listings", String.valueOf(availableCount)),
                    UIComponents.createStatCard("📩", "Awaiting My Decision", String.valueOf(pending.size())),
                    UIComponents.createStatCard("🎉", "Delivered To NGOs", String.valueOf(completedCount))
            );

            Button addBtn = UIComponents.createPrimaryButton("+ Publish New Surplus Food");
            addBtn.setOnAction(e -> {
                if (donationController.showAddDonationDialog()) {
                    refresh();
                }
            });
            root.getChildren().addAll(stats, new HBox(12, addBtn));

            if (!pending.isEmpty()) {
                TableView<DonationRequest> reqTable = createRequestTable(pending, true);
                root.getChildren().add(UIComponents.createCard("⏳ Requests Waiting For You",
                        "Approve to reserve the food and dispatch a volunteer", reqTable));
            }
            TableView<FoodDonation> donTable = createDonationTable(myDonations, true);
            root.getChildren().add(UIComponents.createCard("My Food Donations", "Manage your listed surplus food batches", donTable));
        } else if ("NGO".equals(role)) {
            List<DonationRequest> myRequests = requestService.getRequestsByNgo(user.getId());
            long pendingCount = myRequests.stream().filter(r -> "PENDING".equalsIgnoreCase(r.getStatus())).count();
            long approvedCount = myRequests.stream().filter(r -> "APPROVED".equalsIgnoreCase(r.getStatus())).count();
            long receivedCount = myRequests.stream().filter(r -> "COMPLETED".equalsIgnoreCase(r.getStatus())).count();
            int availableFood = donationService.getAvailableDonations().size();

            root.getChildren().add(UIComponents.createBanner(greeting() + ", " + user.getName() + " 👋",
                    availableFood == 0 ? "No food is listed right now - check back soon. " + today
                            : availableFood + " food batch(es) are available to request right now."));

            HBox stats = new HBox(16);
            stats.getChildren().addAll(
                    UIComponents.createStatCard("🍲", "Available Food", String.valueOf(availableFood)),
                    UIComponents.createStatCard("⏳", "Pending Requests", String.valueOf(pendingCount)),
                    UIComponents.createStatCard("✅", "Approved (On The Way)", String.valueOf(approvedCount)),
                    UIComponents.createStatCard("📦", "Received", String.valueOf(receivedCount))
            );

            Button browseBtn = UIComponents.createPrimaryButton("Browse Available Food");
            browseBtn.setOnAction(e -> loadDonations());

            TableView<DonationRequest> reqTable = createRequestTable(myRequests, false);
            VBox reqCard = UIComponents.createCard("My Requests Status", "Track your meal requests and approval progress", reqTable);

            root.getChildren().addAll(stats, new HBox(12, browseBtn), reqCard);
        } else if ("VOLUNTEER".equals(role)) {
            List<Delivery> available = deliveryService.getAvailableDeliveries();
            List<Delivery> myDeliveries = deliveryService.getDeliveriesByVolunteer(user.getId());
            List<Delivery> active = myDeliveries.stream()
                    .filter(d -> !"DELIVERED".equalsIgnoreCase(d.getStatus())).collect(Collectors.toList());
            long doneCount = myDeliveries.stream().filter(d -> "DELIVERED".equalsIgnoreCase(d.getStatus())).count();

            root.getChildren().add(UIComponents.createBanner(greeting() + ", " + user.getName() + " 👋",
                    available.isEmpty() ? "No open missions right now. " + today
                            : available.size() + " mission(s) are waiting for a volunteer!"));

            HBox stats = new HBox(16);
            stats.getChildren().addAll(
                    UIComponents.createStatCard("📦", "Available Missions", String.valueOf(available.size())),
                    UIComponents.createStatCard("🚚", "My Active Deliveries", String.valueOf(active.size())),
                    UIComponents.createStatCard("🏆", "Completed Missions", String.valueOf(doneCount))
            );
            root.getChildren().add(stats);

            if (!active.isEmpty()) {
                root.getChildren().add(UIComponents.createCard("🚚 My Active Missions",
                        "Update progress as you pick up and deliver", createDeliveryTable(active, false)));
            }
            root.getChildren().add(UIComponents.createCard("Missions Ready For Pickup",
                    "Accept an available delivery to start distribution", createDeliveryTable(available, true)));
        }

        dashboardView.setContent(root);
    }

    // ==========================================
    // 2. DONATIONS VIEW
    // ==========================================
    public void loadDonations() {
        User user = authService.getCurrentUser();
        beginView("donations", "Food Donations Catalog", this::loadDonations);
        VBox root = new VBox(16);

        // Filter Bar
        HBox filterBar = new HBox(12);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        TextField searchField = new TextField();
        searchField.setPromptText("Search food, donor or location...");
        searchField.setPrefWidth(260);

        ComboBox<String> catFilter = new ComboBox<>();
        catFilter.getItems().addAll("ALL", "Cooked Food", "Fruits", "Vegetables", "Bakery", "Packaged Food", "Other");
        catFilter.setValue("ALL");

        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("ALL", "AVAILABLE", "RESERVED", "COMPLETED", "EXPIRED", "CANCELLED");
        statusFilter.setValue("ALL");

        Button addDonationBtn = UIComponents.createPrimaryButton("+ Add Food Donation");
        addDonationBtn.setVisible("DONOR".equalsIgnoreCase(user.getRole()));
        addDonationBtn.setManaged("DONOR".equalsIgnoreCase(user.getRole()));

        filterBar.getChildren().addAll(
                new Label("Search:"), searchField,
                new Label("Category:"), catFilter,
                new Label("Status:"), statusFilter,
                addDonationBtn
        );

        // NGOs mainly want to see what they can request right now
        boolean isDonor = "DONOR".equalsIgnoreCase(user.getRole());
        if ("NGO".equalsIgnoreCase(user.getRole())) {
            statusFilter.setValue("AVAILABLE");
        }

        TableView<FoodDonation> table = createDonationTable(List.of(), isDonor);
        table.setPlaceholder(UIComponents.createEmptyState("🍽", "No food matches your filters",
                isDonor ? "Use “+ Add Food Donation” to share your surplus." : "Try clearing the search or switching the status filter."));

        Runnable refreshFilter = () -> {
            List<FoodDonation> filtered = new java.util.ArrayList<>(
                    donationService.searchDonations(searchField.getText(), catFilter.getValue(), statusFilter.getValue()));
            if (isDonor) {
                filtered.removeIf(d -> !d.getDonorId().equals(user.getId()));
            }
            table.setItems(FXCollections.observableArrayList(filtered));
        };
        refreshFilter.run();

        searchField.textProperty().addListener((obs, o, n) -> refreshFilter.run());
        catFilter.valueProperty().addListener((obs, o, n) -> refreshFilter.run());
        statusFilter.valueProperty().addListener((obs, o, n) -> refreshFilter.run());

        addDonationBtn.setOnAction(e -> {
            if (donationController.showAddDonationDialog()) {
                refreshFilter.run();
            }
        });

        VBox card = UIComponents.createCard("Surplus Food Listings", "Live inventory of all registered food batches", table);
        root.getChildren().addAll(filterBar, card);
        dashboardView.setContent(root);
    }

    // ==========================================
    // 3. REQUESTS VIEW
    // ==========================================
    public void loadRequests() {
        User user = authService.getCurrentUser();
        beginView("requests", "Donation Requests", this::loadRequests);
        VBox root = new VBox(16);

        List<DonationRequest> list;
        boolean isDonor = "DONOR".equalsIgnoreCase(user.getRole());
        if (isDonor) {
            list = requestService.getRequestsForDonor(user.getId());
        } else if ("NGO".equalsIgnoreCase(user.getRole())) {
            list = requestService.getRequestsByNgo(user.getId());
        } else {
            list = requestService.getAllRequests();
        }

        TableView<DonationRequest> table = createRequestTable(list, isDonor);
        VBox card = UIComponents.createCard("Food Requests Workflow",
                isDonor ? "Approve or decline requests from verified NGOs" : "Track status of community food allocation requests", table);

        root.getChildren().add(card);
        dashboardView.setContent(root);
    }

    // ==========================================
    // 4. DELIVERIES VIEW
    // ==========================================
    public void loadDeliveries() {
        User user = authService.getCurrentUser();
        beginView("deliveries", "Delivery Missions", this::loadDeliveries);
        VBox root = new VBox(16);

        if ("VOLUNTEER".equalsIgnoreCase(user.getRole())) {
            TabPane tabPane = new TabPane();

            Tab tab1 = new Tab("Available Missions");
            tab1.setClosable(false);
            TableView<Delivery> availTable = createDeliveryTable(deliveryService.getAvailableDeliveries(), true);
            tab1.setContent(UIComponents.createCard("Unassigned Deliveries", "Accept missions ready for transportation", availTable));

            Tab tab2 = new Tab("My Deliveries");
            tab2.setClosable(false);
            TableView<Delivery> myTable = createDeliveryTable(deliveryService.getDeliveriesByVolunteer(user.getId()), false);
            tab2.setContent(UIComponents.createCard("My Assignments", "Update progress as you pickup and deliver food", myTable));

            tabPane.getTabs().addAll(tab1, tab2);
            root.getChildren().add(tabPane);
        } else {
            List<Delivery> visible = deliveryService.getAllDeliveries();
            if ("NGO".equalsIgnoreCase(user.getRole())) {
                visible = visible.stream().filter(d -> d.getNgoName().equalsIgnoreCase(user.getName())).collect(Collectors.toList());
            }
            TableView<Delivery> allTable = createDeliveryTable(visible, false);
            VBox card = UIComponents.createCard("NGO".equalsIgnoreCase(user.getRole()) ? "Deliveries To My Organisation" : "All Courier Deliveries", "Real-time dispatch and transit tracking", allTable);
            root.getChildren().add(card);
        }

        dashboardView.setContent(root);
    }

    // ==========================================
    // 5. COMPLAINTS VIEW
    // ==========================================
    public void loadComplaints() {
        User user = authService.getCurrentUser();
        beginView("complaints", "Complaints & Support Tickets", this::loadComplaints);
        VBox root = new VBox(16);

        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getRole());

        HBox topBar = new HBox(12);
        topBar.setAlignment(Pos.CENTER_LEFT);

        Button submitBtn = UIComponents.createPrimaryButton("+ Submit New Issue Ticket");
        submitBtn.setOnAction(e -> {
            if (complaintController.showSubmitComplaintDialog()) {
                loadComplaints();
            }
        });

        topBar.getChildren().add(submitBtn);

        List<Complaint> list = isAdmin ? complaintService.getAllComplaints() : complaintService.getComplaintsByUser(user.getId());
        TableView<Complaint> table = createComplaintTable(list, isAdmin);

        VBox card = UIComponents.createCard(
                isAdmin ? "Support & Grievance Tickets" : "My Submitted Tickets",
                isAdmin ? "Review, investigate, and resolve user complaints" : "View administrator resolution and feedback remarks",
                table
        );

        root.getChildren().addAll(topBar, card);
        dashboardView.setContent(root);
    }

    // ==========================================
    // 6. ADMIN USERS VIEW
    // ==========================================
    public void loadUsers() {
        beginView("users", "User Management", this::loadUsers);
        VBox root = new VBox(16);

        HBox filterBar = new HBox(12);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        TextField searchField = new TextField();
        searchField.setPromptText("Search by name, email, or phone...");
        searchField.setPrefWidth(280);

        ComboBox<String> roleFilter = new ComboBox<>();
        roleFilter.getItems().addAll("ALL", "ADMIN", "DONOR", "NGO", "VOLUNTEER");
        roleFilter.setValue("ALL");

        filterBar.getChildren().addAll(new Label("Search:"), searchField, new Label("Role:"), roleFilter);

        TableView<User> table = createUserTable(authService.getAllUsers());

        Runnable refresh = () -> {
            List<User> filtered = adminController.searchUsers(searchField.getText(), roleFilter.getValue());
            table.setItems(FXCollections.observableArrayList(filtered));
        };

        searchField.textProperty().addListener((obs, o, n) -> refresh.run());
        roleFilter.valueProperty().addListener((obs, o, n) -> refresh.run());

        VBox card = UIComponents.createCard("Registered System Users", "Directory of all users registered on FoodBridge", table);
        root.getChildren().addAll(filterBar, card);
        dashboardView.setContent(root);
    }

    // ==========================================
    // 7. ADMIN REPORTS VIEW
    // ==========================================
    public void loadReports() {
        beginView("reports", "System Analytics & Reports", this::loadReports);
        VBox root = new VBox(20);

        HBox stats1 = new HBox(14);
        stats1.getChildren().addAll(
                UIComponents.createStatCard("🍲", "Total Donations", String.valueOf(reportService.getTotalDonations())),
                UIComponents.createStatCard("🟢", "Available Batches", String.valueOf(reportService.getAvailableDonations())),
                UIComponents.createStatCard("🤝", "Approved / Allocated", String.valueOf(reportService.getApprovedDonations())),
                UIComponents.createStatCard("🎉", "Completed Distributions", String.valueOf(reportService.getCompletedDonations())),
                UIComponents.createStatCard("⚠️", "Expired Batches", String.valueOf(reportService.getExpiredDonations()))
        );

        HBox stats2 = new HBox(14);
        stats2.getChildren().addAll(
                UIComponents.createStatCard("👥", "Total Users", String.valueOf(reportService.getTotalUsers())),
                UIComponents.createStatCard("🏢", "Registered NGOs", String.valueOf(reportService.getTotalNGOs())),
                UIComponents.createStatCard("🚴", "Active Volunteers", String.valueOf(reportService.getTotalVolunteers())),
                UIComponents.createStatCard("🚚", "Deliveries Executed", String.valueOf(reportService.getCompletedDeliveries())),
                UIComponents.createStatCard("💬", "Open Complaints", String.valueOf(reportService.getOpenComplaints()))
        );

        // Category breakdown card with proportional bars
        VBox catBox = new VBox(10);
        Map<String, Integer> catMap = reportService.getDonationsByCategory();
        int max = catMap.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        if (catMap.isEmpty()) {
            catBox.getChildren().add(UIComponents.createEmptyState("📊", "No donations yet", "Categories will appear here once food is listed."));
        }
        for (Map.Entry<String, Integer> entry : catMap.entrySet()) {
            HBox catRow = new HBox(12);
            catRow.setAlignment(Pos.CENTER_LEFT);
            Label name = new Label(entry.getKey());
            name.setMinWidth(130);
            name.setStyle("-fx-font-weight: bold;");
            ProgressBar bar = new ProgressBar((double) entry.getValue() / max);
            bar.setPrefWidth(320);
            Label val = new Label(entry.getValue() + " donation(s)");
            val.setStyle("-fx-text-fill: #166534; -fx-font-weight: bold;");
            catRow.getChildren().addAll(name, bar, val);
            catBox.getChildren().add(catRow);
        }
        VBox catCard = UIComponents.createCard("Donation Distribution By Category", "Food categories shared across the platform", catBox);

        // Food rescued + top donors
        VBox impactBox = new VBox(8);
        Map<String, Double> rescued = reportService.getFoodRescuedByUnit();
        if (rescued.isEmpty()) {
            impactBox.getChildren().add(new Label("Nothing delivered yet - the first completed delivery will show up here."));
        } else {
            rescued.forEach((unit, qty) -> {
                Label l = new Label("🌍  " + fmt(qty) + " " + unit + " rescued and delivered");
                l.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #14532D;");
                impactBox.getChildren().add(l);
            });
        }
        Map<String, Long> byDonor = donationService.getAllDonations().stream()
                .collect(Collectors.groupingBy(FoodDonation::getDonorName, LinkedHashMap::new, Collectors.counting()));
        if (!byDonor.isEmpty()) {
            Label top = new Label("Top donors by listings");
            top.setStyle("-fx-font-weight: bold; -fx-padding: 8 0 0 0;");
            impactBox.getChildren().add(top);
            byDonor.entrySet().stream().sorted((x, y) -> Long.compare(y.getValue(), x.getValue())).limit(5)
                    .forEach(e -> impactBox.getChildren().add(new Label("🏅  " + e.getKey() + " — " + e.getValue() + " listing(s)")));
        }
        VBox impactCard = UIComponents.createCard("Community Impact", "Real food, delivered to real people", impactBox);

        // Audit Trail
        TableView<ActivityLog> actTable = createActivityTable(authService.getActivityLogs());
        VBox actCard = UIComponents.createCard("Complete System Audit Trail", "Historical log of transactions, security events, and approvals", actTable);

        root.getChildren().addAll(stats1, stats2, impactCard, catCard, actCard);
        dashboardView.setContent(root);
    }

    // ==========================================
    // 8. NOTIFICATIONS VIEW
    // ==========================================
    public void loadNotifications() {
        beginView("notifications", "Notifications", this::loadNotifications);
        User user = authService.getCurrentUser();
        VBox root = new VBox(16);

        Button markReadBtn = UIComponents.createSecondaryButton("Mark All as Read");
        markReadBtn.setOnAction(e -> {
            notificationService.markAllAsRead(user.getId());
            loadNotifications();
        });

        HBox topBar = new HBox(markReadBtn);
        topBar.setAlignment(Pos.CENTER_RIGHT);

        VBox notifListBox = new VBox(10);
        List<Notification> list = notificationService.getNotificationsForUser(user.getId());

        if (list.isEmpty()) {
            notifListBox.getChildren().add(UIComponents.createEmptyState("🔔", "You're all caught up", "New alerts about requests and deliveries will appear here."));
        } else {
            for (Notification n : list) {
                VBox card = new VBox(4);
                card.getStyleClass().add("card");
                card.setStyle(n.isRead() ? "" : "-fx-background-color: #F0FDF4; -fx-border-color: #86EFAC;");

                HBox header = new HBox(8);
                header.setAlignment(Pos.CENTER_LEFT);
                Label dot = new Label(n.isRead() ? "" : "●");
                dot.setStyle("-fx-text-fill: #16A34A;");
                Label title = new Label(n.getTitle());
                title.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
                Label time = new Label(n.getTimestamp());
                time.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 11px;");
                Region grow = new Region();
                HBox.setHgrow(grow, Priority.ALWAYS);
                header.getChildren().addAll(dot, title, grow, time);

                Label msg = new Label(n.getMessage());
                msg.setStyle("-fx-text-fill: #334155;");
                msg.setWrapText(true);

                card.getChildren().addAll(header, msg);
                if (!n.isRead()) {
                    card.setStyle(card.getStyle() + " -fx-cursor: hand;");
                    card.setOnMouseClicked(e -> {
                        notificationService.markAsRead(n.getId());
                        loadNotifications();
                    });
                }
                notifListBox.getChildren().add(card);
            }
        }

        VBox contentCard = UIComponents.createCard("Recent In-App Alerts", "Click an unread alert to mark it as read", notifListBox);
        root.getChildren().addAll(topBar, contentCard);
        dashboardView.setContent(root);
    }

    // ==========================================
    // TABLE GENERATORS
    // ==========================================

    private TableView<FoodDonation> createDonationTable(List<FoodDonation> data, boolean isDonorView) {
        TableView<FoodDonation> table = new TableView<>();
        table.setItems(FXCollections.observableArrayList(data));

        TableColumn<FoodDonation, String> nameCol = new TableColumn<>("Food Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFoodName() + "  · " + c.getValue().getCategory()));
        nameCol.setPrefWidth(200);

        TableColumn<FoodDonation, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory()));
        catCol.setPrefWidth(110);

        TableColumn<FoodDonation, String> qtyCol = new TableColumn<>("Quantity");
        qtyCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getQuantity() + " " + c.getValue().getUnit()));
        qtyCol.setPrefWidth(100);

        TableColumn<FoodDonation, String> donorCol = new TableColumn<>("Donor");
        donorCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDonorName()));
        donorCol.setPrefWidth(130);

        TableColumn<FoodDonation, String> expCol = new TableColumn<>("Expiry");
        expCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getExpiryDate()));
        expCol.setCellFactory(col -> new TableCell<FoodDonation, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    FoodDonation d = (FoodDonation) getTableRow().getItem();
                    setGraphic(UIComponents.createExpiryLabel(item, d.getStatus()));
                }
            }
        });
        expCol.setPrefWidth(140);

        TableColumn<FoodDonation, String> locCol = new TableColumn<>("Pickup Location");
        locCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPickupLocation()));
        locCol.setPrefWidth(160);

        TableColumn<FoodDonation, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        statusCol.setCellFactory(col -> new TableCell<FoodDonation, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    setGraphic(UIComponents.createBadge(item));
                }
            }
        });
        statusCol.setPrefWidth(110);

        TableColumn<FoodDonation, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setPrefWidth(250);
        actionCol.setMinWidth(250);
        actionCol.setCellFactory(col -> new TableCell<FoodDonation, Void>() {
            private final Button detailsBtn = UIComponents.createSecondaryButton("Details");
            private final Button reqBtn = UIComponents.createPrimaryButton("Request");
            private final Button editBtn = UIComponents.createSecondaryButton("Edit");
            private final Button delBtn = UIComponents.createDangerButton("Delete");

            {
                detailsBtn.setStyle("-fx-font-size: 11px; -fx-padding: 4px 8px;");
                reqBtn.setStyle("-fx-font-size: 11px; -fx-padding: 4px 8px;");
                editBtn.setStyle("-fx-font-size: 11px; -fx-padding: 4px 8px;");
                delBtn.setStyle("-fx-font-size: 11px; -fx-padding: 4px 8px;");

                detailsBtn.setOnAction(e -> {
                    FoodDonation d = getTableView().getItems().get(getIndex());
                    donationController.showDonationDetails(d);
                });

                reqBtn.setOnAction(e -> {
                    FoodDonation d = getTableView().getItems().get(getIndex());
                    if (requestController.showRequestDialog(d)) {
                        refresh();
                    }
                });

                editBtn.setOnAction(e -> {
                    FoodDonation d = getTableView().getItems().get(getIndex());
                    if (donationController.showEditDonationDialog(d)) {
                        refresh();
                    }
                });

                delBtn.setOnAction(e -> {
                    FoodDonation d = getTableView().getItems().get(getIndex());
                    if (donationController.handleDeleteDonation(d)) {
                        refresh();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    FoodDonation d = getTableView().getItems().get(getIndex());
                    HBox pane = new HBox(6, detailsBtn);
                    User user = authService.getCurrentUser();

                    if ("NGO".equalsIgnoreCase(user.getRole()) && "AVAILABLE".equalsIgnoreCase(d.getStatus())) {
                        pane.getChildren().add(reqBtn);
                    }
                    if (isDonorView && "AVAILABLE".equalsIgnoreCase(d.getStatus())) {
                        pane.getChildren().add(editBtn);
                    }
                    boolean canDelete = !"RESERVED".equalsIgnoreCase(d.getStatus()) && !"COMPLETED".equalsIgnoreCase(d.getStatus());
                    if (canDelete && (isDonorView || "ADMIN".equalsIgnoreCase(user.getRole()))) {
                        pane.getChildren().add(delBtn);
                    }
                    setGraphic(pane);
                }
            }
        });

        if (!isDonorView) table.getColumns().add(donorCol);
        table.getColumns().addAll(nameCol, qtyCol, expCol, locCol, statusCol, actionCol);
        table.setPlaceholder(UIComponents.createEmptyState("🍽", "No food donations yet", "Listings will appear here."));
        polish(table);
        return table;
    }

    private TableView<DonationRequest> createRequestTable(List<DonationRequest> data, boolean isDonorView) {
        TableView<DonationRequest> table = new TableView<>();
        table.setItems(FXCollections.observableArrayList(data));

        TableColumn<DonationRequest, String> idCol = new TableColumn<>("Request ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        idCol.setPrefWidth(110);

        TableColumn<DonationRequest, String> foodCol = new TableColumn<>("Food Item");
        foodCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFoodName()));
        foodCol.setPrefWidth(150);

        TableColumn<DonationRequest, String> ngoCol = new TableColumn<>("NGO Requester");
        ngoCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNgoName()));
        ngoCol.setPrefWidth(150);

        TableColumn<DonationRequest, String> qtyCol = new TableColumn<>("Quantity");
        qtyCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQuantityRequested())));
        qtyCol.setPrefWidth(80);

        TableColumn<DonationRequest, String> notesCol = new TableColumn<>("Notes");
        notesCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNotes()));
        notesCol.setPrefWidth(200);

        TableColumn<DonationRequest, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRequestDate()));
        dateCol.setPrefWidth(120);

        TableColumn<DonationRequest, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        statusCol.setCellFactory(col -> new TableCell<DonationRequest, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    setGraphic(UIComponents.createBadge(item));
                }
            }
        });
        statusCol.setPrefWidth(110);

        TableColumn<DonationRequest, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setPrefWidth(180);
        actionCol.setMinWidth(170);
        actionCol.setCellFactory(col -> new TableCell<DonationRequest, Void>() {
            private final Button approveBtn = UIComponents.createPrimaryButton("Approve");
            private final Button rejectBtn = UIComponents.createDangerButton("Reject");
            private final Button cancelBtn = UIComponents.createDangerButton("Cancel");

            {
                approveBtn.setStyle("-fx-font-size: 11px; -fx-padding: 4px 8px;");
                rejectBtn.setStyle("-fx-font-size: 11px; -fx-padding: 4px 8px;");
                cancelBtn.setStyle("-fx-font-size: 11px; -fx-padding: 4px 8px;");

                approveBtn.setOnAction(e -> {
                    DonationRequest r = getTableView().getItems().get(getIndex());
                    if (requestController.handleApproveRequest(r)) {
                        refresh();
                    }
                });

                rejectBtn.setOnAction(e -> {
                    DonationRequest r = getTableView().getItems().get(getIndex());
                    if (requestController.handleRejectRequest(r)) {
                        refresh();
                    }
                });

                cancelBtn.setOnAction(e -> {
                    DonationRequest r = getTableView().getItems().get(getIndex());
                    if (requestController.handleCancelRequest(r)) {
                        refresh();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    DonationRequest r = getTableView().getItems().get(getIndex());
                    HBox pane = new HBox(6);
                    if (isDonorView && "PENDING".equalsIgnoreCase(r.getStatus())) {
                        pane.getChildren().addAll(approveBtn, rejectBtn);
                    } else if (!isDonorView && "NGO".equalsIgnoreCase(authService.getCurrentUser().getRole()) && "PENDING".equalsIgnoreCase(r.getStatus())) {
                        pane.getChildren().add(cancelBtn);
                    }
                    setGraphic(pane);
                }
            }
        });

        table.getColumns().addAll(foodCol, ngoCol, qtyCol, notesCol, dateCol, statusCol, actionCol);
        table.setPlaceholder(UIComponents.createEmptyState("📋", "No requests yet", "Requests from NGOs will show up here."));
        polish(table);
        return table;
    }

    private TableView<Delivery> createDeliveryTable(List<Delivery> data, boolean isAvailableMissionsTab) {
        TableView<Delivery> table = new TableView<>();
        table.setItems(FXCollections.observableArrayList(data));

        TableColumn<Delivery, String> foodCol = new TableColumn<>("Food Item");
        foodCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFoodName()));
        foodCol.setPrefWidth(140);

        TableColumn<Delivery, String> pickupCol = new TableColumn<>("Pickup From");
        pickupCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPickupLocation()));
        pickupCol.setPrefWidth(150);

        TableColumn<Delivery, String> destCol = new TableColumn<>("Deliver To");
        destCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNgoName() + " — " + c.getValue().getDeliveryLocation()));
        destCol.setPrefWidth(200);

        TableColumn<Delivery, Double> progCol = new TableColumn<>("Progress");
        progCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(DeliveryService.progressOf(c.getValue().getStatus())));
        progCol.setCellFactory(col -> new TableCell<Delivery, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    ProgressBar pb = new ProgressBar(item);
                    pb.setPrefWidth(80);
                    setGraphic(pb);
                }
            }
        });
        progCol.setPrefWidth(100);

        TableColumn<Delivery, String> volCol = new TableColumn<>("Volunteer");
        volCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVolunteerName()));
        volCol.setPrefWidth(110);

        TableColumn<Delivery, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        statusCol.setCellFactory(col -> new TableCell<Delivery, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    setGraphic(UIComponents.createBadge(item));
                }
            }
        });
        statusCol.setPrefWidth(110);

        TableColumn<Delivery, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setPrefWidth(150);
        actionCol.setMinWidth(140);
        actionCol.setCellFactory(col -> new TableCell<Delivery, Void>() {
            private final Button claimBtn = UIComponents.createPrimaryButton("Accept Mission");
            private final Button updateBtn = UIComponents.createSecondaryButton("Update Status");

            {
                claimBtn.setStyle("-fx-font-size: 11px; -fx-padding: 4px 8px;");
                updateBtn.setStyle("-fx-font-size: 11px; -fx-padding: 4px 8px;");

                claimBtn.setOnAction(e -> {
                    Delivery d = getTableView().getItems().get(getIndex());
                    if (deliveryController.handleClaimDelivery(d)) {
                        refresh();
                    }
                });

                updateBtn.setOnAction(e -> {
                    Delivery d = getTableView().getItems().get(getIndex());
                    if (deliveryController.showUpdateDeliveryDialog(d)) {
                        refresh();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Delivery d = getTableView().getItems().get(getIndex());
                    HBox pane = new HBox(6);
                    User user = authService.getCurrentUser();

                    if ("VOLUNTEER".equalsIgnoreCase(user.getRole())) {
                        if ("AVAILABLE".equalsIgnoreCase(d.getStatus())) {
                            pane.getChildren().add(claimBtn);
                        } else if (user.getId().equals(d.getVolunteerId()) && !"DELIVERED".equalsIgnoreCase(d.getStatus()) && !"CANCELLED".equalsIgnoreCase(d.getStatus())) {
                            pane.getChildren().add(updateBtn);
                        }
                    }
                    setGraphic(pane);
                }
            }
        });

        table.getColumns().addAll(foodCol, pickupCol, destCol, volCol, progCol, statusCol, actionCol);
        table.setPlaceholder(UIComponents.createEmptyState("🚚", "No delivery missions here", "Missions appear once a donor approves an NGO request."));
        polish(table);
        return table;
    }

    private TableView<Complaint> createComplaintTable(List<Complaint> data, boolean isAdmin) {
        TableView<Complaint> table = new TableView<>();
        table.setItems(FXCollections.observableArrayList(data));

        TableColumn<Complaint, String> idCol = new TableColumn<>("Ticket ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        idCol.setPrefWidth(100);

        TableColumn<Complaint, String> userCol = new TableColumn<>("Complainant");
        userCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUserName() + " (" + c.getValue().getUserRole() + ")"));
        userCol.setPrefWidth(160);

        TableColumn<Complaint, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        titleCol.setPrefWidth(180);

        TableColumn<Complaint, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSubmissionDate()));
        dateCol.setPrefWidth(130);

        TableColumn<Complaint, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        statusCol.setCellFactory(col -> new TableCell<Complaint, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    setGraphic(UIComponents.createBadge(item));
                }
            }
        });
        statusCol.setPrefWidth(110);

        TableColumn<Complaint, String> remarksCol = new TableColumn<>("Admin Response");
        remarksCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAdminRemarks()));
        remarksCol.setPrefWidth(200);

        TableColumn<Complaint, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setPrefWidth(110);
        actionCol.setCellFactory(col -> new TableCell<Complaint, Void>() {
            private final Button resolveBtn = UIComponents.createPrimaryButton("Review");

            {
                resolveBtn.setStyle("-fx-font-size: 11px; -fx-padding: 4px 8px;");
                resolveBtn.setOnAction(e -> {
                    Complaint c = getTableView().getItems().get(getIndex());
                    if (complaintController.showAdminResolveDialog(c)) {
                        refresh();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    if (isAdmin) {
                        setGraphic(new HBox(resolveBtn));
                    } else {
                        setGraphic(null);
                    }
                }
            }
        });

        table.getColumns().addAll(idCol, userCol, titleCol, dateCol, statusCol, remarksCol);
        if (isAdmin) table.getColumns().add(actionCol);
        table.setPlaceholder(UIComponents.createEmptyState("💬", "No tickets", "Nothing reported - that is good news."));
        polish(table);
        return table;
    }

    private TableView<User> createUserTable(List<User> data) {
        TableView<User> table = new TableView<>();
        table.setItems(FXCollections.observableArrayList(data));

        TableColumn<User, String> idCol = new TableColumn<>("User ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        idCol.setPrefWidth(100);

        TableColumn<User, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        nameCol.setPrefWidth(160);

        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        emailCol.setPrefWidth(180);

        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole()));
        roleCol.setCellFactory(col -> new TableCell<User, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    setGraphic(UIComponents.createBadge(item));
                }
            }
        });
        roleCol.setPrefWidth(100);

        TableColumn<User, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        phoneCol.setPrefWidth(120);

        TableColumn<User, String> detailsCol = new TableColumn<>("Role Details");
        detailsCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRoleSpecificDetails()));
        detailsCol.setPrefWidth(220);

        TableColumn<User, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setPrefWidth(90);
        actionCol.setCellFactory(col -> new TableCell<User, Void>() {
            private final Button detailsBtn = UIComponents.createSecondaryButton("Profile");

            {
                detailsBtn.setStyle("-fx-font-size: 11px; -fx-padding: 4px 8px;");
                detailsBtn.setOnAction(e -> {
                    User u = getTableView().getItems().get(getIndex());
                    adminController.showUserDetails(u);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else setGraphic(new HBox(detailsBtn));
            }
        });

        table.getColumns().addAll(idCol, nameCol, emailCol, roleCol, phoneCol, detailsCol, actionCol);
        table.setPlaceholder(UIComponents.createEmptyState("👥", "No users found", "Try a different search."));
        polish(table);
        return table;
    }

    private TableView<ActivityLog> createActivityTable(List<ActivityLog> data) {
        TableView<ActivityLog> table = new TableView<>();
        table.setItems(FXCollections.observableArrayList(data));

        TableColumn<ActivityLog, String> timeCol = new TableColumn<>("Timestamp");
        timeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTimestamp()));
        timeCol.setPrefWidth(140);

        TableColumn<ActivityLog, String> actorCol = new TableColumn<>("Actor");
        actorCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getActorName()));
        actorCol.setPrefWidth(150);

        TableColumn<ActivityLog, String> actionCol = new TableColumn<>("Action Type");
        actionCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAction()));
        actionCol.setPrefWidth(150);
        actionCol.setMinWidth(140);

        TableColumn<ActivityLog, String> detCol = new TableColumn<>("Details");
        detCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetails()));
        detCol.setPrefWidth(350);

        table.getColumns().addAll(timeCol, actorCol, actionCol, detCol);
        table.setPlaceholder(UIComponents.createEmptyState("📜", "No activity yet", "Actions will be logged here."));
        polish(table);
        return table;
    }

    /** Shared table styling: columns fill the width and the table has a sensible height. */
    @SuppressWarnings("deprecation")
    private void polish(TableView<?> table) {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        for (TableColumn<?, ?> col : table.getColumns()) {
            String t = col.getText();
            if ("Status".equals(t)) col.setMinWidth(112);
            else if ("Actions".equals(t)) col.setMinWidth(Math.max(col.getMinWidth(), 150));
            else col.setMinWidth(Math.min(col.getPrefWidth() * 0.8, 120));
        }
        table.setPrefHeight(340);
        table.setMinHeight(180);
    }
}
