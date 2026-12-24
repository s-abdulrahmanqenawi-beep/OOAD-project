package model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TrainingSession {
    public enum Status {
        SCHEDULED,
        CANCELLED,
        COMPLETED
    }

    private int sessionId;
    private String title;
    private String sportType;
    private Coach coach;
    private Court court;
    private LocalDate sessionDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private int maxCapacity;
    private Status status;
    private List<Member> enrolledMembers;
    private Map<Integer, Boolean> attendanceMap;

    public TrainingSession(int sessionId, String title, String sportType, Coach coach, Court court,
            LocalDate sessionDate, LocalTime startTime, LocalTime endTime, int maxCapacity) {
        this.sessionId = sessionId;
        this.title = title;
        this.sportType = sportType;
        this.coach = coach;
        this.court = court;
        this.sessionDate = sessionDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.maxCapacity = maxCapacity;
        this.status = Status.SCHEDULED;
        this.enrolledMembers = new ArrayList<Member>();
        this.attendanceMap = new HashMap<Integer, Boolean>();
    }

    public int getRemainingSeats() {
        return Math.max(0, maxCapacity - enrolledMembers.size());
    }

    public boolean overlaps(LocalDate date, LocalTime start, LocalTime end) {
        if (status != Status.SCHEDULED) {
            return false;
        }
        return this.sessionDate.equals(date)
                && this.startTime.isBefore(end)
                && start.isBefore(this.endTime);
    }

    public boolean enrollMember(Member member) {
        if (status == Status.SCHEDULED && getRemainingSeats() > 0 && !enrolledMembers.contains(member)) {
            enrolledMembers.add(member);
            attendanceMap.put(member.getUserId(), false);
            return true;
        }
        return false;
    }

    public boolean removeMember(Member member) {
        boolean removed = enrolledMembers.remove(member);
        if (removed) {
            attendanceMap.remove(member.getUserId());
        }
        return removed;
    }

    public boolean recordAttendance(Member member, boolean present) {
        if (member != null && enrolledMembers.contains(member)) {
            attendanceMap.put(member.getUserId(), present);
            return true;
        }
        return false;
    }

    public boolean isMemberPresent(int memberId) {
        return Boolean.TRUE.equals(attendanceMap.get(memberId));
    }

    public int getPresentCount() {
        int count = 0;
        for (Boolean present : attendanceMap.values()) {
            if (Boolean.TRUE.equals(present)) {
                count++;
            }
        }
        return count;
    }

    public void updateSession(String title, String sportType, Court court, LocalDate sessionDate,
            LocalTime startTime, LocalTime endTime, int maxCapacity) {
        this.title = title;
        this.sportType = sportType;
        this.court = court;
        this.sessionDate = sessionDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.maxCapacity = maxCapacity;
    }

    public void cancelSession() {
        this.status = Status.CANCELLED;
    }

    public void completeSession() {
        this.status = Status.COMPLETED;
    }

    public int getSessionId() {
        return sessionId;
    }

    public String getTitle() {
        return title;
    }

    public String getSportType() {
        return sportType;
    }

    public Coach getCoach() {
        return coach;
    }

    public Court getCourt() {
        return court;
    }

    public LocalDate getSessionDate() {
        return sessionDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public Status getStatus() {
        return status;
    }

    public List<Member> getEnrolledMembers() {
        return Collections.unmodifiableList(enrolledMembers);
    }

    public Map<Integer, Boolean> getAttendanceMap() {
        return Collections.unmodifiableMap(attendanceMap);
    }

    @Override
    public String toString() {
        return "Session #" + sessionId + " | " + title + " (" + sportType + ") | Coach: " + coach.getFullName()
                + " | " + court.getCourtName() + " | " + sessionDate + " " + startTime + "-" + endTime
                + " | Seats: " + enrolledMembers.size() + "/" + maxCapacity + " | " + status;
    }
}