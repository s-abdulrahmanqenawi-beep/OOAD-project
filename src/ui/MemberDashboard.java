package ui;

import model.Member;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MemberDashboard extends JFrame implements ActionListener {
    private Member member;
    private JLabel welcomeLabel;
    private JButton logoutButton;

    public MemberDashboard(Member member) {
        this.member = member;

        setTitle("Member Dashboard");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        welcomeLabel = new JLabel("Welcome, " + member.getName());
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