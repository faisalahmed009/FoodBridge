package foodbridge;

public class Volunteer extends User {
    public Volunteer(String id, String name, String email, String password,
                     String location, boolean verified) {
        super(id, name, email, password, location, verified, Role.VOLUNTEER);
    }

    @Override
    public String dashboardTitle() { return "VOLUNTEER DASHBOARD"; }
}
