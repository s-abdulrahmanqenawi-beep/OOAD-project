package ui;

import model.Coach;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CoachDashboard extends JFrame implements ActionListener {
    private Coach coach;
    private JLabel welcomeLabel;
    private JButton logoutButton;

    public CoachDashboard(Coach coach) {
        this.coach = coach;

        setTitle("Coach Dashboard");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        welcomeLabel = new JLabel("Welcome, " + coach.getName());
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
