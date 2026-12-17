package ui;

import model.Admin;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AdminDashboard extends JFrame implements ActionListener {
    private Admin admin;
    private JLabel welcomeLabel;
    private JButton logoutButton;

    public AdminDashboard(Admin admin) {
        this.admin = admin;

        setTitle("Admin Dashboard");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        welcomeLabel = new JLabel("Welcome, " + admin.getName());
        logoutButton = new JButton("Logout");

        add(welcomeLabel, BorderLayout.NORTH);
        add(logoutButton, BorderLayout.SOUTH);

        logoutButton.addActionListener(this);

        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        new LoginFrame();
        dispose();
    }
}