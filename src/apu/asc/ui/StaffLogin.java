package apu.asc.ui;

import java.awt.*;
import java.io.*;
import javax.swing.*;

public class StaffLogin extends JFrame {

    private JComboBox<String> cmbRole;
    private JTextField txtStaffId;
    private JPasswordField txtPassword;

    // Staff account file
    private final String STAFF_FILE = "data/staff.txt";

    // Theme colours
    private final Color MAIN_BLUE = new Color(85, 120, 170);
    private final Color PANEL_BLUE = new Color(170, 195, 225);
    private final Color DARK_BLUE = new Color(0, 70, 140);
    private final Color BUTTON_BLUE = new Color(0, 95, 180);
    private final Color PURPLE = new Color(110, 25, 150);

    public StaffLogin() {

        // Frame setup
        setTitle("Staff Login");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main background
        JPanel mainPanel = new JPanel(null);
        mainPanel.setBackground(MAIN_BLUE);
        setContentPane(mainPanel);

        // Title
        JLabel lblTitle = new JLabel("STAFF LOGIN", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(new Color(0, 40, 95));
        lblTitle.setBounds(150, 30, 300, 40);
        mainPanel.add(lblTitle);

        // Login form panel
        JPanel formPanel = new JPanel(null);
        formPanel.setBackground(PANEL_BLUE);
        formPanel.setBounds(90, 90, 420, 280);
        formPanel.setBorder(BorderFactory.createLineBorder(DARK_BLUE, 2));
        mainPanel.add(formPanel);

        // Role selection
        JLabel lblRole = createLabel("Role:");
        lblRole.setBounds(55, 40, 100, 30);
        formPanel.add(lblRole);

        cmbRole = new JComboBox<>(new String[]{
                "Select Role", "Manager", "Counter Staff", "Technician"
        });
        cmbRole.setBounds(170, 40, 190, 30);
        formPanel.add(cmbRole);

        // Staff ID input
        JLabel lblStaffId = createLabel("Staff ID:");
        lblStaffId.setBounds(55, 90, 100, 30);
        formPanel.add(lblStaffId);

        txtStaffId = new JTextField();
        txtStaffId.setBounds(170, 90, 190, 30);
        formPanel.add(txtStaffId);

        // Password input
        JLabel lblPassword = createLabel("Password:");
        lblPassword.setBounds(55, 140, 100, 30);
        formPanel.add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(170, 140, 190, 30);
        formPanel.add(txtPassword);

        // Login button
        JButton btnLogin = createButton("Login", BUTTON_BLUE);
        btnLogin.setBounds(85, 215, 110, 35);
        formPanel.add(btnLogin);

        // Back button
        JButton btnBack = createButton("Back", PURPLE);
        btnBack.setBounds(225, 215, 110, 35);
        formPanel.add(btnBack);

        // Button actions
        btnLogin.addActionListener(e -> loginStaff());

        btnBack.addActionListener(e -> {
            new StartPage().setVisible(true);
            dispose();
        });
    }

    // Create reusable label
    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(new Color(20, 35, 60));

        return label;
    }

    // Create reusable button
    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(
                new Color(210, 230, 255), 1));

        return button;
    }

    // Create staff file and default manager account
    private void prepareStaffFile() throws IOException {

        File folder = new File("data");

        if (!folder.exists()) {
            folder.mkdir();
        }

        File file = new File(STAFF_FILE);

        if (!file.exists()) {
            file.createNewFile();
        }

        // Default manager account for first login
        if (file.length() == 0) {

            BufferedWriter bw =
                    new BufferedWriter(new FileWriter(file, true));

            bw.write("M001,System Manager,admin123,Manager,manager@apu.com,0123456789");
            bw.newLine();
            bw.close();
        }
    }

    // Staff login process
    private void loginStaff() {

        String selectedRole = cmbRole.getSelectedItem().toString();
        String staffId = txtStaffId.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        // Empty validation
        if (selectedRole.equals("Select Role")) {
            JOptionPane.showMessageDialog(this,
                    "Please select your staff role.");
            return;
        }

        if (staffId.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter Staff ID and password.");
            return;
        }

        try {

            prepareStaffFile();

            BufferedReader br =
                    new BufferedReader(new FileReader(STAFF_FILE));

            String line;
            boolean idFound = false;
            boolean passwordMatched = false;
            String actualRole = "";

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",");

                if (data.length >= 6 &&
                        data[0].equalsIgnoreCase(staffId)) {

                    idFound = true;
                    actualRole = data[3];

                    if (data[2].equals(password)) {
                        passwordMatched = true;
                    }

                    break;
                }
            }

            br.close();

            // Staff ID does not exist
            if (!idFound) {
                JOptionPane.showMessageDialog(this,
                        "Staff ID does not exist.");
                return;
            }

            // Password is wrong
            if (!passwordMatched) {
                JOptionPane.showMessageDialog(this,
                        "Incorrect password for this Staff ID.");
                return;
            }

            // Role is wrong
            if (!actualRole.equalsIgnoreCase(selectedRole)) {
                JOptionPane.showMessageDialog(this,
                        "Wrong role selected. This Staff ID belongs to " + actualRole + ".");
                return;
            }

            JOptionPane.showMessageDialog(this,
                    "Login successful as " + actualRole + "!");

            // Open dashboard based on role
            if (actualRole.equalsIgnoreCase("Manager")) {
                new ManagerDashboard(staffId).setVisible(true);
            } else if (actualRole.equalsIgnoreCase("Counter Staff")) {
                new CounterStaffDashboard(staffId).setVisible(true);
            } else if (actualRole.equalsIgnoreCase("Technician")) {
                new TechnicianDashboard(staffId).setVisible(true);
            }

            dispose();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(this,
                    "Error reading staff file.");
        }
    }
}