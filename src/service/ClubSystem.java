package service;

import model.Admin;
import model.Booking;
import model.Coach;
import model.Court;
import model.Equipment;
import model.Member;
import model.MembershipPlan;
import model.Payment;
import model.Role;
import model.SportsClub;
import model.Subscription;
import model.TrainingSession;
import model.User;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ClubSystem {
    private static ClubSystem instance;

    private SportsClub club;
    private List<User> users;
    private List<MembershipPlan> plans;
    private List<Equipment> equipmentList;
    private List<Booking> bookings;
    private List<TrainingSession> sessions;
    private List<Subscription> subscriptions;
    private List<Payment> payments;

    private int nextUserId = 1;
    private int nextCourtId = 1;
    private int nextPlanId = 1;
    private int nextEquipmentId = 1;
    private int nextBookingId = 1;
    private int nextSessionId = 1;
    private int nextSubscriptionId = 1;
    private int nextPaymentId = 1;

    private ClubSystem() {
        this.club = new SportsClub("Zewail Sports Club", "6th of October, Giza");
        this.users = new ArrayList<User>();
        this.plans = new ArrayList<MembershipPlan>();
        this.equipmentList = new ArrayList<Equipment>();
        this.bookings = new ArrayList<Booking>();
        this.sessions = new ArrayList<TrainingSession>();
        this.subscriptions = new ArrayList<Subscription>();
        this.payments = new ArrayList<Payment>();
        seedInitialData();
    }

    public static synchronized ClubSystem getInstance() {
        if (instance == null) {
            instance = new ClubSystem();
        }
        return instance;
    }

    private void seedInitialData() {
        // Courts
        Court footballCourt = new Court(nextCourtId++, "Football Court 1", "Football", 300.0);
        Court tennisCourt = new Court(nextCourtId++, "Tennis Court A", "Tennis", 200.0);
        Court squashCourt = new Court(nextCourtId++, "Squash Court 1", "Squash", 150.0);
        Court swimmingPool = new Court(nextCourtId++, "Swimming Lane 1", "Swimming", 120.0);
        club.addCourt(footballCourt);
        club.addCourt(tennisCourt);
        club.addCourt(squashCourt);
        club.addCourt(swimmingPool);

        // Membership Plans
        MembershipPlan monthlyPlan = new MembershipPlan(nextPlanId++, "Monthly", 1, 500.0);
        MembershipPlan annualPlan = new MembershipPlan(nextPlanId++, "Annual", 12, 4800.0);
        MembershipPlan vipPlan = new MembershipPlan(nextPlanId++, "VIP", 12, 8500.0);
        plans.add(monthlyPlan);
        plans.add(annualPlan);
        plans.add(vipPlan);

        // Equipment
        Equipment tennisRacket = new Equipment(nextEquipmentId++, "Tennis Racket", 10, 50.0);
        Equipment football = new Equipment(nextEquipmentId++, "Football", 8, 40.0);
        Equipment squashRacket = new Equipment(nextEquipmentId++, "Squash Racket", 6, 45.0);
        Equipment goggles = new Equipment(nextEquipmentId++, "Swimming Goggles", 12, 30.0);
        equipmentList.add(tennisRacket);
        equipmentList.add(football);
        equipmentList.add(squashRacket);
        equipmentList.add(goggles);

        // Users
        Member member1 = new Member(nextUserId++, "Abdulrahman Qenawi", "member@club.com",
                "01000000001", "1234", "MEM-1001", LocalDate.of(2005, 5, 15));
        // Member 2 intentionally has no active subscription to demonstrate FR3
        // verification
        Member member2 = new Member(nextUserId++, "Marwan Abdelhamid", "marwan@club.com",
                "01000000002", "1234", "MEM-1002", LocalDate.of(2005, 8, 20));
        Coach coach1 = new Coach(nextUserId++, "Coach Ahmed", "coach@club.com",
                "01000000003", "1234", "Tennis", 8);
        Coach coach2 = new Coach(nextUserId++, "Coach Sara", "sara@club.com",
                "01000000004", "1234", "Football", 6);
        Admin admin = new Admin(nextUserId++, "Club Admin", "admin@club.com",
                "01000000005", "1234", "Super Admin");

        users.add(member1);
        users.add(member2);
        users.add(coach1);
        users.add(coach2);
        users.add(admin);

        // Seed active subscription for member1
        Payment subPay = new Payment(nextPaymentId++, member1, monthlyPlan.getPrice(),
                "Credit Card", "SUBSCRIPTION", "Monthly Membership Plan");
        subPay.processTransaction(true);
        payments.add(subPay);
        Subscription sub1 = new Subscription(nextSubscriptionId++, member1, monthlyPlan,
                LocalDate.now().minusDays(5), subPay);
        subscriptions.add(sub1);
        member1.addSubscription(sub1);

        // Seed one confirmed booking for member1 tomorrow 10:00 - 12:00
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalDate dayAfter = LocalDate.now().plusDays(2);
        Booking b1 = new Booking(nextBookingId++, member1, tennisCourt,
                tomorrow, LocalTime.of(10, 0), LocalTime.of(12, 0));
        b1.addEquipmentRental(tennisRacket, 2);
        Payment bPay = new Payment(nextPaymentId++, member1, b1.calculateTotalFee(),
                "Credit Card", "BOOKING", "Tennis Court A (" + tomorrow + " 10:00-12:00)");
        bPay.processTransaction(true);
        payments.add(bPay);
        b1.confirmBooking(bPay);
        bookings.add(b1);

        // Seed training sessions (no overlap with b1)
        TrainingSession s1 = new TrainingSession(nextSessionId++, "Tennis Fundamentals", "Tennis",
                coach1, tennisCourt, dayAfter, LocalTime.of(17, 0), LocalTime.of(18, 30), 8);
        s1.enrollMember(member1);
        sessions.add(s1);

        TrainingSession s2 = new TrainingSession(nextSessionId++, "Football Tactics", "Football",
                coach2, footballCourt, tomorrow, LocalTime.of(18, 0), LocalTime.of(19, 30), 12);
        sessions.add(s2);

        for (Court c : club.getCourts()) {
            syncCourtStatus(c);
        }
    }

    // ==================== Helpers & Security (RBAC) ====================

    private void requireAdmin(User actor) throws ClubException {
        if (actor == null || actor.getRole() != Role.ADMIN) {
            throw new ClubException("Access denied: Admin privileges required.");
        }
    }

    private void requireCoachOrAdmin(User actor) throws ClubException {
        if (actor == null || (actor.getRole() != Role.COACH && actor.getRole() != Role.ADMIN)) {
            throw new ClubException("Access denied: Coach or Admin privileges required.");
        }
    }

    private void validateDateTimeSlot(LocalDate date, LocalTime start, LocalTime end) throws ClubException {
        if (date == null || start == null || end == null) {
            throw new ClubException("Date, start time, and end time are required.");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new ClubException("Selected date cannot be in the past.");
        }
        if (!start.isBefore(end)) {
            throw new ClubException("Start time must be before end time.");
        }
    }

    private boolean isEmailTaken(String email, User excludeUser) {
        for (User u : users) {
            if (u != excludeUser && u.getEmail().equalsIgnoreCase(email.trim())) {
                return true;
            }
        }
        return false;
    }

    private boolean isCourtSlotAvailable(Court court, LocalDate date, LocalTime start, LocalTime end,
            Booking excludeBooking, TrainingSession excludeSession) {
        if (court.isUnderMaintenance()) {
            return false;
        }
        for (Booking b : bookings) {
            if (b != excludeBooking && b.getCourt().getCourtId() == court.getCourtId()
                    && b.overlaps(date, start, end)) {
                return false;
            }
        }
        for (TrainingSession s : sessions) {
            if (s != excludeSession && s.getCourt().getCourtId() == court.getCourtId()
                    && s.overlaps(date, start, end)) {
                return false;
            }
        }
        return true;
    }

    private boolean hasCoachConflict(Coach coach, LocalDate date, LocalTime start, LocalTime end,
            TrainingSession excludeSession) {
        for (TrainingSession s : sessions) {
            if (s != excludeSession && s.getCoach().equals(coach) && s.overlaps(date, start, end)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasMemberScheduleConflict(Member member, LocalDate date, LocalTime start, LocalTime end) {
        for (TrainingSession s : sessions) {
            if (s.getEnrolledMembers().contains(member) && s.overlaps(date, start, end)) {
                return true;
            }
        }
        for (Booking b : bookings) {
            if (b.getMember().equals(member) && b.overlaps(date, start, end)) {
                return true;
            }
        }
        return false;
    }

    private void syncCourtStatus(Court court) {
        if (court == null || court.isUnderMaintenance()) {
            return;
        }
        LocalDate today = LocalDate.now();
        boolean hasUpcoming = false;
        for (Booking b : bookings) {
            if (b.getCourt().getCourtId() == court.getCourtId()
                    && b.getStatus() == Booking.Status.CONFIRMED
                    && !b.getBookingDate().isBefore(today)) {
                hasUpcoming = true;
                break;
            }
        }
        if (!hasUpcoming) {
            for (TrainingSession s : sessions) {
                if (s.getCourt().getCourtId() == court.getCourtId()
                        && s.getStatus() == TrainingSession.Status.SCHEDULED
                        && !s.getSessionDate().isBefore(today)) {
                    hasUpcoming = true;
                    break;
                }
            }
        }
        court.setStatus(hasUpcoming ? Court.Status.RESERVED : Court.Status.AVAILABLE);
    }

    // ==================== FR1: Account & Profile ====================

    public User login(String email, String password) throws ClubException {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new ClubException("Please enter both email and password.");
        }
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email.trim()) && u.verifyPassword(password)) {
                return u;
            }
        }
        throw new ClubException("Invalid email or password.");
    }

    public synchronized Member registerMember(String fullName, String email, String phone,
            String password, LocalDate dateOfBirth) throws ClubException {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new ClubException("Full name is required.");
        }
        if (email == null || !email.trim().contains("@")) {
            throw new ClubException("A valid email address is required.");
        }
        if (isEmailTaken(email, null)) {
            throw new ClubException("This email is already registered.");
        }
        if (phone == null || phone.trim().isEmpty()) {
            throw new ClubException("Phone number is required.");
        }
        if (password == null || password.length() < 4) {
            throw new ClubException("Password must be at least 4 characters.");
        }
        if (dateOfBirth == null || dateOfBirth.isAfter(LocalDate.now())) {
            throw new ClubException("Valid date of birth is required.");
        }
        int id = nextUserId++;
        String memNo = "MEM-" + (1000 + Member.getTotalMembers() + 1);
        Member member = new Member(id, fullName.trim(), email.trim(), phone.trim(), password, memNo, dateOfBirth);
        users.add(member);
        return member;
    }

    public synchronized void updateUserProfile(User user, String newName, String newEmail, String newPhone)
            throws ClubException {
        if (user == null) {
            throw new ClubException("User is required.");
        }
        if (newName == null || newName.trim().isEmpty()
                || newEmail == null || !newEmail.trim().contains("@")
                || newPhone == null || newPhone.trim().isEmpty()) {
            throw new ClubException("Name, valid email, and phone are required.");
        }
        if (isEmailTaken(newEmail, user)) {
            throw new ClubException("Email is already used by another account.");
        }
        user.updateProfile(newName.trim(), newEmail.trim(), newPhone.trim());
    }

    public synchronized void changeUserPassword(User user, String currentPassword, String newPassword)
            throws ClubException {
        if (!user.verifyPassword(currentPassword)) {
            throw new ClubException("Current password is incorrect.");
        }
        if (newPassword == null || newPassword.length() < 4) {
            throw new ClubException("New password must be at least 4 characters.");
        }
        user.changePassword(newPassword);
    }

    // ==================== FR2 & FR3: Subscriptions ====================

    public void verifyActiveMembership(Member member) throws ClubException {
        if (member == null || !member.hasActiveSubscription()) {
            throw new ClubException(
                    "Active membership subscription required. Please subscribe or renew in 'My Subscription'.");
        }
    }

    public synchronized Subscription subscribeMember(Member member, MembershipPlan plan,
            String paymentMethod, boolean gatewayApproved) throws ClubException {
        if (member == null || plan == null) {
            throw new ClubException("Member and membership plan are required.");
        }
        if (!plan.isActive()) {
            throw new ClubException("Selected membership plan is discontinued.");
        }
        Payment payment = new Payment(nextPaymentId++, member, plan.getPrice(),
                paymentMethod, "SUBSCRIPTION", "New " + plan.getPlanName() + " Plan");
        boolean paid = payment.processTransaction(gatewayApproved);
        payments.add(payment);
        if (!paid) {
            throw new ClubException("Payment declined by Payment Gateway. Subscription was not activated.");
        }
        Subscription current = member.getCurrentSubscription();
        if (current != null && current.isActive()) {
            current.cancel();
        }
        Subscription sub = new Subscription(nextSubscriptionId++, member, plan, LocalDate.now(), payment);
        subscriptions.add(sub);
        member.addSubscription(sub);
        return sub;
    }

    public synchronized Payment renewSubscription(Member member, Subscription subscription,
            String paymentMethod, boolean gatewayApproved) throws ClubException {
        if (subscription == null || !subscription.getMember().equals(member)) {
            throw new ClubException("Subscription not found for this member.");
        }
        if (!subscription.getPlan().isActive()) {
            throw new ClubException("This plan is discontinued and cannot be renewed. Please choose another plan.");
        }
        Payment payment = new Payment(nextPaymentId++, member, subscription.getPlan().getPrice(),
                paymentMethod, "SUBSCRIPTION", "Renewal: " + subscription.getPlanName() + " Plan");
        boolean paid = payment.processTransaction(gatewayApproved);
        payments.add(payment);
        if (!paid) {
            throw new ClubException("Payment declined by Payment Gateway. Subscription status remains unchanged.");
        }
        subscription.renew(payment);
        return payment;
    }

    public synchronized void cancelSubscription(Member member, Subscription subscription) throws ClubException {
        if (subscription == null || !subscription.getMember().equals(member)) {
            throw new ClubException("Subscription not found for this member.");
        }
        if (subscription.getStatus() != Subscription.Status.ACTIVE) {
            throw new ClubException("Only active subscriptions can be cancelled.");
        }
        subscription.cancel();
    }

    // ==================== FR4, FR5, FR6 & NFR2: Bookings & Equipment
    // ====================

    public List<Court> getAvailableCourts(String sportType, LocalDate date, LocalTime startTime, LocalTime endTime)
            throws ClubException {
        validateDateTimeSlot(date, startTime, endTime);
        return club.getAvailableCourts(sportType, date, startTime, endTime, bookings, sessions);
    }

    public synchronized Booking bookCourt(Member member, Court court, LocalDate date,
            LocalTime startTime, LocalTime endTime,
            Map<Equipment, Integer> requestedEquipment,
            String paymentMethod, boolean gatewayApproved,
            boolean proceedWithoutUnavailableEquipment) throws ClubException {
        verifyActiveMembership(member);
        validateDateTimeSlot(date, startTime, endTime);
        if (court == null) {
            throw new ClubException("Please select a court.");
        }
        if (court.isUnderMaintenance()) {
            throw new ClubException("This court is currently under maintenance.");
        }
        if (!isCourtSlotAvailable(court, date, startTime, endTime, null, null)) {
            throw new ClubException("Court is already reserved or occupied for this time slot (concurrency check).");
        }

        // Alternative Flow 4a: check equipment stock before committing
        Map<Equipment, Integer> rentalsToApply = new LinkedHashMap<Equipment, Integer>();
        if (requestedEquipment != null) {
            for (Map.Entry<Equipment, Integer> entry : requestedEquipment.entrySet()) {
                Equipment eq = entry.getKey();
                int qty = (entry.getValue() == null) ? 0 : entry.getValue();
                if (qty <= 0) {
                    continue;
                }
                if (eq == null || !eq.isAvailable(qty)) {
                    String name = (eq == null) ? "Unknown item" : eq.getItemName();
                    if (!proceedWithoutUnavailableEquipment) {
                        int avail = (eq == null) ? 0 : eq.getAvailableQuantity();
                        throw new ClubException("Equipment out of stock: " + name + " (Available: " + avail + ").");
                    }
                } else {
                    rentalsToApply.put(eq, qty);
                }
            }
        }

        Booking booking = new Booking(nextBookingId++, member, court, date, startTime, endTime);
        for (Map.Entry<Equipment, Integer> entry : rentalsToApply.entrySet()) {
            booking.addEquipmentRental(entry.getKey(), entry.getValue());
        }

        double total = booking.calculateTotalFee();
        Payment payment = new Payment(nextPaymentId++, member, total, paymentMethod,
                "BOOKING", court.getCourtName() + " (" + date + " " + startTime + "-" + endTime + ")");
        boolean paid = payment.processTransaction(gatewayApproved);
        payments.add(payment);

        if (!paid) {
            // Rollback rented equipment and do not save booking
            booking.cancelBooking();
            throw new ClubException("Payment declined by Payment Gateway. No booking was created.");
        }

        booking.confirmBooking(payment);
        bookings.add(booking);
        syncCourtStatus(court);
        return booking;
    }

    public synchronized void rescheduleBooking(User actor, Booking booking, LocalDate newDate,
            LocalTime newStart, LocalTime newEnd) throws ClubException {
        if (booking == null) {
            throw new ClubException("Please select a booking.");
        }
        if (actor.getRole() != Role.ADMIN && !booking.getMember().equals(actor)) {
            throw new ClubException("You can only reschedule your own bookings.");
        }
        if (booking.getStatus() != Booking.Status.CONFIRMED && booking.getStatus() != Booking.Status.PENDING) {
            throw new ClubException("Only active/confirmed bookings can be rescheduled.");
        }
        validateDateTimeSlot(newDate, newStart, newEnd);
        if (!isCourtSlotAvailable(booking.getCourt(), newDate, newStart, newEnd, booking, null)) {
            throw new ClubException("Court is not available at the new date/time slot.");
        }
        booking.reschedule(newDate, newStart, newEnd);
        syncCourtStatus(booking.getCourt());
    }

    public synchronized void cancelBooking(User actor, Booking booking) throws ClubException {
        if (booking == null) {
            throw new ClubException("Please select a booking.");
        }
        if (actor.getRole() != Role.ADMIN && !booking.getMember().equals(actor)) {
            throw new ClubException("You can only cancel your own bookings.");
        }
        if (booking.getStatus() == Booking.Status.CANCELLED || booking.getStatus() == Booking.Status.COMPLETED) {
            throw new ClubException("Booking is already " + booking.getStatus() + ".");
        }
        booking.cancelBooking();
        syncCourtStatus(booking.getCourt());
    }

    public synchronized void completeBooking(User actor, Booking booking) throws ClubException {
        requireAdmin(actor);
        if (booking == null) {
            throw new ClubException("Please select a booking.");
        }
        if (booking.getStatus() != Booking.Status.CONFIRMED) {
            throw new ClubException("Only confirmed bookings can be marked as completed.");
        }
        booking.completeBooking();
        syncCourtStatus(booking.getCourt());
    }

    // ==================== FR7, FR8, FR9: Training Sessions & Attendance
    // ====================

    public synchronized TrainingSession createSession(Coach coach, String title, String sportType,
            Court court, LocalDate date, LocalTime start,
            LocalTime end, int maxCapacity) throws ClubException {
        requireCoachOrAdmin(coach);
        validateDateTimeSlot(date, start, end);
        if (title == null || title.trim().isEmpty() || sportType == null || sportType.trim().isEmpty()) {
            throw new ClubException("Session title and sport type are required.");
        }
        if (court == null || court.isUnderMaintenance()) {
            throw new ClubException("Selected court is unavailable or under maintenance.");
        }
        if (maxCapacity <= 0) {
            throw new ClubException("Max capacity must be greater than 0.");
        }
        if (hasCoachConflict(coach, date, start, end, null)) {
            throw new ClubException("Coach already has another session scheduled during this time slot.");
        }
        if (!isCourtSlotAvailable(court, date, start, end, null, null)) {
            throw new ClubException("Selected court is already booked or used by another session.");
        }
        TrainingSession session = new TrainingSession(nextSessionId++, title.trim(), sportType.trim(),
                coach, court, date, start, end, maxCapacity);
        sessions.add(session);
        syncCourtStatus(court);
        return session;
    }

    public synchronized void updateSession(User actor, TrainingSession session, String title, String sportType,
            Court court, LocalDate date, LocalTime start, LocalTime end,
            int maxCapacity) throws ClubException {
        requireCoachOrAdmin(actor);
        if (session == null || session.getStatus() != TrainingSession.Status.SCHEDULED) {
            throw new ClubException("Only scheduled sessions can be updated.");
        }
        if (actor.getRole() != Role.ADMIN && !session.getCoach().equals(actor)) {
            throw new ClubException("You can only edit your own training sessions.");
        }
        validateDateTimeSlot(date, start, end);
        if (maxCapacity < session.getEnrolledMembers().size()) {
            throw new ClubException("Capacity cannot be smaller than enrolled members ("
                    + session.getEnrolledMembers().size() + ").");
        }
        if (court == null || court.isUnderMaintenance()) {
            throw new ClubException("Selected court is unavailable or under maintenance.");
        }
        if (hasCoachConflict(session.getCoach(), date, start, end, session)) {
            throw new ClubException("Coach has a schedule conflict at the new time slot.");
        }
        if (!isCourtSlotAvailable(court, date, start, end, null, session)) {
            throw new ClubException("Court is not available at the new time slot.");
        }
        Court oldCourt = session.getCourt();
        session.updateSession(title.trim(), sportType.trim(), court, date, start, end, maxCapacity);
        syncCourtStatus(oldCourt);
        syncCourtStatus(court);
    }

    public synchronized void cancelSession(User actor, TrainingSession session) throws ClubException {
        requireCoachOrAdmin(actor);
        if (session == null || session.getStatus() != TrainingSession.Status.SCHEDULED) {
            throw new ClubException("Only scheduled sessions can be cancelled.");
        }
        if (actor.getRole() != Role.ADMIN && !session.getCoach().equals(actor)) {
            throw new ClubException("You can only cancel your own training sessions.");
        }
        session.cancelSession();
        syncCourtStatus(session.getCourt());
    }

    public synchronized void completeSession(User actor, TrainingSession session) throws ClubException {
        requireCoachOrAdmin(actor);
        if (session == null || session.getStatus() != TrainingSession.Status.SCHEDULED) {
            throw new ClubException("Only scheduled sessions can be marked completed.");
        }
        if (actor.getRole() != Role.ADMIN && !session.getCoach().equals(actor)) {
            throw new ClubException("You can only complete your own training sessions.");
        }
        session.completeSession();
        syncCourtStatus(session.getCourt());
    }

    public synchronized void enrollInSession(Member member, TrainingSession session) throws ClubException {
        verifyActiveMembership(member);
        if (session == null || session.getStatus() != TrainingSession.Status.SCHEDULED) {
            throw new ClubException("This training session is not open for enrollment.");
        }
        if (session.getEnrolledMembers().contains(member)) {
            throw new ClubException("You are already enrolled in this session.");
        }
        if (session.getRemainingSeats() <= 0) {
            throw new ClubException("This session is full.");
        }
        if (hasMemberScheduleConflict(member, session.getSessionDate(),
                session.getStartTime(), session.getEndTime())) {
            throw new ClubException("Schedule conflict: you already have a booking or session at this time.");
        }
        session.enrollMember(member);
    }

    public synchronized void recordAttendance(User actor, TrainingSession session,
            Member member, boolean present) throws ClubException {
        requireCoachOrAdmin(actor);
        if (session == null || (actor.getRole() != Role.ADMIN && !session.getCoach().equals(actor))) {
            throw new ClubException("You can only record attendance for your own sessions.");
        }
        if (!session.recordAttendance(member, present)) {
            throw new ClubException("Member is not enrolled in this session.");
        }
    }

    // ==================== FR10 & FR11: Club Admin ====================

    public synchronized Court addCourt(User actor, String courtName, String sportType, double hourlyRate)
            throws ClubException {
        requireAdmin(actor);
        if (courtName == null || courtName.trim().isEmpty() || sportType == null || sportType.trim().isEmpty()
                || hourlyRate <= 0) {
            throw new ClubException("Valid court name, sport type, and positive hourly rate are required.");
        }
        Court court = new Court(nextCourtId++, courtName.trim(), sportType.trim(), hourlyRate);
        club.addCourt(court);
        return court;
    }

    public synchronized void updateCourt(User actor, Court court, String courtName, String sportType,
            double hourlyRate) throws ClubException {
        requireAdmin(actor);
        if (court == null || courtName == null || courtName.trim().isEmpty()
                || sportType == null || sportType.trim().isEmpty() || hourlyRate <= 0) {
            throw new ClubException("Valid court details and positive hourly rate are required.");
        }
        court.updateDetails(courtName.trim(), sportType.trim(), hourlyRate);
    }

    public synchronized void setCourtMaintenance(User actor, Court court, boolean underMaintenance)
            throws ClubException {
        requireAdmin(actor);
        if (court == null) {
            throw new ClubException("Please select a court.");
        }
        if (underMaintenance) {
            LocalDate today = LocalDate.now();
            for (Booking b : bookings) {
                if (b.getCourt().getCourtId() == court.getCourtId()
                        && b.getStatus() == Booking.Status.CONFIRMED
                        && !b.getBookingDate().isBefore(today)) {
                    throw new ClubException("Cannot set maintenance: court has upcoming confirmed booking #"
                            + b.getBookingId() + ".");
                }
            }
            for (TrainingSession s : sessions) {
                if (s.getCourt().getCourtId() == court.getCourtId()
                        && s.getStatus() == TrainingSession.Status.SCHEDULED
                        && !s.getSessionDate().isBefore(today)) {
                    throw new ClubException("Cannot set maintenance: court has upcoming training session #"
                            + s.getSessionId() + ".");
                }
            }
            court.setUnderMaintenance(true);
        } else {
            court.setUnderMaintenance(false);
            syncCourtStatus(court);
        }
    }

    public synchronized void assignCoachDepartment(User actor, Coach coach, String department)
            throws ClubException {
        requireAdmin(actor);
        if (coach == null || department == null || department.trim().isEmpty()) {
            throw new ClubException("Coach and department/specialization are required.");
        }
        coach.setSpecialization(department.trim());
    }

    public synchronized MembershipPlan createPlan(User actor, String planName, int durationMonths, double price)
            throws ClubException {
        requireAdmin(actor);
        if (planName == null || planName.trim().isEmpty() || durationMonths <= 0 || price <= 0) {
            throw new ClubException("Valid plan name, duration, and price are required.");
        }
        MembershipPlan plan = new MembershipPlan(nextPlanId++, planName.trim(), durationMonths, price);
        plans.add(plan);
        return plan;
    }

    public synchronized void updatePlan(User actor, MembershipPlan plan, String planName,
            int durationMonths, double price, boolean active) throws ClubException {
        requireAdmin(actor);
        if (plan == null || planName == null || planName.trim().isEmpty()
                || durationMonths <= 0 || price <= 0) {
            throw new ClubException("Valid plan details are required.");
        }
        plan.updatePlan(planName.trim(), durationMonths, price, active);
    }

    public synchronized Equipment addEquipment(User actor, String itemName, int totalQuantity, double rentalFee)
            throws ClubException {
        requireAdmin(actor);
        if (itemName == null || itemName.trim().isEmpty() || totalQuantity <= 0 || rentalFee < 0) {
            throw new ClubException("Valid equipment name, quantity, and rental fee are required.");
        }
        Equipment eq = new Equipment(nextEquipmentId++, itemName.trim(), totalQuantity, rentalFee);
        equipmentList.add(eq);
        return eq;
    }

    // ==================== Queries & Reports ====================

    public double getTotalRevenue() {
        double total = 0;
        for (Payment p : payments) {
            if (p.getStatus() == Payment.Status.PAID) {
                total += p.getAmount();
            }
        }
        return Math.round(total * 100.0) / 100.0;
    }

    public List<Booking> getBookingsForMember(Member member) {
        List<Booking> result = new ArrayList<Booking>();
        for (Booking b : bookings) {
            if (b.getMember().equals(member)) {
                result.add(b);
            }
        }
        return result;
    }

    public List<TrainingSession> getSessionsForCoach(Coach coach) {
        List<TrainingSession> result = new ArrayList<TrainingSession>();
        for (TrainingSession s : sessions) {
            if (s.getCoach().equals(coach)) {
                result.add(s);
            }
        }
        return result;
    }

    public List<TrainingSession> getSessionsForMember(Member member) {
        List<TrainingSession> result = new ArrayList<TrainingSession>();
        for (TrainingSession s : sessions) {
            if (s.getEnrolledMembers().contains(member)) {
                result.add(s);
            }
        }
        return result;
    }

    public List<Payment> getPaymentsForMember(Member member) {
        List<Payment> result = new ArrayList<Payment>();
        for (Payment p : payments) {
            if (p.getMember().equals(member)) {
                result.add(p);
            }
        }
        return result;
    }

    public List<Coach> getAllCoaches() {
        List<Coach> result = new ArrayList<Coach>();
        for (User u : users) {
            if (u instanceof Coach) {
                result.add((Coach) u);
            }
        }
        return result;
    }

    public List<Member> getAllMembers() {
        List<Member> result = new ArrayList<Member>();
        for (User u : users) {
            if (u instanceof Member) {
                result.add((Member) u);
            }
        }
        return result;
    }

    public SportsClub getClub() {
        return club;
    }

    public List<User> getAllUsers() {
        return Collections.unmodifiableList(users);
    }

    public List<Court> getAllCourts() {
        return club.getCourts();
    }

    public List<MembershipPlan> getAllPlans() {
        return Collections.unmodifiableList(plans);
    }

    public List<Equipment> getAllEquipment() {
        return Collections.unmodifiableList(equipmentList);
    }

    public List<Booking> getAllBookings() {
        return Collections.unmodifiableList(bookings);
    }

    public List<TrainingSession> getAllSessions() {
        return Collections.unmodifiableList(sessions);
    }

    public List<Subscription> getAllSubscriptions() {
        return Collections.unmodifiableList(subscriptions);
    }

    public List<Payment> getAllPayments() {
        return Collections.unmodifiableList(payments);
    }
}