package foodbridge;

public class NGO extends User {
    public NGO(String id, String name, String email, String password,
               String location, boolean verified) {
        super(id, name, email, password, location, verified, Role.NGO);
    }

    @Override
    public String dashboardTitle() { return "NGO RECEIVER DASHBOARD"; }
}
