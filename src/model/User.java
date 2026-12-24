package model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public abstract class User {
    protected int userId;
    protected String fullName;
    protected String email;
    protected String phone;
    protected String passwordHash;
    protected Role role;

    public User(int userId, String fullName, String email, String phone, String rawPassword, Role role) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.passwordHash = hashPassword(rawPassword);
        this.role = role;
    }

    public static String hashPassword(String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : encoded) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    public boolean verifyPassword(String inputPassword) {
        if (inputPassword == null) {
            return false;
        }
        return this.passwordHash.equals(hashPassword(inputPassword));
    }

    public void changePassword(String newRawPassword) {
        this.passwordHash = hashPassword(newRawPassword);
    }

    public void updateProfile(String newName, String newEmail, String newPhone) {
        this.fullName = newName;
        this.email = newEmail;
        this.phone = newPhone;
    }

    public void updateProfile(String newName, String newEmail) {
        this.fullName = newName;
        this.email = newEmail;
    }

    public int getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public abstract String getUserSummary();

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof User))
            return false;
        User other = (User) obj;
        return this.userId == other.userId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(userId);
    }
}