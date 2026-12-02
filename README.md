# 🌱 FoodBridge — Desktop Food Donation Management System

> 🌐 **LIVE PROJECT PORTFOLIO:** [Explore FoodBridge Portfolio](https://foodbridge-portfolio.vercel.app/)

**Explore the interactive project presentation to discover FoodBridge's features, user roles, system architecture, workflows, and application interface.**

---

FoodBridge is a modern, responsive JavaFX desktop application designed to eliminate food waste by connecting food businesses (donors) directly with charities (NGOs) and community delivery volunteers.

Built for academic evaluation, this project demonstrates clean Object-Oriented Programming (OOP), Model-View-Controller (MVC) architecture, and local file persistence without requiring external database engines or cloud infrastructure.

---

## 🌐 Live Project Portfolio

**Experience FoodBridge through its dedicated interactive web portfolio.**

🔗 **Portfolio:** https://foodbridge-portfolio.vercel.app/

The portfolio provides a visual presentation of the complete project, including:

- **Project Overview:** Understand the purpose, vision, and objectives of FoodBridge.
- **Interactive Feature Showcase:** Explore the major functionalities of the application.
- **User Role Demonstration:** Learn how Admins, Donors, NGOs, and Volunteers interact with the system.
- **System Workflow:** Understand the complete food donation and delivery process.
- **Technology Stack:** Explore the technologies and development tools used.
- **Application Interface:** View the visual design and interface of the desktop application.
- **Project Architecture:** Understand the OOP and MVC-based project structure.

---

## 🌟 Key Features

- **Four User Roles**: Separate interfaces and permissions for `ADMIN`, `DONOR`, `NGO`, and `VOLUNTEER`.
- **Surplus Food Publishing**: Donors can list surplus meals with quantities, units, categories, preparation dates, expiry dates, and pickup instructions.
- **NGO Request System**: NGOs browse available batches in real-time, search, filter by category, and request food with need statements.
- **Volunteer Courier Dispatch**: Approved requests automatically generate delivery missions. Volunteers claim missions and update progress in real-time (`PICKED_UP` ➔ `IN_TRANSIT` ➔ `DELIVERED`).
- **Administrative Control & Analytics**: Administrators monitor live platform statistics, manage users, review audit trails, and resolve user complaints.
- **In-App Notifications**: Automatic real-time status alerts for requests, approvals, delivery updates, and support ticket resolutions.
- **Durable Local File Storage**: All data safely persists to plain text files inside the `data/` folder using delimited format with automatic sanitization.

---

## 🆕 What's New in This Version

### Bug Fixes

- Dashboard opened **blank** after login (view was handed to the controller before it was built).
- Dialogs **closed and lost your input** on a validation error; they now stay open and show the problem.
- Delivery destination was wrongly set to the **donor's** address; it is now the **NGO's** address.
- Requests could be approved/rejected repeatedly (creating duplicate deliveries); only `PENDING` requests can be decided.
- Approving a request now auto-declines competing requests for the same food.
- Delivering food now marks the **donation and request `COMPLETED`**, and notifies the NGO and donor at each step.
- Deliveries can only move forward (Assigned → Picked up → In transit → Delivered); volunteers can **release** a mission before pickup.
- Passwords/text containing `;` or `;;` were silently altered on save (login broke after restart); storage now escapes losslessly and writes **atomically**.
- Editing a donation changed it in memory before validating; edits are now validated first. Deleting a donation cancels its pending requests; completed ones are protected.
- NGO catalog showed expired/reserved food after typing in the search box; NGOs now default to `AVAILABLE`.
- Notification badge never showed a count; it is now live. Sidebar highlight stays in sync with the page.
- Registration validation (email format, required phone/address, null safety, 6+ char passwords).

### Usability / New Features

- Welcome banners, richer stat cards, "requests waiting for you" and "my active missions" on dashboards.
- Expiry countdown ("⏰ 2 days left"), delivery progress bars, empty-state illustrations, status badges for every state.
- Non-blocking toast confirmations, Enter-to-submit, past dates disabled in the date picker, click-to-read notifications.
- One-click demo accounts on the login screen; password-match hint on registration.
- Reports: category bars, food-rescued totals and top donors.

---

## 🛠️ Technology Stack

- **Java**: 21 (LTS)
- **GUI Framework**: JavaFX 21 (Controls, Graphics, Base)
- **Build System**: Apache Maven
- **Styling**: Modern JavaFX CSS (`style.css`)
- **Persistence**: Local flat-file storage (`data/*.txt`)

---

## 📋 System Requirements

- **Java Development Kit (JDK)**: Version 21 or higher
- **Apache Maven**: Version 3.8+
- Compatible with **macOS**, **Windows 10/11**, and **Linux**

---

## 🚀 How to Run

1. Clone or extract the project folder:

   ```bash
   cd FoodBridge
   ```

2. Execute the Maven JavaFX plugin:

   ```bash
   mvn clean javafx:run
   ```

---

## 🔑 Default Administrator Login

On the first launch, the system automatically initializes an administrator account:

- **Email**: `admin@foodbridge.local`
- **Password**: `Admin@123`
- **Role**: `ADMIN`

Additional sample accounts available out-of-the-box:

- **Donor**: `donor@bistro.local` | `Donor@123`
- **NGO**: `ngo@hopebank.local` | `NGO@123`
- **Volunteer**: `volunteer@courier.local` | `Volunteer@123`

*(On the login screen, the one-click **demo account chips** sign you in as any role. You can also register your own brand new accounts directly via the Registration screen!)*

---

## 📂 Project Structure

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
        │       ├── repository/
        │       ├── service/
        │       ├── controller/
        │       ├── view/
        │       └── util/
        └── resources/
            └── foodbridge/
                └── css/
                    └── style.css
```

---

## 📸 Screenshots & Previews

- **Login Screen**: Modern split view featuring branding hero panel and responsive authentication card.
- **Dashboard Overview**: Role-tailored metrics cards (Total Users, Active Batches, Deliveries) and live activity stream.
- **Donation Management**: Searchable and filterable data tables with status badges (`AVAILABLE`, `RESERVED`, `COMPLETED`, `EXPIRED`).
- **Delivery Tracker**: Multi-tab volunteer courier console with mission acceptance and transit progress buttons.

For a visual walkthrough, visit the [FoodBridge Live Portfolio](https://foodbridge-portfolio.vercel.app/).

---

## ⚠️ Academic Scope & Known Limitations

- **Storage**: Designed for single-system academic presentation using local file persistence rather than distributed relational databases.
- **Security**: Passwords are stored as salted SHA-256 hashes (JDK only). Old plain-text accounts are upgraded automatically on their next login. For production, switch to BCrypt/Argon2.
- **Network**: Operates entirely offline without external map APIs or email SMTP servers.

---

## 📄 Documentation

For full architectural breakdown, class diagrams, design patterns, and 25 university viva questions with answers, please consult [document.md](document.md).

---

## 🔗 Project Links

- 🌐 **Live Portfolio:** https://foodbridge-portfolio.vercel.app/
- 💻 **GitHub Repository:** https://github.com/faisalahmed009/FoodBridge
