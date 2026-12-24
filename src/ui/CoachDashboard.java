package ui;

import model.Coach;
import model.Court;
import model.Member;
import model.TrainingSession;
import service.ClubException;
import service.ClubSystem;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class CoachDashboard extends JFrame {
    private final Coach coach;
    private final ClubSystem system;

    private JLabel headerSummaryLabel;

    // Tab 1: Sessions
    private DefaultTableModel sessionsModel;
    private JTable sessionsTable;
    private List<TrainingSession> coachSessions = new ArrayList<TrainingSession>();

    // Tab 2: Attendance
    private JComboBox<TrainingSession> attendanceSessionCombo;
    private JLabel attendanceStatsLabel;
    private DefaultTableModel attendanceModel;
    private JTable attendanceTable;
    private List<Member> rosterMembers = new ArrayList<Member>();
    private boolean updatingCombo = false;

    // Tab 3: Profile
    private JTextField profNameField;
    private JTextField profEmailField;
    private JTextField profPhoneField;

    public CoachDashboard(Coach coach) {
        this.coach = coach;
        this.system = ClubSystem.getInstance();

        setTitle("Coach Dashboard - " + coach.getFullName());
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout(10, 5));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 14, 6, 14));
        headerSummaryLabel = new JLabel(coach.getUserSummary());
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
        tabs.addTab("Manage Training Sessions", buildSessionsTab());
        tabs.addTab("Track Session Attendance", buildAttendanceTab());
        tabs.addTab("My Profile", buildProfileTab());
        add(tabs, BorderLayout.CENTER);

        refreshAll();
        setVisible(true);
    }

    private JPanel buildSessionsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        sessionsModel = createReadOnlyModel(
                new String[] { "ID", "Title", "Sport", "Court", "Date", "Time", "Enrolled / Max", "Status" });
        sessionsTable = new JTable(sessionsModel);
        sessionsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(sessionsTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton createBtn = new JButton("Create Session");
        JButton editBtn = new JButton("Update Selected");
        JButton completeBtn = new JButton("Mark Completed");
        JButton cancelBtn = new JButton("Cancel Session");

        createBtn.addActionListener(e -> handleCreateOrEditSession(null));
        editBtn.addActionListener(e -> {
            int row = sessionsTable.getSelectedRow();
            if (row < 0) {
                showInfo("Please select a session to update.");
                return;
            }
            handleCreateOrEditSession(coachSessions.get(row));
        });
        completeBtn.addActionListener(e -> handleCompleteSession());
        cancelBtn.addActionListener(e -> handleCancelSession());

        actions.add(createBtn);
        actions.add(editBtn);
        actions.add(completeBtn);
        actions.add(cancelBtn);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildAttendanceTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new BorderLayout(8, 5));
        attendanceSessionCombo = new JComboBox<TrainingSession>();
        attendanceSessionCombo.addActionListener(e -> {
            if (!updatingCombo) {
                refreshAttendanceTable();
            }
        });
        attendanceStatsLabel = new JLabel("Present: 0 / 0");
        attendanceStatsLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        top.add(new JLabel("Select Session:"), BorderLayout.WEST);
        top.add(attendanceSessionCombo, BorderLayout.CENTER);
        top.add(attendanceStatsLabel, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        attendanceModel = createReadOnlyModel(
                new String[] { "User ID", "Member Name", "Membership #", "Email", "Attendance" });
        attendanceTable = new JTable(attendanceModel);
        attendanceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(attendanceTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton presentBtn = new JButton("Mark Present");
        JButton absentBtn = new JButton("Mark Absent");
        presentBtn.addActionListener(e -> handleRecordAttendance(true));
        absentBtn.addActionListener(e -> handleRecordAttendance(false));
        actions.add(presentBtn);
        actions.add(absentBtn);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildProfileTab() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel profilePanel = new JPanel(new GridLayout(4, 2, 10, 10));
        profilePanel.setBorder(BorderFactory.createTitledBorder("Coach Profile"));
        profNameField = new JTextField(coach.getFullName());
        profEmailField = new JTextField(coach.getEmail());
        profPhoneField = new JTextField(coach.getPhone());

        JButton updateBtn = new JButton("Update Profile");
        JButton passBtn = new JButton("Change Password");
        updateBtn.addActionListener(e -> {
            try {
                system.updateUserProfile(coach, profNameField.getText(), profEmailField.getText(),
                        profPhoneField.getText());
                setTitle("Coach Dashboard - " + coach.getFullName());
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

    private void handleCreateOrEditSession(TrainingSession existing) {
        JTextField titleField = new JTextField(existing == null ? "" : existing.getTitle());
        JTextField sportField = new JTextField(existing == null ? coach.getSpecialization() : existing.getSportType());
        JComboBox<Court> courtCombo = new JComboBox<Court>();
        for (Court c : system.getAllCourts()) {
            courtCombo.addItem(c);
        }
        if (existing != null) {
            courtCombo.setSelectedItem(existing.getCourt());
        }
        JTextField dateField = new JTextField(
                existing == null ? LocalDate.now().plusDays(1).toString() : existing.getSessionDate().toString());
        JTextField startField = new JTextField(
                existing == null ? "16:00" : existing.getStartTime().toString());
        JTextField endField = new JTextField(
                existing == null ? "17:30" : existing.getEndTime().toString());
        JTextField capField = new JTextField(
                existing == null ? "10" : String.valueOf(existing.getMaxCapacity()));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Session Title:"));
        form.add(titleField);
        form.add(new JLabel("Sport Type:"));
        form.add(sportField);
        form.add(new JLabel("Court:"));
        form.add(courtCombo);
        form.add(new JLabel("Date (YYYY-MM-DD):"));
        form.add(dateField);
        form.add(new JLabel("Start Time (HH:mm):"));
        form.add(startField);
        form.add(new JLabel("End Time (HH:mm):"));
        form.add(endField);
        form.add(new JLabel("Max Capacity:"));
        form.add(capField);

        String dialogTitle = existing == null ? "Create New Training Session"
                : "Update Session #" + existing.getSessionId();
        int res = JOptionPane.showConfirmDialog(this, form, dialogTitle, JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                LocalDate date = LocalDate.parse(dateField.getText().trim());
                LocalTime start = LocalTime.parse(startField.getText().trim());
                LocalTime end = LocalTime.parse(endField.getText().trim());
                int maxCap = Integer.parseInt(capField.getText().trim());
                Court selectedCourt = (Court) courtCombo.getSelectedItem();

                if (existing == null) {
                    system.createSession(coach, titleField.getText(), sportField.getText(),
                            selectedCourt, date, start, end, maxCap);
                    showInfo("Training session created and court reserved.");
                } else {
                    system.updateSession(coach, existing, titleField.getText(), sportField.getText(),
                            selectedCourt, date, start, end, maxCap);
                    showInfo("Training session updated.");
                }
                refreshAll();
            } catch (DateTimeParseException ex) {
                showError("Invalid date or time format. Use YYYY-MM-DD and HH:mm.");
            } catch (NumberFormatException ex) {
                showError("Max capacity must be a valid integer.");
            } catch (ClubException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void handleCompleteSession() {
        int row = sessionsTable.getSelectedRow();
        if (row < 0) {
            showInfo("Please select a session.");
            return;
        }
        try {
            system.completeSession(coach, coachSessions.get(row));
            refreshAll();
            showInfo("Session marked as completed.");
        } catch (ClubException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleCancelSession() {
        int row = sessionsTable.getSelectedRow();
        if (row < 0) {
            showInfo("Please select a session to cancel.");
            return;
        }
        TrainingSession session = coachSessions.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel session '" + session.getTitle() + "' and release the court?",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                system.cancelSession(coach, session);
                refreshAll();
                showInfo("Session cancelled and court released.");
            } catch (ClubException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void handleRecordAttendance(boolean present) {
        TrainingSession session = (TrainingSession) attendanceSessionCombo.getSelectedItem();
        if (session == null) {
            showInfo("No session selected.");
            return;
        }
        int row = attendanceTable.getSelectedRow();
        if (row < 0) {
            showInfo("Please select a member from the roster.");
            return;
        }
        Member member = rosterMembers.get(row);
        try {
            system.recordAttendance(coach, session, member, present);
            refreshAttendanceTable();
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
                system.changeUserPassword(coach,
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
        headerSummaryLabel.setText(coach.getUserSummary());
        coachSessions = system.getSessionsForCoach(coach);

        sessionsModel.setRowCount(0);
        for (TrainingSession s : coachSessions) {
            sessionsModel.addRow(new Object[] {
                    s.getSessionId(), s.getTitle(), s.getSportType(),
                    s.getCourt().getCourtName(), s.getSessionDate(),
                    s.getStartTime() + " - " + s.getEndTime(),
                    s.getEnrolledMembers().size() + " / " + s.getMaxCapacity(),
                    s.getStatus()
            });
        }

        TrainingSession previouslySelected = (TrainingSession) attendanceSessionCombo.getSelectedItem();
        updatingCombo = true;
        attendanceSessionCombo.removeAllItems();
        for (TrainingSession s : coachSessions) {
            attendanceSessionCombo.addItem(s);
        }
        if (previouslySelected != null && coachSessions.contains(previouslySelected)) {
            attendanceSessionCombo.setSelectedItem(previouslySelected);
        }
        updatingCombo = false;
        refreshAttendanceTable();
    }

    private void refreshAttendanceTable() {
        attendanceModel.setRowCount(0);
        rosterMembers = new ArrayList<Member>();
        TrainingSession selected = (TrainingSession) attendanceSessionCombo.getSelectedItem();
        if (selected == null) {
            attendanceStatsLabel.setText("Present: 0 / 0");
            return;
        }
        rosterMembers.addAll(selected.getEnrolledMembers());
        for (Member m : rosterMembers) {
            boolean present = selected.isMemberPresent(m.getUserId());
            attendanceModel.addRow(new Object[] {
                    m.getUserId(), m.getFullName(), m.getMembershipNumber(), m.getEmail(),
                    present ? "PRESENT" : "ABSENT"
            });
        }
        attendanceStatsLabel.setText("Present: " + selected.getPresentCount() + " / " + rosterMembers.size());
    }

    private DefaultTableModel createReadOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}