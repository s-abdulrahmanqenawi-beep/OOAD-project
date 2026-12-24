package model;

public class Coach extends User {
    private String specialization;
    private int experienceYears;

    public Coach(int userId, String fullName, String email, String phone,
            String rawPassword, String specialization, int experienceYears) {
        super(userId, fullName, email, phone, rawPassword, Role.COACH);
        this.specialization = specialization;
        this.experienceYears = experienceYears;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(int experienceYears) {
        this.experienceYears = experienceYears;
    }

    @Override
    public String getUserSummary() {
        return "[COACH] " + fullName + " | Dept: " + specialization
                + " | Exp: " + experienceYears + " yrs | Email: " + email + " | Phone: " + phone;
    }

    @Override
    public String toString() {
        return fullName + " (" + specialization + ")";
    }
}