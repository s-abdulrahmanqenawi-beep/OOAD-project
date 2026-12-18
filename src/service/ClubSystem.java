package service;

import model.Admin;
import model.Coach;
import model.Member;
import model.User;

import java.util.ArrayList;
import java.util.List;

public class ClubSystem {
    private static ClubSystem instance;
    private List<User> users;

    private ClubSystem() {
        users = new ArrayList<>();
        seedInitialData();
    }

    public static ClubSystem getInstance() {
        if (instance == null) {
            instance = new ClubSystem();
        }
        return instance;
    }

    private void seedInitialData() {
        users.add(new Member(1, "Abdulrahman Qenawi", "member@club.com", "1234", "MEM-101"));
        users.add(new Coach(2, "Coach Ahmed", "coach@club.com", "1234", "Tennis", 7));
        users.add(new Admin(3, "Marwan Admin", "admin@club.com", "1234", "Super Admin"));
    }

    public User login(String email, String password) throws ClubException {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new ClubException("Please enter both email and password.");
        }

        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email.trim()) && user.verifyPassword(password)) {
                return user;
            }
        }
        throw new ClubException("Invalid email or password!");
    }

    public List<User> getUsers() {
        return users;
    }
}