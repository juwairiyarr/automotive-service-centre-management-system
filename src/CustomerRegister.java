package apu.asc.ui;

import apu.asc.model.Customers;
import java.awt.*;
import java.io.*;
import javax.swing.*;

public class CustomerRegister extends JFrame {

    private JTextField txtFullName;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmPassword;
    private JTextField txtEmail;
    private JTextField txtPhone;

    // Customer file location
    private final String CUSTOMER_FILE = "data/customers.txt";

    public CustomerRegister() {

        // Frame setup
        setTitle("Customer Registration");
        setSize(650, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main background panel
        JPanel mainPanel = new JPanel(null);
        mainPanel.setBackground(new Color(85, 120, 170));
        setContentPane(mainPanel);

        // Page title
        JLabel lblTitle = new JLabel(
                "CUSTOMER REGISTRATION",
                JLabel.CENTER);

        lblTitle.setFont(
                new Font("Segoe UI", Font.BOLD, 24));

        lblTitle.setForeground(
                new Color(0, 40, 95));

        lblTitle.setBounds(120, 30, 410, 40);

        mainPanel.add(lblTitle);

        // Registration form panel
        JPanel formPanel = new JPanel(null);

        formPanel.setBackground(
                new Color(170, 195, 225));

        formPanel.setBounds(95, 90, 460, 370);

        formPanel.setBorder(
                BorderFactory.createLineBorder(
                        new Color(0, 70, 140), 2));

        mainPanel.add(formPanel);

        // Form fields
        addLabel(formPanel,
                "Full Name:", 55, 35);

        txtFullName =
                createTextField(200, 35);

        formPanel.add(txtFullName);

        addLabel(formPanel,
                "Username:", 55, 80);

        txtUsername =
                createTextField(200, 80);

        formPanel.add(txtUsername);

        addLabel(formPanel,
                "Password:", 55, 125);

        txtPassword =
                createPasswordField(200, 125);

        formPanel.add(txtPassword);

        addLabel(formPanel,
                "Confirm Password:", 55, 170);

        txtConfirmPassword =
                createPasswordField(200, 170);

        formPanel.add(txtConfirmPassword);

        addLabel(formPanel,
                "Email:", 55, 215);

        txtEmail =
                createTextField(200, 215);

        formPanel.add(txtEmail);

        addLabel(formPanel,
                "Phone:", 55, 260);

        txtPhone =
                createTextField(200, 260);

        formPanel.add(txtPhone);

        // Register button
        JButton btnRegister =
                createButton("Register",
                        new Color(0, 95, 180));

        btnRegister.setBounds(110, 315, 115, 35);

        formPanel.add(btnRegister);

        // Back button
        JButton btnBack =
                createButton("Back to Login",
                        new Color(110, 25, 150));

        btnBack.setBounds(240, 315, 130, 35);

        formPanel.add(btnBack);

        // Button actions
        btnRegister.addActionListener(
                e -> registerCustomer());

        btnBack.addActionListener(e -> {

            new CustomerLogin().setVisible(true);

            dispose();
        });
    }

    // Create labels
    private void addLabel(
            JPanel panel,
            String text,
            int x,
            int y) {

        JLabel label = new JLabel(text);

        label.setFont(
                new Font("Segoe UI", Font.BOLD, 14));

        label.setForeground(
                new Color(20, 35, 60));

        label.setBounds(x, y, 140, 30);

        panel.add(label);
    }

    // Create text fields
    private JTextField createTextField(
            int x,
            int y) {

        JTextField field = new JTextField();

        field.setBounds(x, y, 200, 30);

        return field;
    }

    // Create password fields
    private JPasswordField createPasswordField(
            int x,
            int y) {

        JPasswordField field =
                new JPasswordField();

        field.setBounds(x, y, 200, 30);

        return field;
    }

    // Create styled buttons
    private JButton createButton(
            String text,
            Color color) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        button.setForeground(Color.WHITE);

        button.setBackground(color);

        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createLineBorder(
                        new Color(210, 230, 255), 1));

        return button;
    }

    // Create customer file if missing
    private void prepareCustomerFile()
            throws IOException {

        File folder = new File("data");

        if (!folder.exists()) {
            folder.mkdir();
        }

        File file =
                new File(CUSTOMER_FILE);

        if (!file.exists()) {
            file.createNewFile();
        }
    }

    // Generate customer ID
    private String generateCustomerId() {

        int count = 0;

        try {

            prepareCustomerFile();

            BufferedReader br =
                    new BufferedReader(
                            new FileReader(
                                    CUSTOMER_FILE));

            while (br.readLine() != null) {

                count++;
            }

            br.close();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error generating customer ID.");
        }

        return String.format(
                "C%03d", count + 1);
    }

    // Check duplicate username
    private boolean usernameExists(
            String username) {

        try {

            prepareCustomerFile();

            BufferedReader br =
                    new BufferedReader(
                            new FileReader(
                                    CUSTOMER_FILE));

            String line;

            while ((line = br.readLine()) != null) {

                String[] data =
                        line.split(",");

                if (data.length >= 6 &&
                        data[2].equalsIgnoreCase(
                                username)) {

                    br.close();

                    return true;
                }
            }

            br.close();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error checking username.");
        }

        return false;
    }

    // Save customer into text file
    private void saveCustomer(
            Customers customer) {

        try {

            prepareCustomerFile();

            BufferedWriter bw =
                    new BufferedWriter(
                            new FileWriter(
                                    CUSTOMER_FILE, true));

            bw.write(customer.toFileString());

            bw.newLine();

            bw.close();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error saving customer.");
        }
    }

    // Customer registration process
    private void registerCustomer() {

        String fullName =
                txtFullName.getText().trim();

        String username =
                txtUsername.getText().trim();

        String password =
                new String(
                        txtPassword.getPassword()).trim();

        String confirm =
                new String(
                        txtConfirmPassword.getPassword()).trim();

        String email =
                txtEmail.getText().trim();

        String phone =
                txtPhone.getText().trim();

        // Empty field validation
        if (fullName.isEmpty() ||
                username.isEmpty() ||
                password.isEmpty() ||
                confirm.isEmpty() ||
                email.isEmpty() ||
                phone.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields.");

            return;
        }

        // Password validation
        if (!password.equals(confirm)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Passwords do not match.");

            return;
        }

        // Username duplication validation
        if (usernameExists(username)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Username already exists.");

            return;
        }

        // Generate customer object
        String id =
                generateCustomerId();

        Customers customer =
                new Customers(
                        id,
                        fullName,
                        username,
                        password,
                        email,
                        phone);

        // Save customer
        saveCustomer(customer);

        JOptionPane.showMessageDialog(
                this,
                "Account created successfully!");

        // Return to login page
        new CustomerLogin().setVisible(true);

        dispose();
    }
}