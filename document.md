# FoodBridge — Food Donation & Redistribution Management System
## University Individual Project Learning Guide & Technical Specification

---

### 1. Project Introduction
**FoodBridge** is a modern, standalone desktop application developed using **Java 21** and **JavaFX 21**. It serves as a humanitarian and environmental platform designed to eliminate edible food waste by connecting food businesses (donors) directly with verified Non-Governmental Organizations (NGOs) and community delivery volunteers.

The application features a clean, responsive graphical user interface styled with custom JavaFX CSS, a decoupled 3-tier architecture (Model-View-Controller / Service Repository pattern), and a lightweight, durable file-based persistence engine using flat files with safe delimiter encoding.

---

### 2. Problem Statement
Worldwide, millions of tons of edible food prepared by restaurants, hotels, bakeries, and supermarkets are discarded daily due to surplus preparation and short shelf lives. Simultaneously, vulnerable urban populations and charitable shelters struggle with food insecurity. 

Existing solutions often fail because:
1. Small restaurants lack straightforward tools to post short-notice surplus donations.
2. Charitable shelters lack real-time visibility into available nearby food batches.
3. Logistics and transportation between donors and charities are informal, untracked, and prone to miscommunication.
4. Commercial enterprise systems are excessively complex, expensive, and require ongoing cloud backend subscriptions.

**FoodBridge** resolves this by providing a free, local, accessible desktop platform linking donors, charities, and volunteer couriers through a unified workflow.

---

### 3. Project Objectives
- **Zero Food Waste**: Provide restaurants and supermarkets a fast, simple interface to list surplus food batches before expiry.
- **Direct NGO Access**: Enable NGOs and shelters to browse, filter, and claim food batches according to their community feeding needs.
- **Organized Volunteer Logistics**: Dispatch approved food packages as delivery missions that independent volunteers can claim, navigate, and confirm upon drop-off.
- **Administrative Transparency**: Empower administrators with real-time analytics, user audits, dispute/complaint resolution tools, and full activity logs.
- **Educational Excellence**: Demonstrate clean Object-Oriented Programming (OOP) principles (Inheritance, Polymorphism, Encapsulation, Abstraction, Interfaces), modular MVC architecture, safe file I/O handling, and JavaFX modern UI design for academic evaluation.

---

### 4. System Features

| Role | Accessible Modules & Capabilities |
| :--- | :--- |
| **ADMIN** | • Full Statistics Dashboard (Users, Donors, NGOs, Volunteers, Donations, Deliveries, Complaints)<br>• User Management: Search, filter by role, inspect profiles<br>• Donation Catalog Management: View all listings, monitor expiry dates<br>• Request & Delivery Oversight: Full system-wide tracking<br>• Complaint & Grievance Resolution: Update ticket status (OPEN, IN_REVIEW, RESOLVED, REJECTED) with official remarks<br>• System Analytics & Category Distribution breakdown<br>• Audit Trail: Live chronological stream of all security and transaction activities |
| **DONOR** | • Publish new food donations with quantity, unit, preparation date, expiry date, category, and pickup instructions<br>• View personal listings catalog with active/expired badges<br>• Edit and delete surplus listings before reservation<br>• Receive instant in-app alerts when NGOs request food<br>• Review, approve, or reject incoming NGO requests with custom feedback<br>• File support and platform feedback tickets |
| **NGO** | • Real-time catalog of available surplus food batches<br>• Live search and category filters (Cooked Food, Bakery, Fruits, Vegetables, etc.)<br>• Submit requests for specific quantities with community distribution notes<br>• Track status of submitted requests (Pending, Approved, Rejected, Cancelled)<br>• Monitor volunteer delivery missions in real-time<br>• Submit complaints or feedback tickets |
| **VOLUNTEER** | • Browse open, unassigned delivery missions approved by donors<br>• Accept delivery assignments with route details (pickup location and destination NGO)<br>• Update live delivery transit status: `PICKED_UP` ➔ `IN_TRANSIT` ➔ `DELIVERED`<br>• Historical log of completed missions<br>• Submit and track complaint tickets |

---

### 5. Technologies Used
- **Programming Language**: Java 21 (LTS)
- **GUI Framework**: JavaFX 21 (Controls, Graphics, Base)
- **Build & Dependency Management**: Apache Maven
- **Styling**: JavaFX CSS (Cascading Style Sheets)
- **Data Persistence**: Local flat-file storage (`data/*.txt`) utilizing double-semicolon delimiter (`;;`)
- **Architecture**: Model-View-Controller (MVC) combined with Service-Repository pattern

---

### 6. Installation Guide
1. Ensure **Java Development Kit (JDK) 21** or higher is installed on your computer.
   - Verify by typing in terminal / command prompt: `java -version`
2. Ensure **Apache Maven** is installed and accessible via system PATH.
   - Verify by typing: `mvn -version`
3. Download or extract the `FoodBridge` project directory into your development environment.

---

### 7. How to Run
Navigate to the project's root folder where `pom.xml` is located:
```bash
cd FoodBridge
mvn clean javafx:run
```
On standard Windows or macOS installations with Maven configured, this command resolves dependencies, compiles all classes, copies CSS stylesheets, and launches the desktop application window.

---

### 8. Default Administrator Credentials
The application automatically seeds a default administrator account upon first launch:
- **Email**: `admin@foodbridge.local`
- **Password**: `Admin@123`
- **Role**: `ADMIN`

*(Note: In accordance with academic project specifications, authentication and password verification are stored locally without external cloud dependencies.)*

---

### 9. Complete Project Structure
```text
FoodBridge/
├── pom.xml
├── README.md
├── document.md
├── data/
│   ├── users.txt
│   ├── donations.txt
│   ├── requests.txt
│   ├── deliveries.txt
│   ├── complaints.txt
│   ├── notifications.txt
│   └── activity_log.txt
└── src/
    └── main/
        ├── java/
        │   └── foodbridge/
        │       ├── Main.java
        │       ├── model/
        │       │   ├── User.java
        │       │   ├── Admin.java
        │       │   ├── Donor.java
        │       │   ├── NGO.java
        │       │   ├── Volunteer.java
        │       │   ├── FoodDonation.java
        │       │   ├── DonationRequest.java
        │       │   ├── Delivery.java
        │       │   ├── Complaint.java
        │       │   ├── Notification.java
        │       │   └── ActivityLog.java
        │       ├── repository/
        │       │   └── FileStorage.java
        │       ├── service/
        │       │   ├── AuthenticationService.java
        │       │   ├── DonationService.java
        │       │   ├── RequestService.java
        │       │   ├── DeliveryService.java
        │       │   ├── ComplaintService.java
        │       │   ├── NotificationService.java
        │       │   └── ReportService.java
        │       ├── controller/
        │       │   ├── LoginController.java
        │       │   ├── RegisterController.java
        │       │   ├── DashboardController.java
        │       │   ├── DonationController.java
        │       │   ├── RequestController.java
        │       │   ├── DeliveryController.java
        │       │   ├── ComplaintController.java
        │       │   └── AdminController.java
        │       ├── view/
        │       │   ├── AppView.java
        │       │   ├── LoginView.java
        │       │   ├── RegisterView.java
        │       │   ├── DashboardView.java
        │       │   └── UIComponents.java
        │       └── util/
        │           ├── IDGenerator.java
        │           └── DateUtils.java
        └── resources/
            └── foodbridge/
                └── css/
                    └── style.css
```

---

### 10. Package Explanation
- `foodbridge`: Contains the main entry point `Main.java` which extends JavaFX `Application`.
- `foodbridge.model`: Data entities representing the domain concepts (Users, Donations, Requests, Deliveries, Complaints, Notifications, Audit Logs).
- `foodbridge.repository`: Persistence layer (`FileStorage.java`) abstracting file read/write operations from the business logic.
- `foodbridge.service`: Business logic layer implementing validation, security checks, status transitions, notifications, and analytics calculations.
- `foodbridge.controller`: Intermediaries handling user actions from JavaFX buttons, dialogs, and tables, validating form inputs, and calling corresponding services.
- `foodbridge.view`: Visual user interface classes building the UI hierarchy, modern card layouts, navigation sidebars, and styled tables.
- `foodbridge.util`: Utility helpers for ID generation (`IDGenerator.java`) and date parsing/validation (`DateUtils.java`).
- `resources/foodbridge/css`: External CSS stylesheet defining the modern green/slate palette, rounded cards, hover animations, and badge styles.

---

### 11. Class Explanation
1. `User.java`: Abstract base class holding common credentials (id, name, email, password, role, phone, address, createdAt) and defining the abstract method `getRoleSpecificDetails()`.
2. `Admin.java`: Subclass of `User` representing system administrators.
3. `Donor.java`: Subclass of `User` adding `organizationType` (Restaurant, Supermarket, Bakery, etc.).
4. `NGO.java`: Subclass of `User` adding `registrationNumber`.
5. `Volunteer.java`: Subclass of `User` adding `vehicleType` (Car, Motorcycle, Bicycle, Van).
6. `FoodDonation.java`: Encapsulates food surplus items with quantities, units, prepared/expiry dates, location, instructions, and status (`AVAILABLE`, `RESERVED`, `COMPLETED`, `CANCELLED`, `EXPIRED`).
7. `DonationRequest.java`: Records an NGO's request for a specific food donation with requested quantity, notes, and status (`PENDING`, `APPROVED`, `REJECTED`, `CANCELLED`, `COMPLETED`).
8. `Delivery.java`: Tracks logistics assignment from pickup location to NGO destination, assigned volunteer, status (`AVAILABLE`, `ASSIGNED`, `PICKED_UP`, `IN_TRANSIT`, `DELIVERED`, `CANCELLED`), and timestamps.
9. `Complaint.java`: Models user disputes and support tickets with submission date, status (`OPEN`, `IN_REVIEW`, `RESOLVED`, `REJECTED`), and administrator remarks.
10. `Notification.java`: Stores targeted user notifications with title, message, timestamp, and read flag.
11. `ActivityLog.java`: Audit record of actions performed in the system (actor ID, actor name, action, timestamp, details).
12. `FileStorage.java`: File I/O manager reading and writing domain models to/from delimited plain text files in the `data/` folder.
13. `AuthenticationService.java`: Validates login credentials, handles user registration with email uniqueness checks, maintains current user session, and manages activity logging.
14. `DonationService.java`: Enforces business rules for donations (checking expiry, validating dates and quantities, handling updates and deletions).
15. `RequestService.java`: Manages the request lifecycle, prevents duplicate active requests, handles donor approval/rejection, and automatically triggers delivery mission generation.
16. `DeliveryService.java`: Coordinates volunteer assignment, avoids double-claiming of missions, and handles transit state updates.
17. `ComplaintService.java`: Allows users to file complaints and provides administrators with review and resolution capabilities.
18. `NotificationService.java`: Manages in-app alerts, unread counts, and status updates.
19. `ReportService.java`: Aggregates statistical metrics and category distributions for the dashboard and system reports.
20. `AppView.java`: Root JavaFX stage and scene manager controlling navigation between Login, Register, and Main Dashboard.
21. `UIComponents.java`: Factory class generating styled stat cards, rounded content cards, color-coded badges, and standard alert dialogs.
22. `DashboardView.java`: Builds the main modern desktop interface with role-based left sidebar, top header, and scrollable content pane.
23. `DashboardController.java`: Central coordinator routing navigation events to corresponding view screens and populating JavaFX `TableView` components.
24. `DonationController.java`: Manages dialogs for creating, editing, deleting, and inspecting food donations.
25. `RequestController.java`: Coordinates request dialogs for NGOs, approval/rejection prompts for donors, and request cancellations.
26. `DeliveryController.java`: Handles volunteer assignment confirmations and transit progress update dialogs.
27. `ComplaintController.java`: Provides dialogs for submitting support tickets and administrative resolution prompts.
28. `AdminController.java`: Facilitates user directory searches and user profile inspections.

---

### 12. Object-Oriented Programming (OOP) Concepts Demonstrated
- **Abstraction**:
  - `User` is an `abstract class` that cannot be directly instantiated. It provides a blueprint for specific user roles.
  - Abstract method `public abstract String getRoleSpecificDetails();` mandates that each concrete subclass provide its own domain implementation.
- **Inheritance**:
  - `Admin`, `Donor`, `NGO`, and `Volunteer` all inherit from `User`, reusing core attributes like `id`, `name`, `email`, `password`, `phone`, and `address` via `super(...)` constructors.
- **Encapsulation**:
  - All entity attributes in `model` classes are declared `private`.
  - Access and modification are mediated exclusively through `public` getter and setter methods with internal state protection.
- **Polymorphism**:
  - Subclasses override `getRoleSpecificDetails()`:
    - `Donor` returns its organization type.
    - `NGO` returns its official government registration number.
    - `Volunteer` returns its vehicle/transport type.
  - In `FileStorage.java`, a generic `List<User>` collection stores instances of `Admin`, `Donor`, `NGO`, and `Volunteer`. During file export, polymorphic type checks (`instanceof`) determine how role-specific attributes are formatted.
- **Separation of Concerns (Modularity)**:
  - Models contain only data and validation state.
  - Repositories deal strictly with file persistence.
  - Services execute business rules without referencing JavaFX UI widgets.
  - Views and Controllers manage JavaFX scenes, layouts, and user interactions.

---

### 13. Class Relationships
- **Inheritance Hierarchy**:
  - `User` (abstract)
    - ↳ `Admin`
    - ↳ `Donor`
    - ↳ `NGO`
    - ↳ `Volunteer`
- **Association & Composition**:
  - `FoodDonation` associates with `Donor` via `donorId`.
  - `DonationRequest` associates with `FoodDonation` via `donationId` and `NGO` via `ngoId`.
  - `Delivery` associates with `DonationRequest` via `requestId`, `FoodDonation` via `donationId`, and `Volunteer` via `volunteerId`.
  - `Complaint` associates with `User` via `userId`.
  - `Notification` associates with `User` via `userId`.
  - `AppView` has-a `DashboardView`, `LoginView`, `RegisterView`, and references to all Services and Controllers.

---

### 14. Application Architecture
FoodBridge follows a clean **3-Tier Layered Architecture**:
1. **Presentation Layer (View & Controller)**:
   - JavaFX layout containers (`BorderPane`, `VBox`, `HBox`, `ScrollPane`).
   - UI controls (`TableView`, `Button`, `TextField`, `ComboBox`, `Dialog`).
   - CSS styling (`style.css`).
2. **Business Logic Layer (Services)**:
   - Validates rules, performs calculations, triggers notifications, logs audit records, and prevents duplicate requests or invalid state transitions.
3. **Data Access Layer (Repository)**:
   - `FileStorage.java` performs reading and writing of plain text records, handling string sanitization, parsing, and directory initialization.

---

### 15. Complete End-to-End Workflows

#### A. Authentication & Registration Workflow
1. User starts the application and is presented with `LoginView`.
2. Existing users enter email and password. `AuthenticationService` verifies credentials.
3. If new, the user clicks "Register Now" ➔ opens `RegisterView`.
4. User selects role (DONOR, NGO, or VOLUNTEER). Dynamic fields adjust accordingly.
5. User submits form. `AuthenticationService` ensures the email is not already in use, creates the concrete subclass (`Donor`, `NGO`, or `Volunteer`), assigns a unique ID via `IDGenerator`, appends the record to `data/users.txt`, logs the registration in `activity_log.txt`, and redirects to `LoginView`.

#### B. Food Donation Workflow
1. A logged-in **Donor** navigates to "My Food Listings" or clicks "+ Publish New Surplus Food".
2. The Donor enters food name, category, quantity, unit, prepared date, expiry date, pickup location, and instructions.
3. `DonationService` validates that the quantity is positive and that the expiry date is in the future.
4. The donation is saved to `data/donations.txt` with status `AVAILABLE`.
5. An in-app notification is sent to the Donor, and an audit entry is recorded.

#### C. NGO Request Workflow
1. A logged-in **NGO** navigates to "Browse Food".
2. The NGO searches or filters available donations. Expired donations are automatically flagged as `EXPIRED` and hidden from active claiming.
3. The NGO clicks "Request" on an available donation and enters requested quantity and community notes.
4. `RequestService` checks:
   - Donation is still `AVAILABLE`.
   - Expiry date is valid.
   - Quantity does not exceed total available.
   - The NGO does not already have a duplicate active request.
5. A `DonationRequest` is saved with status `PENDING`.
6. An in-app alert is sent to the Donor.

#### D. Donor Approval & Delivery Dispatch Workflow
1. The Donor opens "Incoming Requests" and reviews the NGO's requested quantity and notes.
2. The Donor clicks "Approve".
3. `RequestService` updates the request status to `APPROVED` and marks the `FoodDonation` status as `RESERVED`.
4. Simultaneously, `RequestService` calls `DeliveryService.createDeliveryMission(...)` which generates an unassigned `Delivery` record with status `AVAILABLE`.
5. An approval notification is delivered to the NGO.

#### E. Volunteer Courier Workflow
1. A logged-in **Volunteer** navigates to "Delivery Missions".
2. The Volunteer views open missions ready for pickup in the "Available Missions" tab.
3. The Volunteer clicks "Accept Mission".
4. `DeliveryService` updates the delivery status to `ASSIGNED`, associates the Volunteer's ID and contact details, and notifies the Volunteer.
5. As the Volunteer progresses, they click "Update Status" and cycle through:
   - `PICKED_UP`: Food collected from Donor premises.
   - `IN_TRANSIT`: Food in transit to NGO facility.
   - `DELIVERED`: Food successfully delivered and inspected.
6. Upon marking as `DELIVERED`, the completion timestamp is saved, the associated request and donation are marked as `COMPLETED`, and celebratory alerts are sent to the donor, NGO, and volunteer.

#### F. Complaint & Feedback Workflow
1. Any authenticated user clicks "+ Submit New Issue Ticket".
2. User provides title and detailed description.
3. A `Complaint` is created with status `OPEN`.
4. When an **Admin** logs in, they navigate to "Complaints Support", view tickets, and click "Review".
5. Admin updates status to `IN_REVIEW`, `RESOLVED`, or `REJECTED` and inputs official remarks.
6. The complainant user receives an immediate notification explaining the resolution.

---

### 16. File Storage Mechanism
Data is stored locally in plain text files inside the `data/` folder:
- **Delimiter**: Double semicolon `;;` is used to separate columns. This prevents common punctuation marks like commas or hyphens from corrupting fields.
- **Sanitization**: All input strings are sanitized before saving to strip out newline characters (`\n`, `\r`) and accidental occurrences of `;;`.
- **Automatic Initialization**: On startup, `FileStorage.initStorage()` checks if `data/` and all seven `.txt` files exist. If missing, it creates them cleanly.
- **Polymorphism Serialization**: For `users.txt`, the 5th column stores the role (`ADMIN`, `DONOR`, `NGO`, `VOLUNTEER`), and the 9th column stores the role-specific attribute. During loading, a `switch(role)` constructs the exact subclass.

---

### 17. 25 University Viva Questions & Answers

**Q1: What is the purpose of the FoodBridge project?**  
*Answer:* FoodBridge is a desktop food donation management system built in Java and JavaFX designed to reduce food waste by connecting food donors with NGOs and volunteer couriers through a transparent, role-based desktop platform.

**Q2: What architecture is used in FoodBridge?**  
*Answer:* FoodBridge utilizes a 3-tier layered architecture combining Model-View-Controller (MVC) and Service-Repository patterns. The UI (Views) triggers Controllers, Controllers call Services for business logic, and Services interact with `FileStorage` for data persistence.

**Q3: How is Abstraction implemented in your code?**  
*Answer:* The `User` class is declared as `public abstract class User`. It cannot be instantiated directly and defines an abstract method `public abstract String getRoleSpecificDetails();` which forces concrete subclasses to implement their specific details.

**Q4: How does your application demonstrate Inheritance?**  
*Answer:* Classes `Admin`, `Donor`, `NGO`, and `Volunteer` all extend `User`. They inherit common attributes (id, name, email, password, phone, address) and reuse the base constructor using `super(...)`.

**Q5: How is Polymorphism demonstrated in FoodBridge?**  
*Answer:* Polymorphism is demonstrated through method overriding of `getRoleSpecificDetails()` in all subclasses of `User`. Additionally, a collection of type `List<User>` stores multiple subclass objects polymorphically and processes them uniformly.

**Q6: What is Encapsulation and how did you apply it?**  
*Answer:* Encapsulation is the bundling of data and methods that operate on that data while restricting direct external access. All entity attributes are private and accessed strictly through public getters and setters with validation.

**Q7: Why did you use file-based storage instead of MySQL or PostgreSQL?**  
*Answer:* In accordance with the academic project specification, file storage ensures the application is completely lightweight, zero-dependency, and immediately runnable on any machine without requiring database server setup, configuration, or external network connectivity.

**Q8: How do you prevent file data corruption when user input contains delimiters?**  
*Answer:* The application uses `;;` as a safe delimiter and implements a `sanitize()` method in `FileStorage.java` that replaces any `;;`, `\n`, or `\r` in user input with plain spaces before writing to disk.

**Q9: What happens if an expiry date has passed?**  
*Answer:* `DonationService.checkAndRefreshExpiry()` evaluates expiry dates against `LocalDate.now()`. Expired donations are automatically transitioned to `EXPIRED` status and can no longer be requested by NGOs.

**Q10: How are duplicate requests prevented?**  
*Answer:* In `RequestService.submitRequest()`, Java Stream filtering checks if an active request (`PENDING` or `APPROVED`) already exists with matching `donationId` and `ngoId`. If found, an exception is thrown.

**Q11: How is a delivery mission generated?**  
*Answer:* When a donor approves an NGO request in `RequestService.approveRequest()`, it automatically invokes `DeliveryService.createDeliveryMission(...)` with the food details, pickup address, and destination NGO, creating an `AVAILABLE` delivery mission for volunteers.

**Q12: How do you prevent two volunteers from claiming the same delivery?**  
*Answer:* In `DeliveryService.claimDelivery()`, the method is marked `synchronized` and validates that the mission status is strictly `AVAILABLE`. Once claimed, its status is immediately updated to `ASSIGNED`.

**Q13: How does the application seed the default administrator?**  
*Answer:* During `FileStorage.loadUsers()`, the system checks if an account with email `admin@foodbridge.local` exists. If not found, it automatically creates a default Admin user and saves it to `data/users.txt`.

**Q14: How does role-based access control work in the UI?**  
*Answer:* In `DashboardView.buildSidebar()`, the user's role is checked. Only navigation buttons permitted for that role are instantiated and added to the sidebar.

**Q15: What is the role of `AppView.java`?**  
*Answer:* `AppView` acts as the root coordinator. It holds references to all shared services and controllers, and manages switching JavaFX scenes on the primary `Stage` (`showLogin()`, `showRegister()`, `showDashboard()`).

**Q16: How does JavaFX CSS integration work in FoodBridge?**  
*Answer:* A centralized CSS file (`/foodbridge/css/style.css`) is applied to every scene via `scene.getStylesheets().add(...)`. UI components use `.getStyleClass().add("card")` or `.getStyleClass().add("btn-primary")` to adhere to the design system.

**Q17: Why is `Main.java` structured with `launch(args)`?**  
*Answer:* JavaFX requires the application life-cycle to be initialized through `Application.launch()`. `Main` extends `Application` and overrides `start(Stage stage)` to display the primary window.

**Q18: What is the purpose of `UIComponents.java`?**  
*Answer:* It is a utility factory class providing reusable UI builders for stat cards, content cards, status badges, buttons, and standardized alert/confirmation dialogs, eliminating repetitive UI boilerplate.

**Q19: How do in-app notifications work?**  
*Answer:* `NotificationService` creates and stores `Notification` objects linked to a `userId`. Critical events (e.g., donation requested, request approved, delivery completed) automatically trigger `sendNotification()`. Users view these alerts in the Notifications view.

**Q20: What is the Activity Log used for?**  
*Answer:* It maintains an audit trail of major platform events (registrations, logins, donation creation, approvals, deliveries, complaints) displayed in the Admin Dashboard for security and accountability.

**Q21: How are table columns bound to model attributes in JavaFX?**  
*Answer:* Table columns use `setCellValueFactory` with JavaFX properties:  
`nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFoodName()));`

**Q22: How does the search and filter mechanism work in the Donations view?**  
*Answer:* Listeners attached to search `TextField` and filter `ComboBox` controls trigger a filtering method in `DonationService` that applies Java Streams with `.filter()` criteria on food name, category, and status.

**Q23: How are dates validated?**  
*Answer:* `DateUtils.java` uses `java.time.LocalDate` and `DateTimeFormatter.ofPattern("yyyy-MM-dd")` to parse date strings inside a `try-catch` block catching `DateTimeParseException`.

**Q24: What are the primary limitations of the current implementation?**  
*Answer:* Because storage is file-based, it is intended for single-machine academic use rather than concurrent multi-user network deployment. Passwords are stored in plaintext for academic demonstration.

**Q25: What future improvements could be added?**  
*Answer:* Future enhancements include password hashing (BCrypt), a relational database backend (PostgreSQL/MySQL), GPS mapping integration for delivery routing, and SMS/push notification gateways.

---
*End of FoodBridge Project Learning Guide & Technical Specification.*
