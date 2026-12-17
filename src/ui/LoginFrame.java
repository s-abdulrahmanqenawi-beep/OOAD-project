package ui;

import model.Admin;
import model.Coach;
import model.Member;
import model.Role;
import model.User;
import service.ClubException;
import service.ClubSystem;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame implements ActionListener {
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginFrame() {
        setTitle("Sports Club - Login");
        setSize(350, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 2, 10, 10));

        emailField = new JTextField();
        passwordField = new JPasswordField();
        loginButton = new JButton("Login");

        add(new JLabel("Email:"));
        add(emailField);
        add(new JLabel("Password:"));
        add(passwordField);
        add(new JLabel(""));
        add(loginButton);

        loginButton.addActionListener(this);

        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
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
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}