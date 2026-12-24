package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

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
    private String referenceType;
    private String referenceDescription;
    private LocalDateTime paymentDate;
    private Status status;
    private String transactionId;

    public Payment(int paymentId, Member member, double amount, String paymentMethod,
            String referenceType, String referenceDescription) {
        this.paymentId = paymentId;
        this.member = member;
        this.amount = Math.round(amount * 100.0) / 100.0;
        this.paymentMethod = paymentMethod;
        this.referenceType = referenceType;
        this.referenceDescription = referenceDescription;
        this.paymentDate = LocalDateTime.now();
        this.status = Status.PENDING;
        this.transactionId = "N/A";
    }

    public boolean processTransaction(boolean gatewayApproved) {
        if (amount > 0 && gatewayApproved) {
            this.status = Status.PAID;
            this.transactionId = "TXN-" + paymentId + "-" + (System.currentTimeMillis() % 100000);
            return true;
        }
        this.status = Status.FAILED;
        return false;
    }

    public boolean processTransaction() {
        return processTransaction(true);
    }

    public String generateReceipt() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return "========================================\n"
                + "         PAYMENT RECEIPT #" + paymentId + "\n"
                + "========================================\n"
                + "Transaction ID : " + transactionId + "\n"
                + "Member         : " + member.getFullName() + " (" + member.getEmail() + ")\n"
                + "Type           : " + referenceType + "\n"
                + "Details        : " + referenceDescription + "\n"
                + "Amount         : " + amount + " EGP\n"
                + "Method         : " + paymentMethod + "\n"
                + "Date           : " + paymentDate.format(fmt) + "\n"
                + "Status         : " + status + "\n"
                + "========================================";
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

    public String getReferenceType() {
        return referenceType;
    }

    public String getReferenceDescription() {
        return referenceDescription;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public Status getStatus() {
        return status;
    }

    public String getTransactionId() {
        return transactionId;
    }
}