package model;

public class Court {
    public enum Status {
        AVAILABLE,
        RESERVED,
        UNDER_MAINTENANCE
    }

    private int courtId;
    private String name;
    private String sportType;
    private double hourlyRate;
    private Status status;

    public Court(int courtId, String name, String sportType, double hourlyRate) {
        this.courtId = courtId;
        this.name = name;
        this.sportType = sportType;
        this.hourlyRate = hourlyRate;
        this.status = Status.AVAILABLE;
    }

    public int getCourtId() {
        return courtId;
    }

    public String getName() {
        return name;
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

    public boolean isAvailable() {
        return this.status == Status.AVAILABLE;
    }

    @Override
    public String toString() {
        return name + " (" + sportType + ") - " + hourlyRate + " EGP/hr [" + status + "]";
    }
}