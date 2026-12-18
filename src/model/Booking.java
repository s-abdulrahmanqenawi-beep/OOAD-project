package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
    private LocalDateTime dateTime;
    private int durationHours;
    private Status status;
    private List<Equipment> rentedEquipment;

    public Booking(int bookingId, Member member, Court court, LocalDateTime dateTime, int durationHours) {
        this.bookingId = bookingId;
        this.member = member;
        this.court = court;
        this.dateTime = dateTime;
        this.durationHours = durationHours;
        this.status = Status.PENDING;
        this.rentedEquipment = new ArrayList<>();
    }

    public void addEquipment(Equipment equipment) {
        if (equipment.rent(1)) {
            rentedEquipment.add(equipment);
        }
    }

    public double calculateTotalCost() {
        double total = court.getHourlyRate() * durationHours;
        for (Equipment eq : rentedEquipment) {
            total += eq.getRentalPrice();
        }
        return total;
    }

    public void confirm() {
        this.status = Status.CONFIRMED;
        this.court.setStatus(Court.Status.RESERVED);
    }

    public void complete() {
        this.status = Status.COMPLETED;
        this.court.setStatus(Court.Status.AVAILABLE);
        for (Equipment eq : rentedEquipment) {
            eq.returnEquipment(1);
        }
    }

    public void cancel() {
        this.status = Status.CANCELLED;
        this.court.setStatus(Court.Status.AVAILABLE);
        for (Equipment eq : rentedEquipment) {
            eq.returnEquipment(1);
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

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public int getDurationHours() {
        return durationHours;
    }

    public Status getStatus() {
        return status;
    }

    public List<Equipment> getRentedEquipment() {
        return rentedEquipment;
    }
}