package model;

public class Admin extends User {
    private String adminLevel;

    public Admin(int userId, String fullName, String email, String phone,
            String rawPassword, String adminLevel) {
        super(userId, fullName, email, phone, rawPassword, Role.ADMIN);
        this.adminLevel = adminLevel;
    }

    public String getAdminLevel() {
        return adminLevel;
    }

    public void setAdminLevel(String adminLevel) {
        this.adminLevel = adminLevel;
    }

    @Override
    public String getUserSummary() {
        return "[ADMIN] " + fullName + " | Level: " + adminLevel
                + " | Email: " + email + " | Phone: " + phone;
    }

    @Override
    public String toString() {
        return fullName + " (" + adminLevel + ")";
    }
}