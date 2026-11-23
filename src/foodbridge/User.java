package foodbridge;

import java.util.UUID;

public abstract class User {
    private final String id;
    private String name;
    private String email;
    private String password;
    private String location;
    private boolean verified;
    private final Role role;

    protected User(String id, String name, String email, String password,
                   String location, boolean verified, Role role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.location = location;
        this.verified = verified;
        this.role = role;
    }

    public static String newId(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getLocation() { return location; }
    public boolean isVerified() { return verified; }
    public Role getRole() { return role; }

    public void setVerified(boolean verified) { this.verified = verified; }
    public void setPassword(String password) { this.password = password; }

    public boolean passwordMatches(String candidate) {
        return password.equals(candidate);
    }

    public abstract String dashboardTitle();

    public String toDataLine() {
        return String.join("|", Codec.enc(id), Codec.enc(name), Codec.enc(email),
                Codec.enc(password), Codec.enc(location), Boolean.toString(verified),
                role.name());
    }

    public static User fromDataLine(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length != 7) return null;
        String id = Codec.dec(p[0]), name = Codec.dec(p[1]), email = Codec.dec(p[2]);
        String password = Codec.dec(p[3]), location = Codec.dec(p[4]);
        boolean verified = Boolean.parseBoolean(p[5]);
        Role role = Role.valueOf(p[6]);
        return switch (role) {
            case DONOR -> new Donor(id, name, email, password, location, verified);
            case NGO -> new NGO(id, name, email, password, location, verified);
            case VOLUNTEER -> new Volunteer(id, name, email, password, location, verified);
            case ADMIN -> new Admin(id, name, email, password, location, verified);
        };
    }
}
