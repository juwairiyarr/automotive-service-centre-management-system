package apu.asc.model;

/*
 * Customers class
 * Represents customer users in the system.
 * Inherits common attributes from User class.
 */

public class Customers extends User {

    // Customer-specific attribute
    private String username;

    /*
     * Constructor to create Customer object
     */
    public Customers(String id, String fullName, String username,
                     String password, String email, String phone) {

        // Call parent constructor
        super(id, fullName, password, email, phone, "Customer");

        // Initialize username
        this.username = username;
    }

    // Getter for username
    public String getUsername() {
        return username;
    }

    // Setter for username
    public void setUsername(String username) {
        this.username = username;
    }

    /*
     * Convert object into customer.txt format
     */
    public String toFileString() {

        return userId + "," +
               fullName + "," +
               username + "," +
               password + "," +
               email + "," +
               phone;
    }
}