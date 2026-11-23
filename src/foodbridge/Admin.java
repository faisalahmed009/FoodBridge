package foodbridge;

public class Admin extends User {
    public Admin(String id, String name, String email, String password,
                 String location, boolean verified) {
        super(id, name, email, password, location, verified, Role.ADMIN);
    }

    @Override
    public String dashboardTitle() { return "ADMIN DASHBOARD"; }
}
