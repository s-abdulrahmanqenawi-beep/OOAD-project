package ui;

import model.Admin;
import model.Coach;
import model.Member;
import model.Role;
import model.User;
import service.ClubException;
import service.ClubSystem;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class LoginFrame extends JFrame {
    private final JTextField emailField;
    private final JPasswordField passwordField;

    public LoginFrame() {
        ClubSystem system = ClubSystem.getInstance();
        setTitle(system.getClub().getClubName() + " - Login");
        setSize(460, 290);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Header
        JPanel headerPanel = new JPanel(new GridLayout(2, 1));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(12, 15, 4, 15));
        JLabel titleLabel = new JLabel(system.getClub().getClubName(), SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        JLabel subLabel = new JLabel("Sports Club Management System (ID: 121)", SwingConstants.CENTER);
        headerPanel.add(titleLabel);
        headerPanel.add(subLabel);
        add(headerPanel, BorderLayout.NORTH);

        // Form
        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        emailField = new JTextField();
        passwordField = new JPasswordField();
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);
        add(formPanel, BorderLayout.CENTER);

        // Buttons & Demo Hint
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 10, 15));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register New Member");
        btnPanel.add(loginButton);
        btnPanel.add(registerButton);

        JLabel hintLabel = new JLabel(
                "<html><center>Demo (Pass: 1234): member@club.com | marwan@club.com (No Sub)<br>"
                        + "coach@club.com | admin@club.com</center></html>",
                SwingConstants.CENTER);
        hintLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));

        bottomPanel.add(btnPanel, BorderLayout.NORTH);
        bottomPanel.add(hintLabel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);

        loginButton.addActionListener(e -> handleLogin());
        passwordField.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> handleRegister());

        setVisible(true);
    }

    private void handleLogin() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        try {
            User user = ClubSystem.getInstance().login(email, password);
            if (user.getRole() == Role.MEMBER) {
                new MemberDashboard((Member) user);
            } else if (user.getRole() == Role.COACH) {
                new CoachDashboard((Coach) user);
            } else {
                new AdminDashboard((Admin) user);
            }
            dispose();
        } catch (ClubException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRegister() {
        JTextField nameField = new JTextField();
        JTextField regEmailField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField dobField = new JTextField("2004-01-15");
        JPasswordField regPassField = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Full Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Email:"));
        panel.add(regEmailField);
        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);
        panel.add(new JLabel("Date of Birth (YYYY-MM-DD):"));
        panel.add(dobField);
        panel.add(new JLabel("Password (min 4 chars):"));
        panel.add(regPassField);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Register New Member", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                LocalDate dob = LocalDate.parse(dobField.getText().trim());
                Member created = ClubSystem.getInstance().registerMember(
                        nameField.getText(),
                        regEmailField.getText(),
                        phoneField.getText(),
                        new String(regPassField.getPassword()),
                        dob
                );
                JOptionPane.showMessageDialog(this,
                        "Account created successfully!\nMembership ID: " + created.getMembershipNumber()
                                + "\nYou can now log in and choose a membership plan.",
                        "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
                emailField.setText(created.getEmail());
                passwordField.setText("");
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            } catch (ClubException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Registration Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}