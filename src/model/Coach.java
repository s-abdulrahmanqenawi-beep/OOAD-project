package model;

public class Coach extends User {
    private String specialization;
    private int experienceYears;

    public Coach(int userId, String name, String email, String password, String specialization, int experienceYears) {
        super(userId, name, email, password, Role.COACH);
        this.specialization = specialization;
        this.experienceYears = experienceYears;
    }

    public String getSpecialization() {
        return specialization;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    @Override
    public String getUserSummary() {
        return "Coach: " + name + " | Sport: " + specialization + " (" + experienceYears + " yrs)";
    }
}