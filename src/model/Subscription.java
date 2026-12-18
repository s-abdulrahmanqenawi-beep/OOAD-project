package model;

import java.time.LocalDate;

public class Subscription {
    public enum Status {
        ACTIVE,
        EXPIRED,
        CANCELLED
    }

    private int subscriptionId;
    private Member member;
    private String planName;
    private double price;
    private LocalDate startDate;
    private LocalDate endDate;
    private Status status;

    public Subscription(int subscriptionId, Member member, String planName, double price, int durationMonths) {
        this.subscriptionId = subscriptionId;
        this.member = member;
        this.planName = planName;
        this.price = price;
        this.startDate = LocalDate.now();
        this.endDate = startDate.plusMonths(durationMonths);
        this.status = Status.ACTIVE;
        member.setActiveSubscription(true);
    }

    public void cancel() {
        this.status = Status.CANCELLED;
        this.member.setActiveSubscription(false);
    }

    public void checkExpiration() {
        if (LocalDate.now().isAfter(endDate) && status == Status.ACTIVE) {
            this.status = Status.EXPIRED;
            this.member.setActiveSubscription(false);
        }
    }

    public int getSubscriptionId() {
        return subscriptionId;
    }

    public Member getMember() {
        return member;
    }

    public String getPlanName() {
        return planName;
    }

    public double getPrice() {
        return price;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public Status getStatus() {
        return status;
    }
}