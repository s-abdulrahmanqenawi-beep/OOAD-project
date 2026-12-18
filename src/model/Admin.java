package model;

public class Admin extends User {
    private String adminLevel;

    public Admin(int userId, String name, String email, String password, String adminLevel) {
        super(userId, name, email, password, Role.ADMIN);
        this.adminLevel = adminLevel;
    }

    public String getAdminLevel() {
        return adminLevel;
    }

    @Override
    public String getUserSummary() {
        return "Admin: " + name + " | Level: " + adminLevel;
    }
}