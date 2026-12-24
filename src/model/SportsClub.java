package model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SportsClub {
    private String clubName;
    private String address;
    private List<Court> courts;

    public SportsClub(String clubName, String address) {
        this.clubName = clubName;
        this.address = address;
        this.courts = new ArrayList<Court>();
    }

    public void addCourt(Court court) {
        if (court != null) {
            courts.add(court);
        }
    }

    public boolean removeCourt(Court court) {
        return courts.remove(court);
    }

    public Court findCourtById(int courtId) {
        for (Court c : courts) {
            if (c.getCourtId() == courtId) {
                return c;
            }
        }
        return null;
    }

    public List<Court> getAvailableCourts(String sportType, LocalDate date, LocalTime startTime,
            LocalTime endTime, List<Booking> bookings, List<TrainingSession> sessions) {
        List<Court> result = new ArrayList<Court>();
        for (Court court : courts) {
            boolean matchesSport = (sportType == null || sportType.trim().isEmpty()
                    || sportType.equalsIgnoreCase("ALL")
                    || court.getSportType().equalsIgnoreCase(sportType.trim()));
            if (matchesSport && court.checkAvailability(date, startTime, endTime, bookings, sessions)) {
                result.add(court);
            }
        }
        return result;
    }

    public List<Court> getAvailableCourts(String sportType) {
        List<Court> result = new ArrayList<Court>();
        for (Court court : courts) {
            boolean matchesSport = (sportType == null || sportType.trim().isEmpty()
                    || sportType.equalsIgnoreCase("ALL")
                    || court.getSportType().equalsIgnoreCase(sportType.trim()));
            if (matchesSport && !court.isUnderMaintenance()) {
                result.add(court);
            }
        }
        return result;
    }

    public String getClubName() {
        return clubName;
    }

    public String getAddress() {
        return address;
    }

    public List<Court> getCourts() {
        return Collections.unmodifiableList(courts);
    }
}