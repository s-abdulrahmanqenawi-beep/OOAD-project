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
    private MembershipPlan plan;
    private LocalDate startDate;
    private LocalDate endDate;
    private Status status;
    private boolean autoRenew;
    private Payment payment;

    public Subscription(int subscriptionId, Member member, MembershipPlan plan,
            LocalDate startDate, Payment payment) {
        this.subscriptionId = subscriptionId;
        this.member = member;
        this.plan = plan;
        this.startDate = startDate;
        this.endDate = startDate.plusMonths(plan.getDurationMonths());
        this.status = Status.ACTIVE;
        this.autoRenew = true;
        this.payment = payment;
    }

    public void checkExpiration() {
        if (status == Status.ACTIVE && LocalDate.now().isAfter(endDate)) {
            this.status = Status.EXPIRED;
            this.autoRenew = false;
        }
    }

    public boolean isActive() {
        checkExpiration();
        return this.status == Status.ACTIVE;
    }

    public void renew(Payment renewalPayment) {
        checkExpiration();
        LocalDate baseDate = endDate.isAfter(LocalDate.now()) ? endDate : LocalDate.now();
        this.endDate = baseDate.plusMonths(plan.getDurationMonths());
        this.status = Status.ACTIVE;
        this.autoRenew = true;
        this.payment = renewalPayment;
    }

    public void cancel() {
        this.status = Status.CANCELLED;
        this.autoRenew = false;
    }

    public int getSubscriptionId() {
        return subscriptionId;
    }

    public Member getMember() {
        return member;
    }

    public MembershipPlan getPlan() {
        return plan;
    }

    public String getPlanName() {
        return plan.getPlanName();
    }

    public double getPrice() {
        return plan.getPrice();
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

    public boolean isAutoRenew() {
        return autoRenew;
    }

    public Payment getPayment() {
        return payment;
    }

    @Override
    public String toString() {
        checkExpiration();
        return "Sub #" + subscriptionId + " | " + plan.getPlanName()
                + " | " + startDate + " -> " + endDate
                + " | " + status + " | Auto-Renew: " + (autoRenew ? "ON" : "OFF");
    }
}