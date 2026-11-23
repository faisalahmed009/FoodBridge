# FOODBRIDGE
## Food Donation & Waste Management System
### University Project Report

**Course:** Object-Oriented Programming with Java  
**Project Type:** Console-based application  
**Storage:** Text-file persistence  
**Prepared by:** [Student Name]  
**Student ID:** [Student ID]  
**Department:** [Department Name]  
**University:** [University Name]  
**Submitted to:** [Teacher Name]  
**Submission Date:** [Date]

---

## 1. Abstract
FoodBridge is a Java console-based food donation and waste management system designed to connect businesses that have safe surplus food with verified non-governmental organizations (NGOs). Verified volunteers help transport approved donations. An administrator verifies accounts, monitors food listings and requests, resolves complaints, and generates summary reports. The application demonstrates object-oriented programming concepts and stores records in local text files.

## 2. Problem Statement
Restaurants, hotels, bakeries, and supermarkets may have surplus food at the end of a business day. Some of this food is discarded even when it may still be safe for consumption. At the same time, NGOs supporting vulnerable communities may need food resources. A structured platform can help coordinate donors, receivers, and volunteers while maintaining basic verification and traceability.

## 3. Objectives
- Reduce avoidable disposal of safe surplus food.
- Connect food donors with verified NGOs.
- Coordinate volunteers for collection and delivery.
- Maintain food quantity, expiry, request, and delivery records.
- Allow users to submit complaints.
- Give administrators verification and monitoring tools.
- Demonstrate Java OOP and file handling.

## 4. Scope
The current prototype supports four roles: Donor, NGO, Volunteer, and Admin. Donors create food listings; NGOs browse and request available food; donors approve or reject requests; volunteers accept approved delivery tasks and update delivery status; NGOs confirm receipt. Admins verify users, monitor records, resolve complaints, and generate a report.

The system is a local console prototype. It does not provide GPS-based distance calculations, mobile notifications, online payments, or a food-safety certification process.

## 5. Users and Responsibilities
| User | Responsibilities |
|---|---|
| Donor | Register, upload surplus food, review and approve/reject requests |
| NGO | Register, browse available food, request food, confirm receipt |
| Volunteer | Register, accept approved tasks, update pickup and delivery status |
| Admin | Verify accounts, monitor records, resolve complaints, generate reports |

## 6. System Workflow
1. A donor registers and waits for admin verification.
2. A verified donor uploads a food listing with quantity, location, expiry date/time, and handling notes.
3. A verified NGO browses available, non-expired food and submits a quantity request.
4. The donor reviews the request and approves or rejects it.
5. A verified volunteer accepts an approved delivery task.
6. The volunteer marks the food as picked up and then delivered.
7. The NGO confirms receipt, completing the donation.
8. Admin can review system activity, resolve complaints, and generate a report.

## 7. OOP Concepts Used
### Encapsulation
Model fields are private. Access is controlled through getter and setter methods.

### Inheritance
`Donor`, `NGO`, `Volunteer`, and `Admin` inherit common identity and account information from the abstract `User` class.

### Abstraction
`User` is abstract and declares `dashboardTitle()` as an abstract method. Each child class supplies its own implementation.

### Polymorphism
Different user objects are stored in a common `List<User>`. Subclasses override `dashboardTitle()` to provide role-specific behaviour.

### Association
A `FoodRequest` stores the IDs of the food item and NGO. A `Delivery` stores the request and volunteer IDs.

## 8. Main Classes
| Class | Purpose |
|---|---|
| User | Abstract parent class for all user roles |
| Donor | Restaurant/hotel/supermarket donor |
| NGO | Food receiver organization |
| Volunteer | Delivery volunteer |
| Admin | System administrator |
| FoodItem | Stores surplus food details |
| FoodRequest | Stores NGO request details |
| Delivery | Tracks volunteer delivery workflow |
| Complaint | Stores complaints and resolution notes |
| DataStore | Reads and writes text files |
| FoodBridgeApp | Main menu and application workflow |
| Codec | Encodes text fields for safe file storage |
| Role | Enum for user roles |

## 9. File Storage
The application stores data in the `data` directory:
- `users.txt`
- `foods.txt`
- `requests.txt`
- `deliveries.txt`
- `complaints.txt`

Records are loaded when the program starts and saved after changes. Text fields are Base64-encoded to protect the pipe-delimited record structure from user-entered delimiter characters. This encoding is not encryption.

## 10. Validation and Safety Considerations
- Duplicate email registration is blocked.
- Unverified users cannot log in.
- Food quantity must be greater than zero.
- Expired food cannot be uploaded or requested.
- The system warns when a listing has expired.
- A volunteer can mark a delivery delivered only after marking it picked up.
- Donors should only donate food that has been safely prepared, stored, labelled, and handled. Software verification cannot certify food safety.

## 11. Testing Plan
| Test | Expected result |
|---|---|
| Register with an existing email | Registration is rejected |
| Login before admin verification | Login is blocked |
| Upload zero quantity | Listing is rejected |
| Upload expired food | Listing is rejected |
| NGO requests available food | Request is saved as pending |
| Donor approves request | Request status becomes approved |
| Volunteer accepts approved request | Delivery is assigned |
| Volunteer marks delivered before pickup | Status update is rejected |
| NGO confirms delivered food | Request becomes completed |
| Admin resolves complaint | Complaint becomes resolved |
| Admin generates report | Report is displayed and saved |

## 12. How to Run
Requires JDK 17 or later.

```bash
javac -d out src/foodbridge/*.java
java -cp out foodbridge.FoodBridgeApp
```

Default demo administrator:
- Email: `admin@foodbridge.local`
- Password: `Admin@123`

The first run creates the default administrator account. For demonstration, register Donor, NGO, and Volunteer accounts, verify them through Admin, and follow the workflow in the README.

## 13. Limitations
- The application is console-based and intended for academic demonstration.
- Passwords are not securely hashed. Base64 is encoding, not encryption.
- The system uses manually entered locations rather than GPS.
- There is no real-time notification, image upload, or online hosting.
- Food safety inspection remains the responsibility of donors and relevant authorities.

## 14. Future Enhancements
- MySQL database integration.
- JavaFX graphical interface or web application.
- Secure password hashing and role-based access controls.
- GPS-based nearby donor/NGO matching.
- Food image uploads and allergen labels.
- Automated expiry alerts and notifications.
- Audit logs and more detailed analytics.

## 15. Conclusion
FoodBridge demonstrates how Java object-oriented programming can be applied to a socially useful problem. It provides a basic workflow connecting donors, NGOs, and volunteers, with administrator verification and monitoring. The project can be extended into a larger platform with secure storage, database integration, and location-aware services.

---
**Note:** Replace all bracketed student/institution details and add screenshots of your own program execution before submission. Review the code and be prepared to explain the classes, workflow, and OOP concepts during viva.
