package model;

public class MembershipPlan {
    private int planId;
    private String planName;
    private int durationMonths;
    private double price;
    private boolean active;

    public MembershipPlan(int planId, String planName, int durationMonths, double price) {
        this.planId = planId;
        this.planName = planName;
        this.durationMonths = durationMonths;
        this.price = price;
        this.active = true;
    }

    public void updatePlan(String planName, int durationMonths, double price, boolean active) {
        this.planName = planName;
        this.durationMonths = durationMonths;
        this.price = price;
        this.active = active;
    }

    public int getPlanId() {
        return planId;
    }

    public String getPlanName() {
        return planName;
    }

    public int getDurationMonths() {
        return durationMonths;
    }

    public double getPrice() {
        return price;
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public String toString() {
        return planName + " - " + durationMonths + " mo(s) - " + price + " EGP"
                + (active ? "" : " [DISCONTINUED]");
    }
}