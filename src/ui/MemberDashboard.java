package ui;

import model.Booking;
import model.Court;
import model.Equipment;
import model.EquipmentRental;
import model.Member;
import model.MembershipPlan;
import model.Payment;
import model.Subscription;
import model.TrainingSession;
import service.ClubException;
import service.ClubSystem;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MemberDashboard extends JFrame {
    private static final String[] SPORTS = {"ALL", "Football", "Tennis", "Squash", "Swimming"};
    private static final String[] PAYMENT_METHODS = {"Credit Card", "Debit Card", "Mobile Wallet"};

    private final Member member;
    private final ClubSystem system;

    private JLabel headerSummaryLabel;

    // Tab 1: Book Court
    private JComboBox<String> sportFilterCombo;
    private JTextField dateField;
    private JTextField startField;
    private JTextField endField;
    private DefaultTableModel availableCourtsModel;
    private JTable availableCourtsTable;
    private List<Court> displayedCourts = new ArrayList<Court>();
    private JComboBox<Object> equipmentCombo;
    private JSpinner qtySpinner;
    private JComboBox<String> bookingPayMethodCombo;
    private JCheckBox bookingDeclineBox;

    // Tab 2: My Bookings
    private DefaultTableModel bookingsModel;
    private JTable bookingsTable;
    private List<Booking> displayedBookings = new ArrayList<Booking>();

    // Tab 3: Training Sessions
    private DefaultTableModel sessionsModel;
    private JTable sessionsTable;
    private List<TrainingSession> displayedSessions = new ArrayList<TrainingSession>();

    // Tab 4: Subscription
    private JLabel currentSubLabel;
    private DefaultTableModel plansModel;
    private JTable plansTable;
    private List<MembershipPlan> displayedPlans = new ArrayList<MembershipPlan>();
    private JComboBox<String> subPayMethodCombo;
    private JCheckBox subDeclineBox;

    // Tab 5: Payments & Profile
    private JTextField profNameField;
    private JTextField profEmailField;
    private JTextField profPhoneField;
    private DefaultTableModel paymentsModel;
    private JTable paymentsTable;
    private List<Payment> displayedPayments = new ArrayList<Payment>();

    public MemberDashboard(Member member) {
        this.member = member;
        this.system = ClubSystem.getInstance();

        setTitle("Member Dashboard - " + member.getFullName());
        setSize(960, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout(10, 5));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 14, 6, 14));
        headerSummaryLabel = new JLabel(member.getUserSummary());
        headerSummaryLabel.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel topButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton refreshBtn = new JButton("Refresh");
        JButton logoutBtn = new JButton("Logout");
        refreshBtn.addActionListener(e -> refreshAll());
        logoutBtn.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });
        topButtons.add(refreshBtn);
        topButtons.add(logoutBtn);

        topBar.add(headerSummaryLabel, BorderLayout.CENTER);
        topBar.add(topButtons, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Book Court", buildBookCourtTab());
        tabs.addTab("My Bookings", buildMyBookingsTab());
        tabs.addTab("Training Sessions", buildSessionsTab());
        tabs.addTab("My Subscription", buildSubscriptionTab());
        tabs.addTab("Payments & Profile", buildProfileAndPaymentsTab());
        add(tabs, BorderLayout.CENTER);

        refreshAll();
        setVisible(true);
    }

    private JPanel buildBookCourtTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Filter bar
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        sportFilterCombo = new JComboBox<String>(SPORTS);
        dateField = new JTextField(LocalDate.now().plusDays(1).toString(), 9);
        startField = new JTextField("14:00", 5);
        endField = new JTextField("16:00", 5);
        JButton searchBtn = new JButton("Search Available Courts");
        searchBtn.addActionListener(e -> searchAvailableCourts());

        filterPanel.add(new JLabel("Sport:"));
        filterPanel.add(sportFilterCombo);
        filterPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        filterPanel.add(dateField);
        filterPanel.add(new JLabel("Start:"));
        filterPanel.add(startField);
        filterPanel.add(new JLabel("End:"));
        filterPanel.add(endField);
        filterPanel.add(searchBtn);
        panel.add(filterPanel, BorderLayout.NORTH);

        // Courts table
        availableCourtsModel = createReadOnlyModel(
                new String[]{"ID", "Court Name", "Sport", "Rate (EGP/hr)", "Status"});
        availableCourtsTable = new JTable(availableCourtsModel);
        availableCourtsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(availableCourtsTable), BorderLayout.CENTER);

        // Booking controls
        JPanel bookingBar = new JPanel(new GridLayout(2, 1, 5, 5));
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        equipmentCombo = new JComboBox<Object>();
        qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        bookingPayMethodCombo = new JComboBox<String>(PAYMENT_METHODS);

        row1.add(new JLabel("Optional Equipment:"));
        row1.add(equipmentCombo);
        row1.add(new JLabel("Qty:"));
        row1.add(qtySpinner);
        row1.add(new JLabel("Payment:"));
        row1.add(bookingPayMethodCombo);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bookingDeclineBox = new JCheckBox("Simulate Payment Gateway Decline");
        JButton bookBtn = new JButton("Book Selected Court");
        bookBtn.addActionListener(e -> handleBookCourt());
        row2.add(bookingDeclineBox);
        row2.add(bookBtn);

        bookingBar.add(row1);
        bookingBar.add(row2);
        panel.add(bookingBar, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildMyBookingsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        bookingsModel = createReadOnlyModel(
                new String[]{"ID", "Court", "Date", "Time", "Equipment", "Total (EGP)", "Status"});
        bookingsTable = new JTable(bookingsModel);
        bookingsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(bookingsTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton rescheduleBtn = new JButton("Reschedule Selected");
        JButton cancelBtn = new JButton("Cancel Selected");
        JButton receiptBtn = new JButton("View Receipt");

        rescheduleBtn.addActionListener(e -> handleRescheduleBooking());
        cancelBtn.addActionListener(e -> handleCancelBooking());
        receiptBtn.addActionListener(e -> handleViewBookingReceipt());

        actions.add(rescheduleBtn);
        actions.add(cancelBtn);
        actions.add(receiptBtn);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildSessionsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        sessionsModel = createReadOnlyModel(
                new String[]{"ID", "Title", "Sport", "Coach", "Court", "Date", "Time", "Seats Left", "Status", "Enrolled"});
        sessionsTable = new JTable(sessionsModel);
        sessionsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(sessionsTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton enrollBtn = new JButton("Enroll in Selected Session");
        enrollBtn.addActionListener(e -> handleEnrollSession());
        actions.add(enrollBtn);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildSubscriptionTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        currentSubLabel = new JLabel("Current Subscription: None");
        currentSubLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        currentSubLabel.setBorder(BorderFactory.createEmptyBorder(4, 4, 8, 4));
        panel.add(currentSubLabel, BorderLayout.NORTH);

        plansModel = createReadOnlyModel(
                new String[]{"ID", "Plan Name", "Duration (Months)", "Price (EGP)", "Status"});
        plansTable = new JTable(plansModel);
        plansTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(plansTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(2, 1, 5, 5));
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        subPayMethodCombo = new JComboBox<String>(PAYMENT_METHODS);
        subDeclineBox = new JCheckBox("Simulate Payment Gateway Decline");
        row1.add(new JLabel("Payment Method:"));
        row1.add(subPayMethodCombo);
        row1.add(subDeclineBox);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton subscribeBtn = new JButton("Subscribe to Selected Plan");
        JButton renewBtn = new JButton("Renew Current Plan");
        JButton cancelSubBtn = new JButton("Cancel Subscription");

        subscribeBtn.addActionListener(e -> handleSubscribePlan());
        renewBtn.addActionListener(e -> handleRenewSubscription());
        cancelSubBtn.addActionListener(e -> handleCancelSubscription());

        row2.add(subscribeBtn);
        row2.add(renewBtn);
        row2.add(cancelSubBtn);

        bottom.add(row1);
        bottom.add(row2);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildProfileAndPaymentsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Profile Form
        JPanel profilePanel = new JPanel(new GridLayout(4, 2, 8, 8));
        profilePanel.setBorder(BorderFactory.createTitledBorder("Account Profile"));
        profNameField = new JTextField(member.getFullName());
        profEmailField = new JTextField(member.getEmail());
        profPhoneField = new JTextField(member.getPhone());

        JButton saveProfileBtn = new JButton("Update Profile");
        JButton changePassBtn = new JButton("Change Password");
        saveProfileBtn.addActionListener(e -> handleUpdateProfile());
        changePassBtn.addActionListener(e -> handleChangePassword());

        profilePanel.add(new JLabel("Full Name:"));
        profilePanel.add(profNameField);
        profilePanel.add(new JLabel("Email:"));
        profilePanel.add(profEmailField);
        profilePanel.add(new JLabel("Phone:"));
        profilePanel.add(profPhoneField);
        profilePanel.add(saveProfileBtn);
        profilePanel.add(changePassBtn);
        panel.add(profilePanel, BorderLayout.NORTH);

        // Payments History
        JPanel payPanel = new JPanel(new BorderLayout(5, 5));
        payPanel.setBorder(BorderFactory.createTitledBorder("My Payment History"));
        paymentsModel = createReadOnlyModel(
                new String[]{"ID", "Txn ID", "Type", "Details", "Amount (EGP)", "Method", "Date", "Status"});
        paymentsTable = new JTable(paymentsModel);
        paymentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        payPanel.add(new JScrollPane(paymentsTable), BorderLayout.CENTER);

        JButton viewPayReceiptBtn = new JButton("View Selected Receipt");
        viewPayReceiptBtn.addActionListener(e -> {
            int row = paymentsTable.getSelectedRow();
            if (row < 0) {
                showInfo("Please select a payment first.");
                return;
            }
            showReceipt(displayedPayments.get(row));
        });
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnWrap.add(viewPayReceiptBtn);
        payPanel.add(btnWrap, BorderLayout.SOUTH);

        panel.add(payPanel, BorderLayout.CENTER);
        return panel;
    }

    // ==================== Actions ====================

    private void searchAvailableCourts() {
        try {
            String sport = (String) sportFilterCombo.getSelectedItem();
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            LocalTime start = LocalTime.parse(startField.getText().trim());
            LocalTime end = LocalTime.parse(endField.getText().trim());

            displayedCourts = system.getAvailableCourts(sport, date, start, end);
            availableCourtsModel.setRowCount(0);
            for (Court c : displayedCourts) {
                availableCourtsModel.addRow(new Object[]{
                        c.getCourtId(), c.getCourtName(), c.getSportType(), c.getHourlyRate(), c.getStatus()
                });
            }
        } catch (DateTimeParseException ex) {
            showError("Invalid date/time format. Use YYYY-MM-DD and HH:mm (e.g., 14:00).");
        } catch (ClubException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleBookCourt() {
        int row = availableCourtsTable.getSelectedRow();
        if (row < 0) {
            showInfo("Please select an available court from the table.");
            return;
        }
        Court selectedCourt = displayedCourts.get(row);
        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            LocalTime start = LocalTime.parse(startField.getText().trim());
            LocalTime end = LocalTime.parse(endField.getText().trim());
            String payMethod = (String) bookingPayMethodCombo.getSelectedItem();
            boolean approved = !bookingDeclineBox.isSelected();

            Map<Equipment, Integer> reqEquip = new LinkedHashMap<Equipment, Integer>();
            Object eqSel = equipmentCombo.getSelectedItem();
            if (eqSel instanceof Equipment) {
                reqEquip.put((Equipment) eqSel, (Integer) qtySpinner.getValue());
            }

            Booking booking;
            try {
                booking = system.bookCourt(member, selectedCourt, date, start, end,
                        reqEquip, payMethod, approved, false);
            } catch (ClubException ex) {
                // Use Case 1 - Alternative Process 4a: Equipment Out of Stock
                if (ex.getMessage() != null && ex.getMessage().startsWith("Equipment out of stock:")) {
                    int choice = JOptionPane.showConfirmDialog(this,
                            ex.getMessage() + "\nWould you like to proceed with the court booking alone?",
                            "Equipment Unavailable", JOptionPane.YES_NO_OPTION);
                    if (choice == JOptionPane.YES_OPTION) {
                        booking = system.bookCourt(member, selectedCourt, date, start, end,
                                reqEquip, payMethod, approved, true);
                    } else {
                        return;
                    }
                } else {
                    throw ex;
                }
            }

            refreshAll();
            showReceipt(booking.getPayment());
        } catch (DateTimeParseException ex) {
            showError("Invalid date/time format. Use YYYY-MM-DD and HH:mm.");
        } catch (ClubException ex) {
            refreshAll();
            showError(ex.getMessage());
        }
    }

    private void handleRescheduleBooking() {
        int row = bookingsTable.getSelectedRow();
        if (row < 0) {
            showInfo("Please select a booking to reschedule.");
            return;
        }
        Booking booking = displayedBookings.get(row);
        JTextField newDateField = new JTextField(booking.getBookingDate().toString());
        JTextField newStartField = new JTextField(booking.getStartTime().toString());
        JTextField newEndField = new JTextField(booking.getEndTime().toString());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("New Date (YYYY-MM-DD):"));
        form.add(newDateField);
        form.add(new JLabel("New Start (HH:mm):"));
        form.add(newStartField);
        form.add(new JLabel("New End (HH:mm):"));
        form.add(newEndField);

        int res = JOptionPane.showConfirmDialog(this, form,
                "Reschedule Booking #" + booking.getBookingId(), JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                system.rescheduleBooking(member, booking,
                        LocalDate.parse(newDateField.getText().trim()),
                        LocalTime.parse(newStartField.getText().trim()),
                        LocalTime.parse(newEndField.getText().trim()));
                refreshAll();
                showInfo("Booking #" + booking.getBookingId() + " rescheduled successfully.");
            } catch (DateTimeParseException ex) {
                showError("Invalid date or time format.");
            } catch (ClubException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void handleCancelBooking() {
        int row = bookingsTable.getSelectedRow();
        if (row < 0) {
            showInfo("Please select a booking to cancel.");
            return;
        }
        Booking booking = displayedBookings.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel Booking #" + booking.getBookingId() + " (" + booking.getCourt().getCourtName() + ")?",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                system.cancelBooking(member, booking);
                refreshAll();
                showInfo("Booking cancelled and court/equipment released.");
            } catch (ClubException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void handleViewBookingReceipt() {
        int row = bookingsTable.getSelectedRow();
        if (row < 0) {
            showInfo("Please select a booking first.");
            return;
        }
        Payment p = displayedBookings.get(row).getPayment();
        if (p == null) {
            showInfo("No payment record found for this booking.");
            return;
        }
        showReceipt(p);
    }

    private void handleEnrollSession() {
        int row = sessionsTable.getSelectedRow();
        if (row < 0) {
            showInfo("Please select a training session.");
            return;
        }
        TrainingSession session = displayedSessions.get(row);
        try {
            system.enrollInSession(member, session);
            refreshAll();
            showInfo("Successfully enrolled in: " + session.getTitle());
        } catch (ClubException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleSubscribePlan() {
        int row = plansTable.getSelectedRow();
        if (row < 0) {
            showInfo("Please select a membership plan.");
            return;
        }
        MembershipPlan plan = displayedPlans.get(row);
        String payMethod = (String) subPayMethodCombo.getSelectedItem();
        boolean approved = !subDeclineBox.isSelected();
        try {
            Subscription sub = system.subscribeMember(member, plan, payMethod, approved);
            refreshAll();
            showReceipt(sub.getPayment());
        } catch (ClubException ex) {
            refreshAll();
            showError(ex.getMessage());
        }
    }

    private void handleRenewSubscription() {
        Subscription current = member.getCurrentSubscription();
        if (current == null) {
            showInfo("You do not have an existing subscription to renew. Please select a plan and subscribe.");
            return;
        }
        String payMethod = (String) subPayMethodCombo.getSelectedItem();
        boolean approved = !subDeclineBox.isSelected();
        try {
            Payment payment = system.renewSubscription(member, current, payMethod, approved);
            refreshAll();
            showReceipt(payment);
        } catch (ClubException ex) {
            refreshAll();
            showError(ex.getMessage());
        }
    }

    private void handleCancelSubscription() {
        Subscription current = member.getCurrentSubscription();
        if (current == null) {
            showInfo("No active subscription found.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel your " + current.getPlanName() + " subscription?",
                "Cancel Membership", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                system.cancelSubscription(member, current);
                refreshAll();
                showInfo("Subscription cancelled. Auto-renewal disabled.");
            } catch (ClubException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void handleUpdateProfile() {
        try {
            system.updateUserProfile(member, profNameField.getText(), profEmailField.getText(), profPhoneField.getText());
            setTitle("Member Dashboard - " + member.getFullName());
            refreshAll();
            showInfo("Profile updated successfully.");
        } catch (ClubException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleChangePassword() {
        JPasswordField currField = new JPasswordField();
        JPasswordField newField = new JPasswordField();
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Current Password:"));
        form.add(currField);
        form.add(new JLabel("New Password:"));
        form.add(newField);

        int res = JOptionPane.showConfirmDialog(this, form, "Change Password", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                system.changeUserPassword(member,
                        new String(currField.getPassword()),
                        new String(newField.getPassword()));
                showInfo("Password updated (SHA-256 encrypted).");
            } catch (ClubException ex) {
                showError(ex.getMessage());
            }
        }
    }

    // ==================== Refresh Helpers ====================

    private void refreshAll() {
        headerSummaryLabel.setText(member.getUserSummary());

        // Equipment dropdown
        equipmentCombo.removeAllItems();
        equipmentCombo.addItem("None (Court Only)");
        for (Equipment eq : system.getAllEquipment()) {
            equipmentCombo.addItem(eq);
        }

        // Available courts search
        searchAvailableCourts();

        // My bookings
        displayedBookings = system.getBookingsForMember(member);
        bookingsModel.setRowCount(0);
        for (Booking b : displayedBookings) {
            StringBuilder eqText = new StringBuilder();
            for (EquipmentRental r : b.getRentedEquipment()) {
                if (eqText.length() > 0) eqText.append(", ");
                eqText.append(r.getEquipment().getItemName()).append(" x").append(r.getQuantity());
            }
            bookingsModel.addRow(new Object[]{
                    b.getBookingId(),
                    b.getCourt().getCourtName(),
                    b.getBookingDate(),
                    b.getStartTime() + " - " + b.getEndTime(),
                    eqText.length() == 0 ? "-" : eqText.toString(),
                    b.getTotalFee(),
                    b.getStatus()
            });
        }

        // Training sessions
        displayedSessions = new ArrayList<TrainingSession>(system.getAllSessions());
        sessionsModel.setRowCount(0);
        for (TrainingSession s : displayedSessions) {
            boolean enrolled = s.getEnrolledMembers().contains(member);
            sessionsModel.addRow(new Object[]{
                    s.getSessionId(),
                    s.getTitle(),
                    s.getSportType(),
                    s.getCoach().getFullName(),
                    s.getCourt().getCourtName(),
                    s.getSessionDate(),
                    s.getStartTime() + " - " + s.getEndTime(),
                    s.getRemainingSeats() + " / " + s.getMaxCapacity(),
                    s.getStatus(),
                    enrolled ? "YES" : "NO"
            });
        }

        // Subscription & Plans
        Subscription sub = member.getCurrentSubscription();
        if (sub == null) {
            currentSubLabel.setText("Current Subscription: NONE (Inactive - Subscribe below to book courts/sessions)");
        } else {
            currentSubLabel.setText("Current Subscription: " + sub.toString());
        }
        displayedPlans = new ArrayList<MembershipPlan>(system.getAllPlans());
        plansModel.setRowCount(0);
        for (MembershipPlan p : displayedPlans) {
            plansModel.addRow(new Object[]{
                    p.getPlanId(), p.getPlanName(), p.getDurationMonths(), p.getPrice(),
                    p.isActive() ? "ACTIVE" : "DISCONTINUED"
            });
        }

        // Payments
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        displayedPayments = system.getPaymentsForMember(member);
        paymentsModel.setRowCount(0);
        for (Payment p : displayedPayments) {
            paymentsModel.addRow(new Object[]{
                    p.getPaymentId(), p.getTransactionId(), p.getReferenceType(),
                    p.getReferenceDescription(), p.getAmount(), p.getPaymentMethod(),
                    p.getPaymentDate().format(fmt), p.getStatus()
            });
        }
    }

    private DefaultTableModel createReadOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void showReceipt(Payment payment) {
        JTextArea area = new JTextArea(payment.generateReceipt());
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(420, 240));
        JOptionPane.showMessageDialog(this, scroll, "Digital Payment Receipt", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}