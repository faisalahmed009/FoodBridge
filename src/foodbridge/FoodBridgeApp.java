package foodbridge;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class FoodBridgeApp {
    private final Scanner sc = new Scanner(System.in);
    private final DataStore store = new DataStore();
    private final List<User> users = new ArrayList<>();
    private final List<FoodItem> foods = new ArrayList<>();
    private final List<FoodRequest> requests = new ArrayList<>();
    private final List<Delivery> deliveries = new ArrayList<>();
    private final List<Complaint> complaints = new ArrayList<>();
    private User currentUser;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void main(String[] args) {
        new FoodBridgeApp().start();
    }

    private void start() {
        loadAll();
        seedAdmin();
        System.out.println("\n======================================");
        System.out.println("       FOodBRIDGE - FOOD RESCUE");
        System.out.println(" Food donation and waste management");
        System.out.println("======================================");
        while(true){
            System.out.println("\n1. Register\n2. Login\n0. Exit");
            int choice=readInt("Choose: ");
            if(choice==1) register();
            else if(choice==2) login();
            else if(choice==0){saveAll();System.out.println("Thank you for using FoodBridge.");break;}
            else System.out.println("Invalid option.");
        }
    }

    private void loadAll(){
        users.addAll(store.load("users.txt",User::fromDataLine));
        foods.addAll(store.load("foods.txt",FoodItem::fromDataLine));
        requests.addAll(store.load("requests.txt",FoodRequest::fromDataLine));
        deliveries.addAll(store.load("deliveries.txt",Delivery::fromDataLine));
        complaints.addAll(store.load("complaints.txt",Complaint::fromDataLine));
    }
    private void saveAll(){
        store.save("users.txt",users,User::toDataLine);
        store.save("foods.txt",foods,FoodItem::toDataLine);
        store.save("requests.txt",requests,FoodRequest::toDataLine);
        store.save("deliveries.txt",deliveries,Delivery::toDataLine);
        store.save("complaints.txt",complaints,Complaint::toDataLine);
    }
    private void seedAdmin(){
        boolean exists=users.stream().anyMatch(u->u.getRole()==Role.ADMIN);
        if(!exists){
            users.add(new Admin("ADMIN-001","System Admin","admin@foodbridge.local",
                    "Admin@123","Head Office",true));
            saveAll();
            System.out.println("\nDefault admin created: admin@foodbridge.local / Admin@123");
            System.out.println("Change this demo password before real deployment.");
        }
    }

    private void register(){
        System.out.println("\n--- USER REGISTRATION ---");
        System.out.println("1. Donor (Restaurant/Hotel/Supermarket)\n2. NGO\n3. Volunteer");
        int r=readInt("Select role: ");
        Role role = r==1?Role.DONOR:r==2?Role.NGO:r==3?Role.VOLUNTEER:null;
        if(role==null){System.out.println("Invalid role.");return;}
        String name=readText("Organization / full name: ");
        String email=readText("Email: ").toLowerCase();
        if(users.stream().anyMatch(u->u.getEmail().equalsIgnoreCase(email))){
            System.out.println("This email is already registered.");return;
        }
        String password=readText("Password: ");
        String location=readText("Area / address: ");
        String id=User.newId(role.name());
        User u=switch(role){
            case DONOR -> new Donor(id,name,email,password,location,false);
            case NGO -> new NGO(id,name,email,password,location,false);
            case VOLUNTEER -> new Volunteer(id,name,email,password,location,false);
            default -> throw new IllegalStateException();
        };
        users.add(u);saveAll();
        System.out.println("Registration submitted. Your account ID: "+id);
        System.out.println("An admin must verify your account before you can log in.");
    }

    private void login(){
        System.out.println("\n--- LOGIN ---");
        String email=readText("Email: ").toLowerCase();
        String password=readText("Password: ");
        User found=users.stream().filter(u->u.getEmail().equalsIgnoreCase(email)
                &&u.passwordMatches(password)).findFirst().orElse(null);
        if(found==null){System.out.println("Invalid email or password.");return;}
        if(!found.isVerified()){System.out.println("Account is waiting for admin verification.");return;}
        currentUser=found;
        System.out.println("\nWelcome, "+currentUser.getName()+"!");
        if(currentUser instanceof Donor) donorMenu();
        else if(currentUser instanceof NGO) ngoMenu();
        else if(currentUser instanceof Volunteer) volunteerMenu();
        else if(currentUser instanceof Admin) adminMenu();
        currentUser=null;
    }

    private void donorMenu(){
        while(true){
            System.out.println("\n=== "+currentUser.dashboardTitle()+" ===");
            System.out.println("1. Upload surplus food\n2. View my food listings\n3. View incoming requests\n4. Submit complaint\n0. Logout");
            int c=readInt("Choose: ");
            if(c==1) uploadFood();
            else if(c==2) listDonorFoods();
            else if(c==3) donorRequests();
            else if(c==4) submitComplaint();
            else if(c==0)break; else System.out.println("Invalid option.");
        }
    }
    private void uploadFood(){
        System.out.println("\n--- FOOD UPLOAD ---");
        String name=readText("Food name: ");
        String category=readText("Category (cooked/grocery/bakery etc.): ");
        int qty=readInt("Quantity (number): ");
        if(qty<=0){System.out.println("Quantity must be greater than zero.");return;}
        String unit=readText("Unit (meal/packet/kg): ");
        LocalDateTime expiry=readDate("Expiry (yyyy-MM-dd HH:mm): ");
        if(expiry==null)return;
        if(!expiry.isAfter(LocalDateTime.now())){System.out.println("Expired food cannot be listed.");return;}
        String notes=readText("Storage / allergy / handling notes (write None if not applicable): ");
        FoodItem f=new FoodItem(User.newId("FOOD"),currentUser.getId(),name,category,qty,unit,
                expiry,currentUser.getLocation(),notes,"AVAILABLE");
        foods.add(f);saveAll();
        System.out.println("Food uploaded successfully. Food ID: "+f.getId());
    }
    private void listDonorFoods(){
        System.out.println("\n--- MY FOOD LISTINGS ---");
        boolean any=false;
        for(FoodItem f:foods)if(f.getDonorId().equals(currentUser.getId())){
            printFood(f);any=true;
        }
        if(!any)System.out.println("No food listings found.");
    }
    private void donorRequests(){
        System.out.println("\n--- REQUESTS FOR MY FOOD ---");
        boolean any=false;
        for(FoodRequest req:requests){
            FoodItem f=findFood(req.getFoodId());
            if(f!=null&&f.getDonorId().equals(currentUser.getId())){
                printRequest(req);any=true;
                if(req.getStatus().equals("PENDING")){
                    System.out.println("1. Approve  2. Reject  0. Skip");
                    int c=readInt("Action for "+req.getId()+": ");
                    if(c==1) approveRequest(req);
                    else if(c==2){req.setStatus("REJECTED");saveAll();System.out.println("Request rejected.");}
                }
            }
        }
        if(!any)System.out.println("No requests yet.");
    }
    private void approveRequest(FoodRequest req){
        FoodItem f=findFood(req.getFoodId());
        if(f==null||f.isExpired()||!f.getStatus().equals("AVAILABLE")){
            System.out.println("This food is no longer available.");return;
        }
        int alreadyApproved=requests.stream().filter(x->x.getFoodId().equals(f.getId())
                &&(x.getStatus().equals("APPROVED")||x.getStatus().equals("DELIVERY_ASSIGNED")
                ||x.getStatus().equals("PICKED_UP")||x.getStatus().equals("DELIVERED")))
                .mapToInt(FoodRequest::getQuantity).sum();
        if(req.getQuantity()+alreadyApproved>f.getQuantity()){
            System.out.println("Not enough remaining quantity to approve this request.");return;
        }
        req.setStatus("APPROVED");saveAll();System.out.println("Request approved. A volunteer can now accept delivery.");
    }

    private void ngoMenu(){
        while(true){
            System.out.println("\n=== "+currentUser.dashboardTitle()+" ===");
            System.out.println("1. Browse available food\n2. Request food\n3. My requests\n4. Confirm received donation\n5. Submit complaint\n0. Logout");
            int c=readInt("Choose: ");
            if(c==1)browseFood();
            else if(c==2)requestFood();
            else if(c==3)myRequests();
            else if(c==4)confirmReceived();
            else if(c==5)submitComplaint();
            else if(c==0)break;else System.out.println("Invalid option.");
        }
    }
    private void browseFood(){
        System.out.println("\n--- AVAILABLE FOOD ---");
        boolean any=false;
        for(FoodItem f:foods)if(f.getStatus().equals("AVAILABLE")&&!f.isExpired()){
            printFood(f);any=true;
        }
        if(!any)System.out.println("No available food at the moment.");
    }
    private void requestFood(){
        browseFood();
        String id=readText("Enter Food ID to request (or blank to cancel): ");
        if(id.isBlank())return;
        FoodItem f=findFood(id);
        if(f==null||!f.getStatus().equals("AVAILABLE")||f.isExpired()){
            System.out.println("Food not found or unavailable.");return;
        }
        int qty=readInt("Quantity requested (max "+f.getQuantity()+"): ");
        if(qty<=0||qty>f.getQuantity()){System.out.println("Invalid quantity.");return;}
        boolean duplicate=requests.stream().anyMatch(r->r.getFoodId().equals(id)
                &&r.getNgoId().equals(currentUser.getId())&&r.getStatus().equals("PENDING"));
        if(duplicate){System.out.println("You already have a pending request for this food.");return;}
        FoodRequest req=new FoodRequest(User.newId("REQ"),id,currentUser.getId(),qty,
                LocalDateTime.now(),"PENDING");
        requests.add(req);saveAll();
        System.out.println("Request submitted. Request ID: "+req.getId());
    }
    private void myRequests(){
        boolean any=false;
        for(FoodRequest r:requests)if(r.getNgoId().equals(currentUser.getId())){
            printRequest(r);any=true;
        }
        if(!any)System.out.println("You have not made any requests.");
    }
    private void confirmReceived(){
        boolean any=false;
        for(Delivery d:deliveries){
            FoodRequest r=findRequest(d.getRequestId());
            if(r!=null&&r.getNgoId().equals(currentUser.getId())&&d.getStatus().equals("DELIVERED")){
                System.out.println("Delivery "+d.getId()+" / Request "+r.getId()+" is marked delivered.");
                System.out.println("1. Confirm received  0. Skip");
                if(readInt("Choose: ")==1){r.setStatus("COMPLETED");d.setStatus("RECEIVED_CONFIRMED");saveAll();System.out.println("Receipt confirmed.");}
                any=true;
            }
        }
        if(!any)System.out.println("No delivered donations waiting for confirmation.");
    }

    private void volunteerMenu(){
        while(true){
            System.out.println("\n=== "+currentUser.dashboardTitle()+" ===");
            System.out.println("1. View approved delivery tasks\n2. My delivery tasks\n3. Update task status\n4. Submit complaint\n0. Logout");
            int c=readInt("Choose: ");
            if(c==1)availableTasks();
            else if(c==2)myTasks();
            else if(c==3)updateTask();
            else if(c==4)submitComplaint();
            else if(c==0)break;else System.out.println("Invalid option.");
        }
    }
    private void availableTasks(){
        boolean any=false;
        for(FoodRequest r:requests)if(r.getStatus().equals("APPROVED")
                &&deliveries.stream().noneMatch(d->d.getRequestId().equals(r.getId()))){
            printRequestWithFood(r);any=true;
            System.out.println("To accept, enter request ID below.");
        }
        if(!any){System.out.println("No unassigned tasks.");return;}
        String id=readText("Request ID (blank to cancel): ");
        if(id.isBlank())return;
        FoodRequest r=findRequest(id);
        if(r==null||!r.getStatus().equals("APPROVED")
                ||deliveries.stream().anyMatch(d->d.getRequestId().equals(id))){
            System.out.println("Task is not available.");return;
        }
        Delivery d=new Delivery(User.newId("DEL"),id,currentUser.getId(),"ASSIGNED",LocalDateTime.now());
        deliveries.add(d);r.setStatus("DELIVERY_ASSIGNED");saveAll();
        System.out.println("Task accepted. Delivery ID: "+d.getId());
    }
    private void myTasks(){
        boolean any=false;
        for(Delivery d:deliveries)if(d.getVolunteerId().equals(currentUser.getId())){
            printDelivery(d);any=true;
        }
        if(!any)System.out.println("No assigned tasks.");
    }
    private void updateTask(){
        myTasks();
        String id=readText("Delivery ID: ");
        Delivery d=deliveries.stream().filter(x->x.getId().equalsIgnoreCase(id)
                &&x.getVolunteerId().equals(currentUser.getId())).findFirst().orElse(null);
        if(d==null){System.out.println("Delivery not found.");return;}
        System.out.println("1. Mark picked up\n2. Mark delivered");
        int c=readInt("Choose: ");
        FoodRequest r=findRequest(d.getRequestId());
        if(c==1&&d.getStatus().equals("ASSIGNED")){
            d.setStatus("PICKED_UP");if(r!=null)r.setStatus("PICKED_UP");
        }else if(c==2&&d.getStatus().equals("PICKED_UP")){
            d.setStatus("DELIVERED");if(r!=null)r.setStatus("DELIVERED");
        }else{System.out.println("Invalid status transition. Pick up first, then deliver.");return;}
        saveAll();System.out.println("Delivery status updated.");
    }

    private void adminMenu(){
        while(true){
            System.out.println("\n=== "+currentUser.dashboardTitle()+" ===");
            System.out.println("1. View pending users\n2. Verify user\n3. View all users\n4. Monitor food and requests\n5. Manage complaints\n6. Generate report\n0. Logout");
            int c=readInt("Choose: ");
            if(c==1)pendingUsers();
            else if(c==2)verifyUser();
            else if(c==3)allUsers();
            else if(c==4)monitor();
            else if(c==5)manageComplaints();
            else if(c==6)report();
            else if(c==0)break;else System.out.println("Invalid option.");
        }
    }
    private void pendingUsers(){
        boolean any=false;
        for(User u:users)if(u.getRole()!=Role.ADMIN&&!u.isVerified()){
            printUser(u);any=true;
        }
        if(!any)System.out.println("No pending users.");
    }
    private void verifyUser(){
        pendingUsers();
        String id=readText("User ID to verify (blank to cancel): ");
        if(id.isBlank())return;
        User u=findUser(id);
        if(u==null||u.getRole()==Role.ADMIN){System.out.println("User not found.");return;}
        u.setVerified(true);saveAll();System.out.println("User verified.");
    }
    private void allUsers(){for(User u:users)printUser(u);}
    private void monitor(){
        System.out.println("\n--- FOOD ITEMS ---");
        for(FoodItem f:foods)printFood(f);
        System.out.println("\n--- REQUESTS ---");
        for(FoodRequest r:requests)printRequestWithFood(r);
        System.out.println("\n--- DELIVERIES ---");
        for(Delivery d:deliveries)printDelivery(d);
    }
    private void manageComplaints(){
        boolean any=false;
        for(Complaint c:complaints)if(c.getStatus().equals("OPEN")){
            printComplaint(c);any=true;
            if(readInt("Resolve this complaint? 1=Yes, 0=No: ")==1){
                String note=readText("Admin resolution note: ");c.resolve(note);saveAll();
            }
        }
        if(!any)System.out.println("No open complaints.");
    }
    private void report(){
        long donorCount=users.stream().filter(u->u.getRole()==Role.DONOR).count();
        long ngoCount=users.stream().filter(u->u.getRole()==Role.NGO).count();
        long volunteerCount=users.stream().filter(u->u.getRole()==Role.VOLUNTEER).count();
        long verified=users.stream().filter(User::isVerified).count();
        long available=foods.stream().filter(f->f.getStatus().equals("AVAILABLE")&&!f.isExpired()).count();
        long completed=requests.stream().filter(r->r.getStatus().equals("COMPLETED")).count();
        int completedQty=requests.stream().filter(r->r.getStatus().equals("COMPLETED")).mapToInt(FoodRequest::getQuantity).sum();
        String report="FOODBRIDGE SYSTEM REPORT\nGenerated: "+LocalDateTime.now()+"\n"
                +"Total users: "+users.size()+"\nDonors: "+donorCount+"\nNGOs: "+ngoCount
                +"\nVolunteers: "+volunteerCount+"\nVerified users: "+verified
                +"\nFood listings: "+foods.size()+"\nCurrently available listings: "+available
                +"\nTotal requests: "+requests.size()+"\nCompleted donations: "+completed
                +"\nCompleted quantity: "+completedQty+"\nOpen complaints: "
                +complaints.stream().filter(c->c.getStatus().equals("OPEN")).count()+"\n";
        System.out.println("\n"+report);
        store.write("latest_report.txt",Arrays.asList(report.split("\\n")));
        System.out.println("Report saved to data/latest_report.txt");
    }

    private void submitComplaint(){
        String message=readText("Describe your complaint: ");
        if(message.isBlank()){System.out.println("Complaint cannot be empty.");return;}
        Complaint c=new Complaint(User.newId("CMP"),currentUser.getId(),message,
                LocalDateTime.now(),"OPEN","");
        complaints.add(c);saveAll();System.out.println("Complaint submitted. ID: "+c.getId());
    }

    private void printFood(FoodItem f){
        User donor=findUser(f.getDonorId());
        System.out.println("\nFood ID: "+f.getId()+" | "+f.getName()+" | "+f.getCategory()
                +" | Qty: "+f.getQuantity()+" "+f.getUnit()+" | Expiry: "+f.getExpiry().format(DATE)
                +" | Location: "+f.getLocation()+" | Donor: "+(donor==null?"Unknown":donor.getName())
                +" | Status: "+f.getStatus()+" | Notes: "+f.getNotes());
        if(f.isExpired())System.out.println("  [EXPIRED - DO NOT COLLECT]");
    }
    private void printRequest(FoodRequest r){
        FoodItem f=findFood(r.getFoodId());
        User ngo=findUser(r.getNgoId());
        System.out.println("Request: "+r.getId()+" | Food: "+(f==null?r.getFoodId():f.getName())
                +" | NGO: "+(ngo==null?r.getNgoId():ngo.getName())+" | Qty: "+r.getQuantity()
                +" | Status: "+r.getStatus()+" | Created: "+r.getCreatedAt());
    }
    private void printRequestWithFood(FoodRequest r){printRequest(r);FoodItem f=findFood(r.getFoodId());if(f!=null)System.out.println("  Pickup: "+f.getLocation()+" | Food expiry: "+f.getExpiry().format(DATE));}
    private void printDelivery(Delivery d){
        FoodRequest r=findRequest(d.getRequestId());
        System.out.println("Delivery: "+d.getId()+" | Request: "+d.getRequestId()
                +" | Food: "+(r==null?"Unknown":Optional.ofNullable(findFood(r.getFoodId())).map(FoodItem::getName).orElse("Unknown"))
                +" | Status: "+d.getStatus()+" | Assigned: "+d.getAssignedAt());
    }
    private void printUser(User u){
        System.out.println(u.getId()+" | "+u.getName()+" | "+u.getEmail()+" | "+u.getRole()
                +" | "+u.getLocation()+" | "+(u.isVerified()?"VERIFIED":"PENDING"));
    }
    private void printComplaint(Complaint c){
        User u=findUser(c.getUserId());
        System.out.println("\n"+c.getId()+" | From: "+(u==null?c.getUserId():u.getName())
                +" | "+c.getMessage()+" | "+c.getCreatedAt());
    }
    private User findUser(String id){return users.stream().filter(u->u.getId().equalsIgnoreCase(id)).findFirst().orElse(null);}
    private FoodItem findFood(String id){return foods.stream().filter(f->f.getId().equalsIgnoreCase(id)).findFirst().orElse(null);}
    private FoodRequest findRequest(String id){return requests.stream().filter(r->r.getId().equalsIgnoreCase(id)).findFirst().orElse(null);}
    private int readInt(String prompt){
        while(true){System.out.print(prompt);String s=sc.nextLine().trim();try{return Integer.parseInt(s);}
            catch(NumberFormatException e){System.out.println("Please enter a valid number.");}}
    }
    private String readText(String prompt){System.out.print(prompt);return sc.nextLine().trim();}
    private LocalDateTime readDate(String prompt){
        System.out.print(prompt);
        try{return LocalDateTime.parse(sc.nextLine().trim(),DATE);}
        catch(DateTimeParseException e){System.out.println("Invalid date. Example: 2026-12-25 18:30");return null;}
    }
}
