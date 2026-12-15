package apu.asc.model;

/*
 * Abstract User class
 * Stores common attributes shared by all users in the system.
 */

public abstract class User {

    // Common user attributes
    protected String userId;
    protected String fullName;
    protected String password;
    protected String email;
    protected String phone;
    protected String role;

    /*
     * Constructor for User class
     */
    public User(String userId, String fullName, String password,
                String email, String phone, String role) {

        this.userId = userId;
        this.fullName = fullName;
        this.password = password;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }

    // Getters
    public String getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPassword() {
        return password;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getRole() {
        return role;
    }

    // Setters
    public void setPassword(String password) {
        this.password = password;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}