# FoodBridge – Food Donation & Waste Management System

A Java console-based OOP university project. Restaurants/hotels/supermarkets (Donors) list safe surplus food; verified NGOs request it; verified volunteers accept approved delivery tasks; Admin verifies accounts, monitors activity, resolves complaints and generates reports.

## Requirements
- JDK 17 or later (switch expressions are used)
- Terminal / Command Prompt, IntelliJ IDEA, or VS Code

## Run from the project root

### macOS / Linux
```bash
javac -d out src/foodbridge/*.java
java -cp out foodbridge.FoodBridgeApp
```

### Windows PowerShell
```powershell
javac -d out src/foodbridge/*.java
java -cp out foodbridge.FoodBridgeApp
```

The application creates/uses the `data/` folder in the current working directory.

## Default admin account
- Email: `admin@foodbridge.local`
- Password: `Admin@123`

Change this demo password before any real deployment. The first run creates this account automatically.

## Suggested demonstration sequence
1. Log in as the default admin and log out.
2. Register a Donor, an NGO and a Volunteer using three different email addresses.
3. Log in as Admin and verify all three accounts.
4. Log in as Donor and upload a food listing. Use a future expiry date/time.
5. Log in as NGO, browse food and submit a request.
6. Log in as Donor and approve the request.
7. Log in as Volunteer, accept the approved task, mark it picked up, then delivered.
8. Log in as NGO and confirm receipt.
9. Submit a complaint from a user account; resolve it as Admin.
10. Generate the Admin report.

## Main features
- Role-based registration and login
- Admin verification of Donor, NGO and Volunteer accounts
- Food listing with quantity, category, location, expiry and handling notes
- NGO food requests and donor approval
- Volunteer task assignment and delivery status workflow
- NGO receipt confirmation
- Complaint submission and Admin resolution
- Summary report saved as `data/latest_report.txt`
- Persistent text-file storage

## OOP concepts demonstrated
- **Encapsulation:** private fields and controlled getters/setters in model classes
- **Abstraction:** abstract `User` class and abstract `dashboardTitle()` method
- **Inheritance:** `Donor`, `NGO`, `Volunteer`, and `Admin` extend `User`
- **Polymorphism:** role-specific subclasses override `dashboardTitle()`, and users are stored in a `List<User>`
- **Composition/association:** FoodRequest refers to FoodItem and NGO IDs; Delivery refers to request and volunteer IDs
- **Enums:** `Role` restricts the user role values

## Data files
- `users.txt`
- `foods.txt`
- `requests.txt`
- `deliveries.txt`
- `complaints.txt`
- `latest_report.txt` (created when a report is generated)

Text fields are Base64-encoded before writing to pipe-delimited records so user-entered `|` characters do not break the record structure. This is an educational local prototype, not production-grade security.

## Limitations and future improvements
- Passwords are stored in reversible Base64-encoded records, not securely hashed. Do not use real passwords.
- Location matching is based on user-entered area/address; GPS/maps are not implemented.
- The prototype does not include live notifications, image uploads, online deployment, or payment.
- Food safety is not certified by the software. Donors must ensure food is safe, properly stored, labelled for allergens, and collected before expiry.
- Future scope: password hashing, database migration (MySQL), JavaFX GUI, stronger validation, audit logs, search by distance, and automated notifications.
