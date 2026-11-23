package foodbridge;

public class Donor extends User {
    public Donor(String id, String name, String email, String password,
                 String location, boolean verified) {
        super(id, name, email, password, location, verified, Role.DONOR);
    }

    @Override
    public String dashboardTitle() { return "DONOR DASHBOARD"; }
}
