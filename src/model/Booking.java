package model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Booking {
    public enum Status {
        PENDING,
        CONFIRMED,
        COMPLETED,
        CANCELLED
    }

    private int bookingId;
    private Member member;
    private Court court;
    private LocalDate bookingDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Status status;
    private List<EquipmentRental> rentedEquipment;
    private double totalFee;
    private Payment payment;

    public Booking(int bookingId, Member member, Court court,
            LocalDate bookingDate, LocalTime startTime, LocalTime endTime) {
        this.bookingId = bookingId;
        this.member = member;
        this.court = court;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = Status.PENDING;
        this.rentedEquipment = new ArrayList<EquipmentRental>();
        this.totalFee = calculateTotalFee();
    }

    public boolean addEquipmentRental(Equipment equipment, int quantity) {
        if (equipment != null && equipment.rent(quantity)) {
            rentedEquipment.add(new EquipmentRental(equipment, quantity));
            this.totalFee = calculateTotalFee();
            return true;
        }
        return false;
    }

    public double calculateTotalFee() {
        double hours = Duration.between(startTime, endTime).toMinutes() / 60.0;
        double total = hours * court.getHourlyRate();
        for (EquipmentRental rental : rentedEquipment) {
            total += rental.getSubTotal();
        }
        this.totalFee = Math.round(total * 100.0) / 100.0;
        return this.totalFee;
    }

    public boolean overlaps(LocalDate date, LocalTime start, LocalTime end) {
        if (status == Status.CANCELLED || status == Status.COMPLETED) {
            return false;
        }
        return this.bookingDate.equals(date)
                && this.startTime.isBefore(end)
                && start.isBefore(this.endTime);
    }

    public void confirmBooking(Payment payment) {
        this.payment = payment;
        this.status = Status.CONFIRMED;
    }

    public void reschedule(LocalDate newDate, LocalTime newStart, LocalTime newEnd) {
        this.bookingDate = newDate;
        this.startTime = newStart;
        this.endTime = newEnd;
        this.totalFee = calculateTotalFee();
    }

    public void completeBooking() {
        if (status == Status.CANCELLED || status == Status.COMPLETED) {
            return;
        }
        this.status = Status.COMPLETED;
        returnAllEquipment();
    }

    public void cancelBooking() {
        if (status == Status.CANCELLED || status == Status.COMPLETED) {
            return;
        }
        this.status = Status.CANCELLED;
        returnAllEquipment();
    }

    private void returnAllEquipment() {
        for (EquipmentRental rental : rentedEquipment) {
            rental.getEquipment().returnEquipment(rental.getQuantity());
        }
    }

    public int getBookingId() {
        return bookingId;
    }

    public Member getMember() {
        return member;
    }

    public Court getCourt() {
        return court;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public Status getStatus() {
        return status;
    }

    public List<EquipmentRental> getRentedEquipment() {
        return Collections.unmodifiableList(rentedEquipment);
    }

    public double getTotalFee() {
        return totalFee;
    }

    public Payment getPayment() {
        return payment;
    }

    @Override
    public String toString() {
        return "Booking #" + bookingId + " | " + court.getCourtName()
                + " | " + bookingDate + " " + startTime + "-" + endTime
                + " | " + totalFee + " EGP | " + status;
    }
}