package apu.asc.ui;

import java.awt.*;
import java.io.*;
import javax.swing.*;

public class CustomerLogin extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;

    // Customer file location
    private final String CUSTOMER_FILE = "data/customers.txt";

    public CustomerLogin() {

        // Frame setup
        setTitle("Customer Login");
        setSize(600, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel
        JPanel mainPanel = new JPanel(null);
        mainPanel.setBackground(new Color(85, 120, 170));
        setContentPane(mainPanel);

        // Title
        JLabel lblTitle = new JLabel("CUSTOMER LOGIN", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(new Color(0, 40, 95));
        lblTitle.setBounds(150, 35, 300, 40);
        mainPanel.add(lblTitle);

        // Login form panel
        JPanel formPanel = new JPanel(null);
        formPanel.setBackground(new Color(170, 195, 225));
        formPanel.setBounds(90, 100, 420, 230);
        formPanel.setBorder(
                BorderFactory.createLineBorder(
                        new Color(0, 70, 140), 2));
        mainPanel.add(formPanel);

        // Username
        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUsername.setForeground(new Color(20, 35, 60));
        lblUsername.setBounds(55, 45, 100, 30);
        formPanel.add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setBounds(170, 45, 190, 30);
        formPanel.add(txtUsername);

        // Password
        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblPassword.setForeground(new Color(20, 35, 60));
        lblPassword.setBounds(55, 95, 100, 30);
        formPanel.add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(170, 95, 190, 30);
        formPanel.add(txtPassword);

        // Buttons
        JButton btnLogin =
                createButton("Login",
                        new Color(0, 95, 180));

        btnLogin.setBounds(45, 165, 100, 35);
        formPanel.add(btnLogin);

        JButton btnRegister =
                createButton("Register",
                        new Color(39, 174, 96));

        btnRegister.setBounds(160, 165, 110, 35);
        formPanel.add(btnRegister);

        JButton btnBack =
                createButton("Back",
                        new Color(110, 25, 150));

        btnBack.setBounds(285, 165, 90, 35);
        formPanel.add(btnBack);

        // Button actions
        btnLogin.addActionListener(e -> loginCustomer());

        btnRegister.addActionListener(e -> {

            new CustomerRegister().setVisible(true);
            dispose();
        });

        btnBack.addActionListener(e -> {

            new StartPage().setVisible(true);
            dispose();
        });
    }

    // Create styled button
    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createLineBorder(
                        new Color(210, 230, 255), 1));

        return button;
    }

    // Create customer file if missing
    private void prepareCustomerFile() throws IOException {

        File folder = new File("data");

        if (!folder.exists()) {
            folder.mkdir();
        }

        File file = new File(CUSTOMER_FILE);

        if (!file.exists()) {
            file.createNewFile();
        }
    }

    // Validate login information
    private boolean validateLogin(
            String username,
            String password) {

        try {

            prepareCustomerFile();

            BufferedReader br =
                    new BufferedReader(
                            new FileReader(CUSTOMER_FILE));

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",");

                if (data.length >= 6 &&
                        data[2].equalsIgnoreCase(username) &&
                        data[3].equals(password)) {

                    br.close();
                    return true;
                }
            }

            br.close();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(this,
                    "Error reading customer file.");
        }

        return false;
    }

    // Login process
    private void loginCustomer() {

        String username =
                txtUsername.getText().trim();

        String password =
                new String(txtPassword.getPassword()).trim();

        // Empty validation
        if (username.isEmpty() ||
                password.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please enter username and password.");

            return;
        }

        // Login validation
        if (validateLogin(username, password)) {

            JOptionPane.showMessageDialog(this,
                    "Login successful!");

            new CustomerDashboard(username)
                    .setVisible(true);

            dispose();

        } else {

            JOptionPane.showMessageDialog(this,
                    "Invalid username or password.");
        }
    }
}