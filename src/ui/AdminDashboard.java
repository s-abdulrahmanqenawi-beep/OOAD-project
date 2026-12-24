package ui;

import model.Admin;
import model.Booking;
import model.Coach;
import model.Court;
import model.Equipment;
import model.Member;
import model.MembershipPlan;
import model.Payment;
import model.User;
import service.ClubException;
import service.ClubSystem;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AdminDashboard extends JFrame {
    private final Admin admin;
    private final ClubSystem system;

    private JLabel headerSummaryLabel;
    private JLabel revenueLabel;

    // Tab 1: Courts
    private DefaultTableModel courtsModel;
    private JTable courtsTable;
    private List<Court> courtsList = new ArrayList<Court>();

    // Tab 2: Coaches & Plans
    private DefaultTableModel coachesModel;
    private JTable coachesTable;
    private List<Coach> coachesList = new ArrayList<Coach>();
    private DefaultTableModel plansModel;
    private JTable plansTable;
    private List<MembershipPlan> plansList = new ArrayList<MembershipPlan>();

    // Tab 3: Equipment
    private DefaultTableModel equipmentModel;
    private JTable equipmentTable;

    // Tab 4: Bookings
    private DefaultTableModel bookingsModel;
    private JTable bookingsTable;
    private List<Booking> bookingsList = new ArrayList<Booking>();

    // Tab 5: Users & Payments
    private DefaultTableModel usersModel;
    private JLabel totalMembersLabel;
    private DefaultTableModel paymentsModel;
    private JTable paymentsTable;
    private List<Payment> paymentsList = new ArrayList<Payment>();

    // Tab 6: Profile
    private JTextField profNameField;
    private JTextField profEmailField;
    private JTextField profPhoneField;

    public AdminDashboard(Admin admin) {
        this.admin = admin;
        this.system = ClubSystem.getInstance();

        setTitle("Admin Dashboard - " + admin.getFullName());
        setSize(980, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout(10, 5));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 14, 6, 14));
        headerSummaryLabel = new JLabel(admin.getUserSummary());
        headerSummaryLabel.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        revenueLabel = new JLabel("Total Revenue: 0.0 EGP");
        revenueLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        JButton refreshBtn = new JButton("Refresh");
        JButton logoutBtn = new JButton("Logout");
        refreshBtn.addActionListener(e -> refreshAll());
        logoutBtn.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });
        topRight.add(revenueLabel);
        topRight.add(refreshBtn);
        topRight.add(logoutBtn);

        topBar.add(headerSummaryLabel, BorderLayout.CENTER);
        topBar.add(topRight, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Courts & Facilities", buildCourtsTab());
        tabs.addTab("Coaches & Plans", buildCoachesAndPlansTab());
        tabs.addTab("Equipment", buildEquipmentTab());
        tabs.addTab("All Bookings", buildBookingsTab());
        tabs.addTab("Users & Payments", buildUsersAndPaymentsTab());
        tabs.addTab("My Profile", buildProfileTab());
        add(tabs, BorderLayout.CENTER);

        refreshAll();
        setVisible(true);
    }

    private JPanel buildCourtsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        courtsModel = createReadOnlyModel(
                new String[] { "ID", "Court Name", "Sport Type", "Hourly Rate (EGP)", "Status" });
        courtsTable = new JTable(courtsModel);
        courtsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(courtsTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton addBtn = new JButton("Add Court");
        JButton editBtn = new JButton("Edit Selected Court");
        JButton maintBtn = new JButton("Toggle Maintenance");

        addBtn.addActionListener(e -> handleAddOrEditCourt(null));
        editBtn.addActionListener(e -> {
            int row = courtsTable.getSelectedRow();
            if (row < 0) {
                showInfo("Please select a court.");
                return;
            }
            handleAddOrEditCourt(courtsList.get(row));
        });
        maintBtn.addActionListener(e -> handleToggleMaintenance());

        actions.add(addBtn);
        actions.add(editBtn);
        actions.add(maintBtn);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildCoachesAndPlansTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Coaches section
        JPanel coachPanel = new JPanel(new BorderLayout(5, 5));
        coachPanel.setBorder(BorderFactory.createTitledBorder("Coaches & Sports Departments"));
        coachesModel = createReadOnlyModel(
                new String[] { "ID", "Coach Name", "Department / Sport", "Experience (Yrs)", "Email", "Phone" });
        coachesTable = new JTable(coachesModel);
        coachesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        coachPanel.add(new JScrollPane(coachesTable), BorderLayout.CENTER);

        JPanel coachBtns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton assignDeptBtn = new JButton("Assign Department to Selected Coach");
        assignDeptBtn.addActionListener(e -> handleAssignCoachDepartment());
        coachBtns.add(assignDeptBtn);
        coachPanel.add(coachBtns, BorderLayout.SOUTH);

        // Plans section
        JPanel plansPanel = new JPanel(new BorderLayout(5, 5));
        plansPanel.setBorder(BorderFactory.createTitledBorder("Membership Plans & Pricing"));
        plansModel = createReadOnlyModel(
                new String[] { "ID", "Plan Name", "Duration (Months)", "Price (EGP)", "Status" });
        plansTable = new JTable(plansModel);
        plansTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        plansPanel.add(new JScrollPane(plansTable), BorderLayout.CENTER);

        JPanel planBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JButton addPlanBtn = new JButton("Add Plan");
        JButton editPlanBtn = new JButton("Configure Selected Plan");
        addPlanBtn.addActionListener(e -> handleAddOrEditPlan(null));
        editPlanBtn.addActionListener(e -> {
            int row = plansTable.getSelectedRow();
            if (row < 0) {
                showInfo("Please select a plan.");
                return;
            }
            handleAddOrEditPlan(plansList.get(row));
        });
        planBtns.add(addPlanBtn);
        planBtns.add(editPlanBtn);
        plansPanel.add(planBtns, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, coachPanel, plansPanel);
        split.setResizeWeight(0.45);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildEquipmentTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        equipmentModel = createReadOnlyModel(
                new String[] { "ID", "Item Name", "Available Qty", "Total Qty", "Rental Fee (EGP)" });
        equipmentTable = new JTable(equipmentModel);
        equipmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(equipmentTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addEqBtn = new JButton("Add Equipment");
        addEqBtn.addActionListener(e -> handleAddEquipment());
        actions.add(addEqBtn);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildBookingsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        bookingsModel = createReadOnlyModel(
                new String[] { "ID", "Member", "Court", "Date", "Time", "Total Fee (EGP)", "Status" });
        bookingsTable = new JTable(bookingsModel);
        bookingsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(bookingsTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton completeBtn = new JButton("Mark Completed");
        JButton cancelBtn = new JButton("Cancel Booking");
        JButton receiptBtn = new JButton("View Receipt");

        completeBtn.addActionListener(e -> handleCompleteBooking());
        cancelBtn.addActionListener(e -> handleCancelBooking());
        receiptBtn.addActionListener(e -> {
            int row = bookingsTable.getSelectedRow();
            if (row < 0) {
                showInfo("Please select a booking.");
                return;
            }
            Payment p = bookingsList.get(row).getPayment();
            if (p != null) {
                showReceipt(p);
            } else {
                showInfo("No payment associated with this booking.");
            }
        });

        actions.add(completeBtn);
        actions.add(cancelBtn);
        actions.add(receiptBtn);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildUsersAndPaymentsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Users
        JPanel usersPanel = new JPanel(new BorderLayout(5, 5));
        usersPanel.setBorder(BorderFactory.createTitledBorder("Registered Users (Polymorphic Summaries)"));
        totalMembersLabel = new JLabel("Total Members: 0");
        usersPanel.add(totalMembersLabel, BorderLayout.NORTH);

        usersModel = createReadOnlyModel(new String[] { "ID", "Role", "Summary" });
        JTable usersTable = new JTable(usersModel);
        usersTable.getColumnModel().getColumn(0).setMaxWidth(60);
        usersTable.getColumnModel().getColumn(1).setMaxWidth(90);
        usersPanel.add(new JScrollPane(usersTable), BorderLayout.CENTER);

        // Payments
        JPanel paymentsPanel = new JPanel(new BorderLayout(5, 5));
        paymentsPanel.setBorder(BorderFactory.createTitledBorder("All Club Payments"));
        paymentsModel = createReadOnlyModel(
                new String[] { "ID", "Txn ID", "Member", "Type", "Details", "Amount (EGP)", "Method", "Date",
                        "Status" });
        paymentsTable = new JTable(paymentsModel);
        paymentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        paymentsPanel.add(new JScrollPane(paymentsTable), BorderLayout.CENTER);

        JPanel payBtns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton receiptBtn = new JButton("View Payment Receipt");
        receiptBtn.addActionListener(e -> {
            int row = paymentsTable.getSelectedRow();
            if (row < 0) {
                showInfo("Please select a payment.");
                return;
            }
            showReceipt(paymentsList.get(row));
        });
        payBtns.add(receiptBtn);
        paymentsPanel.add(payBtns, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, usersPanel, paymentsPanel);
        split.setResizeWeight(0.45);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildProfileTab() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel profilePanel = new JPanel(new GridLayout(4, 2, 10, 10));
        profilePanel.setBorder(BorderFactory.createTitledBorder("Admin Profile"));
        profNameField = new JTextField(admin.getFullName());
        profEmailField = new JTextField(admin.getEmail());
        profPhoneField = new JTextField(admin.getPhone());

        JButton updateBtn = new JButton("Update Profile");
        JButton passBtn = new JButton("Change Password");
        updateBtn.addActionListener(e -> {
            try {
                system.updateUserProfile(admin, profNameField.getText(), profEmailField.getText(),
                        profPhoneField.getText());
                setTitle("Admin Dashboard - " + admin.getFullName());
                refreshAll();
                showInfo("Profile updated successfully.");
            } catch (ClubException ex) {
                showError(ex.getMessage());
            }
        });
        passBtn.addActionListener(e -> handleChangePassword());

        profilePanel.add(new JLabel("Full Name:"));
        profilePanel.add(profNameField);
        profilePanel.add(new JLabel("Email:"));
        profilePanel.add(profEmailField);
        profilePanel.add(new JLabel("Phone:"));
        profilePanel.add(profPhoneField);
        profilePanel.add(updateBtn);
        profilePanel.add(passBtn);

        wrapper.add(profilePanel, BorderLayout.NORTH);
        return wrapper;
    }

    // ==================== Actions ====================

    private void handleAddOrEditCourt(Court existing) {
        JTextField nameField = new JTextField(existing == null ? "" : existing.getCourtName());
        JTextField sportField = new JTextField(existing == null ? "" : existing.getSportType());
        JTextField rateField = new JTextField(existing == null ? "200.0" : String.valueOf(existing.getHourlyRate()));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Court Name:"));
        form.add(nameField);
        form.add(new JLabel("Sport Type:"));
        form.add(sportField);
        form.add(new JLabel("Hourly Rate (EGP):"));
        form.add(rateField);

        int res = JOptionPane.showConfirmDialog(this, form,
                existing == null ? "Add New Court" : "Edit Court #" + existing.getCourtId(),
                JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                double rate = Double.parseDouble(rateField.getText().trim());
                if (existing == null) {
                    system.addCourt(admin, nameField.getText(), sportField.getText(), rate);
                    showInfo("Court added successfully.");
                } else {
                    system.updateCourt(admin, existing, nameField.getText(), sportField.getText(), rate);
                    showInfo("Court updated successfully.");
                }
                refreshAll();
            } catch (NumberFormatException ex) {
                showError("Hourly rate must be a valid number.");
            } catch (ClubException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void handleToggleMaintenance() {
        int row = courtsTable.getSelectedRow();
        if (row < 0) {
            showInfo("Please select a court.");
            return;
        }
        Court court = courtsList.get(row);
        try {
            boolean newState = !court.isUnderMaintenance();
            system.setCourtMaintenance(admin, court, newState);
            refreshAll();
            showInfo("Court '" + court.getCourtName() + "' status updated to: " + court.getStatus());
        } catch (ClubException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleAssignCoachDepartment() {
        int row = coachesTable.getSelectedRow();
        if (row < 0) {
            showInfo("Please select a coach.");
            return;
        }
        Coach coach = coachesList.get(row);
        String newDept = JOptionPane.showInputDialog(this,
                "Enter sports department for " + coach.getFullName() + ":", coach.getSpecialization());
        if (newDept != null) {
            try {
                system.assignCoachDepartment(admin, coach, newDept);
                refreshAll();
                showInfo("Coach assigned to department: " + coach.getSpecialization());
            } catch (ClubException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void handleAddOrEditPlan(MembershipPlan existing) {
        JTextField nameField = new JTextField(existing == null ? "" : existing.getPlanName());
        JTextField durField = new JTextField(existing == null ? "1" : String.valueOf(existing.getDurationMonths()));
        JTextField priceField = new JTextField(existing == null ? "500.0" : String.valueOf(existing.getPrice()));
        JCheckBox activeBox = new JCheckBox("Plan Active", existing == null || existing.isActive());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Plan Name:"));
        form.add(nameField);
        form.add(new JLabel("Duration (Months):"));
        form.add(durField);
        form.add(new JLabel("Price (EGP):"));
        form.add(priceField);
        if (existing != null) {
            form.add(new JLabel("Status:"));
            form.add(activeBox);
        }

        int res = JOptionPane.showConfirmDialog(this, form,
                existing == null ? "Add Membership Plan" : "Configure Plan #" + existing.getPlanId(),
                JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                int months = Integer.parseInt(durField.getText().trim());
                double price = Double.parseDouble(priceField.getText().trim());
                if (existing == null) {
                    system.createPlan(admin, nameField.getText(), months, price);
                    showInfo("Membership plan created.");
                } else {
                    system.updatePlan(admin, existing, nameField.getText(), months, price, activeBox.isSelected());
                    showInfo("Membership plan updated.");
                }
                refreshAll();
            } catch (NumberFormatException ex) {
                showError("Duration and price must be valid numbers.");
            } catch (ClubException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void handleAddEquipment() {
        JTextField nameField = new JTextField();
        JTextField qtyField = new JTextField("5");
        JTextField feeField = new JTextField("40.0");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Item Name:"));
        form.add(nameField);
        form.add(new JLabel("Total Quantity:"));
        form.add(qtyField);
        form.add(new JLabel("Rental Fee (EGP):"));
        form.add(feeField);

        int res = JOptionPane.showConfirmDialog(this, form, "Add Sports Equipment", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                int qty = Integer.parseInt(qtyField.getText().trim());
                double fee = Double.parseDouble(feeField.getText().trim());
                system.addEquipment(admin, nameField.getText(), qty, fee);
                refreshAll();
                showInfo("Equipment added to inventory.");
            } catch (NumberFormatException ex) {
                showError("Quantity and rental fee must be valid numbers.");
            } catch (ClubException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void handleCompleteBooking() {
        int row = bookingsTable.getSelectedRow();
        if (row < 0) {
            showInfo("Please select a booking.");
            return;
        }
        try {
            system.completeBooking(admin, bookingsList.get(row));
            refreshAll();
            showInfo("Booking marked completed and equipment returned.");
        } catch (ClubException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleCancelBooking() {
        int row = bookingsTable.getSelectedRow();
        if (row < 0) {
            showInfo("Please select a booking.");
            return;
        }
        try {
            system.cancelBooking(admin, bookingsList.get(row));
            refreshAll();
            showInfo("Booking cancelled.");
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
                system.changeUserPassword(admin,
                        new String(currField.getPassword()),
                        new String(newField.getPassword()));
                showInfo("Password updated.");
            } catch (ClubException ex) {
                showError(ex.getMessage());
            }
        }
    }

    // ==================== Refresh Helpers ====================

    private void refreshAll() {
        headerSummaryLabel.setText(admin.getUserSummary());
        revenueLabel.setText("Total Revenue: " + system.getTotalRevenue() + " EGP");

        // Courts
        courtsList = new ArrayList<Court>(system.getAllCourts());
        courtsModel.setRowCount(0);
        for (Court c : courtsList) {
            courtsModel.addRow(new Object[] {
                    c.getCourtId(), c.getCourtName(), c.getSportType(), c.getHourlyRate(), c.getStatus()
            });
        }

        // Coaches
        coachesList = system.getAllCoaches();
        coachesModel.setRowCount(0);
        for (Coach c : coachesList) {
            coachesModel.addRow(new Object[] {
                    c.getUserId(), c.getFullName(), c.getSpecialization(),
                    c.getExperienceYears(), c.getEmail(), c.getPhone()
            });
        }

        // Plans
        plansList = new ArrayList<MembershipPlan>(system.getAllPlans());
        plansModel.setRowCount(0);
        for (MembershipPlan p : plansList) {
            plansModel.addRow(new Object[] {
                    p.getPlanId(), p.getPlanName(), p.getDurationMonths(), p.getPrice(),
                    p.isActive() ? "ACTIVE" : "DISCONTINUED"
            });
        }

        // Equipment
        equipmentModel.setRowCount(0);
        for (Equipment eq : system.getAllEquipment()) {
            equipmentModel.addRow(new Object[] {
                    eq.getEquipmentId(), eq.getItemName(), eq.getAvailableQuantity(),
                    eq.getTotalQuantity(), eq.getRentalFee()
            });
        }

        // Bookings
        bookingsList = new ArrayList<Booking>(system.getAllBookings());
        bookingsModel.setRowCount(0);
        for (Booking b : bookingsList) {
            bookingsModel.addRow(new Object[] {
                    b.getBookingId(), b.getMember().getFullName(), b.getCourt().getCourtName(),
                    b.getBookingDate(), b.getStartTime() + " - " + b.getEndTime(),
                    b.getTotalFee(), b.getStatus()
            });
        }

        // Users
        totalMembersLabel.setText("Total Registered Members (static counter): " + Member.getTotalMembers());
        usersModel.setRowCount(0);
        for (User u : system.getAllUsers()) {
            usersModel.addRow(new Object[] { u.getUserId(), u.getRole(), u.getUserSummary() });
        }

        // Payments
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        paymentsList = new ArrayList<Payment>(system.getAllPayments());
        paymentsModel.setRowCount(0);
        for (Payment p : paymentsList) {
            paymentsModel.addRow(new Object[] {
                    p.getPaymentId(), p.getTransactionId(), p.getMember().getFullName(),
                    p.getReferenceType(), p.getReferenceDescription(), p.getAmount(),
                    p.getPaymentMethod(), p.getPaymentDate().format(fmt), p.getStatus()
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