package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TrainingSession {
    private int sessionId;
    private String title;
    private Coach coach;
    private Court court;
    private LocalDateTime schedule;
    private int maxCapacity;
    private List<Member> enrolledMembers;

    public TrainingSession(int sessionId, String title, Coach coach, Court court, LocalDateTime schedule,
            int maxCapacity) {
        this.sessionId = sessionId;
        this.title = title;
        this.coach = coach;
        this.court = court;
        this.schedule = schedule;
        this.maxCapacity = maxCapacity;
        this.enrolledMembers = new ArrayList<>();
    }

    public boolean enrollMember(Member member) {
        if (enrolledMembers.size() < maxCapacity && !enrolledMembers.contains(member)) {
            enrolledMembers.add(member);
            return true;
        }
        return false;
    }

    public boolean removeMember(Member member) {
        return enrolledMembers.remove(member);
    }

    public int getSessionId() {
        return sessionId;
    }

    public String getTitle() {
        return title;
    }

    public Coach getCoach() {
        return coach;
    }

    public Court getCourt() {
        return court;
    }

    public LocalDateTime getSchedule() {
        return schedule;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public List<Member> getEnrolledMembers() {
        return enrolledMembers;
    }
}