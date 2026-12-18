package model;

import java.time.LocalDateTime;

public class Payment {
    public enum Status {
        PENDING,
        PAID,
        FAILED
    }

    private int paymentId;
    private Member member;
    private double amount;
    private String paymentMethod;
    private LocalDateTime paymentDate;
    private Status status;

    public Payment(int paymentId, Member member, double amount, String paymentMethod) {
        this.paymentId = paymentId;
        this.member = member;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentDate = LocalDateTime.now();
        this.status = Status.PENDING;
    }

    public void processPayment() {
        if (amount > 0) {
            this.status = Status.PAID;
        } else {
            this.status = Status.FAILED;
        }
    }

    public int getPaymentId() {
        return paymentId;
    }

    public Member getMember() {
        return member;
    }

    public double getAmount() {
        return amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public Status getStatus() {
        return status;
    }
}