package apu.asc.model;

/*
 * Staff class
 * Represents staff users in the system.
 * Inherits common user attributes from User class.
 */

public class Staff extends User {

    // Additional attribute specific to staff
    private String salary;

    /*
     * Constructor to create Staff object
     */
    public Staff(String staffId, String fullName, String password,
                 String role, String email, String phone,
                 String salary) {

        // Call parent constructor
        super(staffId, fullName, password, email, phone, role);

        // Initialize salary
        this.salary = salary;
    }

    // Getter for salary
    public String getSalary() {
        return salary;
    }

    // Setter for salary
    public void setSalary(String salary) {
        this.salary = salary;
    }

    /*
     * Convert object into staff.txt format
     */
    public String toFileString() {

        return userId + "," +
               fullName + "," +
               password + "," +
               role + "," +
               email + "," +
               phone + "," +
               salary;
    }
}