package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Member extends User {
    private static int totalMembers = 0;

    private String membershipNumber;
    private LocalDate dateOfBirth;
    private List<Subscription> subscriptions;

    public Member(int userId, String fullName, String email, String phone,
            String rawPassword, String membershipNumber, LocalDate dateOfBirth) {
        super(userId, fullName, email, phone, rawPassword, Role.MEMBER);
        this.membershipNumber = membershipNumber;
        this.dateOfBirth = dateOfBirth;
        this.subscriptions = new ArrayList<Subscription>();
        totalMembers++;
    }

    public static int getTotalMembers() {
        return totalMembers;
    }

    public void addSubscription(Subscription subscription) {
        if (subscription != null) {
            subscriptions.add(subscription);
        }
    }

    public Subscription getCurrentSubscription() {
        for (int i = subscriptions.size() - 1; i >= 0; i--) {
            Subscription sub = subscriptions.get(i);
            sub.checkExpiration();
            if (sub.getStatus() == Subscription.Status.ACTIVE) {
                return sub;
            }
        }
        return subscriptions.isEmpty() ? null : subscriptions.get(subscriptions.size() - 1);
    }

    public boolean hasActiveSubscription() {
        for (Subscription sub : subscriptions) {
            if (sub.isActive()) {
                return true;
            }
        }
        return false;
    }

    public String getMembershipNumber() {
        return membershipNumber;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public List<Subscription> getSubscriptions() {
        return Collections.unmodifiableList(subscriptions);
    }

    @Override
    public String getUserSummary() {
        String subStatus = hasActiveSubscription() ? "ACTIVE" : "INACTIVE";
        return "[MEMBER] " + fullName + " | ID: " + membershipNumber
                + " | Email: " + email + " | Phone: " + phone
                + " | DOB: " + dateOfBirth + " | Subscription: " + subStatus;
    }

    @Override
    public String toString() {
        return fullName + " (" + membershipNumber + ")";
    }
}