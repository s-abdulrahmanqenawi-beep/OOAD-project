package model;

public class Member extends User {
    private static int totalMembers = 0;
    private String membershipNumber;
    private boolean activeSubscription;

    public Member(int userId, String name, String email, String password, String membershipNumber) {
        super(userId, name, email, password, Role.MEMBER);
        this.membershipNumber = membershipNumber;
        this.activeSubscription = true;
        totalMembers++;
    }

    public static int getTotalMembers() {
        return totalMembers;
    }

    public String getMembershipNumber() {
        return membershipNumber;
    }

    public boolean hasActiveSubscription() {
        return activeSubscription;
    }

    public void setActiveSubscription(boolean activeSubscription) {
        this.activeSubscription = activeSubscription;
    }

    @Override
    public String getUserSummary() {
        return "Member: " + name + " | ID: " + membershipNumber + " | Active: " + activeSubscription;
    }
}