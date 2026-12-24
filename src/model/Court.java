package model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class Court {
    public enum Status {
        AVAILABLE,
        RESERVED,
        UNDER_MAINTENANCE
    }

    private int courtId;
    private String courtName;
    private String sportType;
    private double hourlyRate;
    private Status status;

    public Court(int courtId, String courtName, String sportType, double hourlyRate) {
        this.courtId = courtId;
        this.courtName = courtName;
        this.sportType = sportType;
        this.hourlyRate = hourlyRate;
        this.status = Status.AVAILABLE;
    }

    public void updateDetails(String courtName, String sportType, double hourlyRate) {
        this.courtName = courtName;
        this.sportType = sportType;
        this.hourlyRate = hourlyRate;
    }

    public boolean isUnderMaintenance() {
        return this.status == Status.UNDER_MAINTENANCE;
    }

    public void setUnderMaintenance(boolean underMaintenance) {
        this.status = underMaintenance ? Status.UNDER_MAINTENANCE : Status.AVAILABLE;
    }

    public boolean isAvailable() {
        return this.status == Status.AVAILABLE;
    }

    public boolean checkAvailability(LocalDate date, LocalTime startTime, LocalTime endTime,
            List<Booking> bookings, List<TrainingSession> sessions) {
        if (isUnderMaintenance()) {
            return false;
        }
        if (bookings != null) {
            for (Booking b : bookings) {
                if (b.getCourt().getCourtId() == this.courtId && b.overlaps(date, startTime, endTime)) {
                    return false;
                }
            }
        }
        if (sessions != null) {
            for (TrainingSession s : sessions) {
                if (s.getCourt().getCourtId() == this.courtId && s.overlaps(date, startTime, endTime)) {
                    return false;
                }
            }
        }
        return true;
    }

    public int getCourtId() {
        return courtId;
    }

    public String getCourtName() {
        return courtName;
    }

    public String getName() {
        return courtName;
    }

    public String getSportType() {
        return sportType;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return courtName + " (" + sportType + ") - " + hourlyRate + " EGP/hr [" + status + "]";
    }
}