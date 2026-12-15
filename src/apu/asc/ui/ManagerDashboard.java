package apu.asc.ui;

import apu.asc.model.Staff;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;

public class ManagerDashboard extends JFrame {

    private String managerId;

    // Staff form fields
    private JTextField txtStaffId, txtName, txtEmail, txtPhone, txtSalary;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;

    // Service package form fields
    private JTextField txtServiceName, txtServicePrice, txtServiceDesc;

    // Table models
    private DefaultTableModel staffModel;
    private DefaultTableModel serviceModel;
    private DefaultTableModel feedbackModel;

    // Text files
    private final String STAFF_FILE = "data/staff.txt";
    private final String SERVICE_FILE = "data/service_prices.txt";
    private final String FEEDBACK_FILE = "data/feedback.txt";
    private final String REQUEST_FILE = "data/service_requests.txt";
    private final String APPOINTMENT_FILE = "data/appointments.txt";
    private final String PAYMENT_FILE = "data/payments.txt";

    // Theme colours
    private final Color MAIN_BLUE = new Color(85, 120, 170);
    private final Color PANEL_BLUE = new Color(170, 195, 225);
    private final Color DARK_BLUE = new Color(0, 70, 140);
    private final Color GREEN = new Color(39, 174, 96);
    private final Color PURPLE = new Color(110, 25, 150);
    private final Color RED = new Color(192, 57, 43);
    private final Color BUTTON_BLUE = new Color(0, 95, 180);

    public ManagerDashboard(String managerId) {

        this.managerId = managerId;

        // Frame setup
        setTitle("Manager Dashboard | " + managerId);
        setSize(950, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        buildDashboard();
    }

    // Build main dashboard layout
    private void buildDashboard() {

        setLayout(new BorderLayout());

        // Top navigation bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(DARK_BLUE);
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel lblWelcome = new JLabel("Welcome, " + managerId + " | Manager");
        lblWelcome.setForeground(Color.WHITE);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 16));
        topBar.add(lblWelcome, BorderLayout.WEST);

        JButton btnLogout = createButton("Logout", RED);
        topBar.add(btnLogout, BorderLayout.EAST);

        btnLogout.addActionListener(e -> {
            new StaffLogin().setVisible(true);
            dispose();
        });

        // Dashboard tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabs.addTab("Staff Management", createStaffTab());
        tabs.addTab("Service Packages", createServicePackageTab());
        tabs.addTab("Feedback", createFeedbackTab());
        tabs.addTab("Technician Ranking", createTechnicianRankingTab());
        tabs.addTab("Reports", createReportsTab());

        add(topBar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    // ================= STAFF MANAGEMENT =================
    private JPanel createStaffTab() {

        JPanel bg = createBackground();
        JPanel card = createCard(40, 25, 850, 535);
        bg.add(card);

        JLabel title = createTitle("Staff Management");
        title.setBounds(300, 15, 300, 35);
        card.add(title);

        // Staff form fields
        addLabel(card, "Staff ID:", 35, 75);
        txtStaffId = createTextField(150, 75);
        txtStaffId.setEditable(false);
        card.add(txtStaffId);

        addLabel(card, "Full Name:", 35, 115);
        txtName = createTextField(150, 115);
        card.add(txtName);

        addLabel(card, "Password:", 35, 155);
        txtPassword = new JPasswordField();
        txtPassword.setBounds(150, 155, 200, 30);
        card.add(txtPassword);

        addLabel(card, "Role:", 35, 195);
        cmbRole = new JComboBox<>(new String[]{"Manager", "Counter Staff", "Technician"});
        cmbRole.setBounds(150, 195, 200, 30);
        card.add(cmbRole);

        addLabel(card, "Email:", 35, 235);
        txtEmail = createTextField(150, 235);
        card.add(txtEmail);

        addLabel(card, "Phone:", 35, 275);
        txtPhone = createTextField(150, 275);
        card.add(txtPhone);

        addLabel(card, "Salary:", 35, 315);
        txtSalary = createTextField(150, 315);
        card.add(txtSalary);

        // Staff action buttons
        JButton btnCreate = createButton("Create", GREEN);
        btnCreate.setBounds(35, 380, 90, 35);
        card.add(btnCreate);

        JButton btnUpdate = createButton("Update", BUTTON_BLUE);
        btnUpdate.setBounds(135, 380, 90, 35);
        card.add(btnUpdate);

        JButton btnDelete = createButton("Delete", RED);
        btnDelete.setBounds(235, 380, 90, 35);
        card.add(btnDelete);

        JButton btnClear = createButton("Clear", PURPLE);
        btnClear.setBounds(135, 430, 90, 35);
        card.add(btnClear);

        // Staff table
        String[] columns = {"Staff ID", "Full Name", "Role", "Email", "Phone", "Salary"};
        staffModel = new DefaultTableModel(columns, 0);

        JTable table = new JTable(staffModel);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(390, 75, 430, 390);
        card.add(scroll);

        loadStaff();

        // Display selected staff record in form
        table.getSelectionModel().addListSelectionListener(e -> {

            int row = table.getSelectedRow();

            if (row >= 0) {
                txtStaffId.setText(staffModel.getValueAt(row, 0).toString());
                txtName.setText(staffModel.getValueAt(row, 1).toString());
                cmbRole.setSelectedItem(staffModel.getValueAt(row, 2).toString());
                txtEmail.setText(staffModel.getValueAt(row, 3).toString());
                txtPhone.setText(staffModel.getValueAt(row, 4).toString());
                txtSalary.setText(staffModel.getValueAt(row, 5).toString());
                txtPassword.setText("");
            }
        });

        btnCreate.addActionListener(e -> createStaff());
        btnUpdate.addActionListener(e -> updateStaff());
        btnDelete.addActionListener(e -> deleteStaff());
        btnClear.addActionListener(e -> clearStaffFields());

        return bg;
    }

    // Create new staff account
    private void createStaff() {

        String name = txtName.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String role = cmbRole.getSelectedItem().toString();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();
        String salary = txtSalary.getText().trim();

        // Empty validation
        if (name.isEmpty() || password.isEmpty() || email.isEmpty()
                || phone.isEmpty() || salary.isEmpty()) {

            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        // Salary validation
        try {
            Double.parseDouble(salary);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid salary amount.");
            return;
        }

        // Duplicate checking
        if (emailExists(email)) {
            JOptionPane.showMessageDialog(this, "Email already exists.");
            return;
        }

        if (phoneExists(phone)) {
            JOptionPane.showMessageDialog(this, "Phone number already exists.");
            return;
        }

        String staffId = generateStaffId(role);

        Staff staff = new Staff(staffId, name, password, role, email, phone, salary);
        saveStaff(staff);

        staffModel.addRow(new Object[]{
                staffId, name, role, email, phone, salary
        });

        JOptionPane.showMessageDialog(this,
                "Staff account created successfully!\nStaff ID: " + staffId);

        clearStaffFields();
    }

    // Update selected staff account
    private void updateStaff() {

        String staffId = txtStaffId.getText().trim();
        String name = txtName.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String role = cmbRole.getSelectedItem().toString();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();
        String salary = txtSalary.getText().trim();

        if (staffId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a staff record to update.");
            return;
        }

        if (name.isEmpty() || password.isEmpty() || email.isEmpty()
                || phone.isEmpty() || salary.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please fill in all fields including password before updating.");
            return;
        }

        try {
            Double.parseDouble(salary);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid salary amount.");
            return;
        }

        try {
            prepareFile(STAFF_FILE);

            File oldFile = new File(STAFF_FILE);
            File tempFile = new File("data/temp_staff.txt");

            BufferedReader br = new BufferedReader(new FileReader(oldFile));
            BufferedWriter bw = new BufferedWriter(new FileWriter(tempFile));

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",");

                if (data.length >= 7 && data[0].equalsIgnoreCase(staffId)) {

                    bw.write(staffId + "," + name + "," + password + "," +
                            role + "," + email + "," + phone + "," + salary);

                } else {
                    bw.write(line);
                }

                bw.newLine();
            }

            br.close();
            bw.close();

            oldFile.delete();
            tempFile.renameTo(oldFile);

            staffModel.setRowCount(0);
            loadStaff();
            clearStaffFields();

            JOptionPane.showMessageDialog(this, "Staff record updated successfully.");

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error updating staff record.");
        }
    }

    // Delete selected staff account
    private void deleteStaff() {

        String staffId = txtStaffId.getText().trim();

        if (staffId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a staff record to delete.");
            return;
        }

        if (staffId.equalsIgnoreCase(managerId)) {
            JOptionPane.showMessageDialog(this, "You cannot delete your own manager account.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this staff account?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            prepareFile(STAFF_FILE);

            File oldFile = new File(STAFF_FILE);
            File tempFile = new File("data/temp_staff.txt");

            BufferedReader br = new BufferedReader(new FileReader(oldFile));
            BufferedWriter bw = new BufferedWriter(new FileWriter(tempFile));

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",");

                if (data.length >= 7 && !data[0].equalsIgnoreCase(staffId)) {
                    bw.write(line);
                    bw.newLine();
                }
            }

            br.close();
            bw.close();

            oldFile.delete();
            tempFile.renameTo(oldFile);

            staffModel.setRowCount(0);
            loadStaff();
            clearStaffFields();

            JOptionPane.showMessageDialog(this, "Staff record deleted successfully.");

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error deleting staff record.");
        }
    }

    // Save staff into staff.txt
    private void saveStaff(Staff staff) {

        try {
            prepareFile(STAFF_FILE);

            BufferedWriter bw = new BufferedWriter(new FileWriter(STAFF_FILE, true));
            bw.write(staff.toFileString());
            bw.newLine();
            bw.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving staff.");
        }
    }

    // Load staff records into table
    private void loadStaff() {

        try {
            prepareFile(STAFF_FILE);

            BufferedReader br = new BufferedReader(new FileReader(STAFF_FILE));
            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",");

                if (data.length >= 7) {
                    staffModel.addRow(new Object[]{
                            data[0], data[1], data[3], data[4], data[5], data[6]
                    });
                }
            }

            br.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading staff records.");
        }
    }

    // Generate staff ID based on role
    private String generateStaffId(String role) {

        int count = 0;
        String prefix;

        if (role.equalsIgnoreCase("Manager")) {
            prefix = "M";
        } else if (role.equalsIgnoreCase("Counter Staff")) {
            prefix = "CS";
        } else {
            prefix = "T";
        }

        try {
            prepareFile(STAFF_FILE);

            BufferedReader br = new BufferedReader(new FileReader(STAFF_FILE));
            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",");

                if (data.length >= 4 && data[3].equalsIgnoreCase(role)) {
                    count++;
                }
            }

            br.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error generating staff ID.");
        }

        return prefix + String.format("%03d", count + 1);
    }

    // ================= SERVICE PACKAGE MANAGEMENT =================
    private JPanel createServicePackageTab() {

        JPanel bg = createBackground();
        JPanel card = createCard(70, 25, 800, 535);
        bg.add(card);

        JLabel title = createTitle("Service Package Management");
        title.setBounds(230, 20, 400, 35);
        card.add(title);

        JLabel subTitle = new JLabel("Create, update, and delete automotive service packages for customers.");
        subTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subTitle.setForeground(new Color(20, 35, 60));
        subTitle.setBounds(205, 58, 450, 25);
        card.add(subTitle);

        // Table order: Service Name | Price | Description
        String[] columns = {"Service Name", "Price (RM)", "Description"};
        serviceModel = new DefaultTableModel(columns, 0);

        JTable table = new JTable(serviceModel);
        table.setRowHeight(25);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(55, 100, 690, 180);
        card.add(scroll);

        loadServicePackages();

        // Service form fields
        addLabel(card, "Service Name:", 120, 315);
        txtServiceName = createTextField(270, 315);
        card.add(txtServiceName);

        addLabel(card, "Price (RM):", 120, 360);
        txtServicePrice = createTextField(270, 360);
        card.add(txtServicePrice);

        addLabel(card, "Description:", 120, 405);
        txtServiceDesc = createTextField(270, 405);
        txtServiceDesc.setBounds(270, 405, 360, 30);
        card.add(txtServiceDesc);

        JButton btnAdd = createButton("Add Service", GREEN);
        btnAdd.setBounds(160, 465, 130, 35);
        card.add(btnAdd);

        JButton btnUpdate = createButton("Update Service", BUTTON_BLUE);
        btnUpdate.setBounds(305, 465, 140, 35);
        card.add(btnUpdate);

        JButton btnClear = createButton("Clear", PURPLE);
        btnClear.setBounds(460, 465, 90, 35);
        card.add(btnClear);
        
        JButton btnDelete = createButton("Delete Service", RED);
        btnDelete.setBounds(565, 465, 140, 35);
        card.add(btnDelete);


        // Display selected service data in form
        table.getSelectionModel().addListSelectionListener(e -> {

            int row = table.getSelectedRow();

            if (row >= 0) {
                txtServiceName.setText(serviceModel.getValueAt(row, 0).toString());
                txtServicePrice.setText(serviceModel.getValueAt(row, 1).toString());
                txtServiceDesc.setText(serviceModel.getValueAt(row, 2).toString());
            }
        });

        btnAdd.addActionListener(e -> addServicePackage());
        btnUpdate.addActionListener(e -> updateServicePackage(table));
        btnClear.addActionListener(e -> clearServiceFields());
        btnDelete.addActionListener(e -> deleteServicePackage(table));

        return bg;
    }

    // Add new service package
    private void addServicePackage() {

        String serviceName = txtServiceName.getText().trim();
        String price = txtServicePrice.getText().trim();
        String description = txtServiceDesc.getText().trim();

        if (serviceName.isEmpty() || price.isEmpty() || description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all service package fields.");
            return;
        }

        try {
            Double.parseDouble(price);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid service price.");
            return;
        }

        if (serviceExists(serviceName)) {
            JOptionPane.showMessageDialog(this, "This service package already exists.");
            return;
        }

        serviceModel.addRow(new Object[]{serviceName, price, description});
        saveAllServicePackages();

        JOptionPane.showMessageDialog(this, "Service package added successfully.");
        clearServiceFields();
    }

    // Update selected service package
    private void updateServicePackage(JTable table) {

        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a service package to update.");
            return;
        }

        String serviceName = txtServiceName.getText().trim();
        String price = txtServicePrice.getText().trim();
        String description = txtServiceDesc.getText().trim();

        if (serviceName.isEmpty() || price.isEmpty() || description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all service package fields.");
            return;
        }

        try {
            Double.parseDouble(price);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid service price.");
            return;
        }

        serviceModel.setValueAt(serviceName, row, 0);
        serviceModel.setValueAt(price, row, 1);
        serviceModel.setValueAt(description, row, 2);

        saveAllServicePackages();

        JOptionPane.showMessageDialog(this, "Service package updated successfully.");
        clearServiceFields();
    }

    // Delete selected service package
    private void deleteServicePackage(JTable table) {

        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a service package to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this service package?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        serviceModel.removeRow(row);
        saveAllServicePackages();

        JOptionPane.showMessageDialog(this, "Service package deleted successfully.");
        clearServiceFields();
    }

    // Load service packages from text file
    private void loadServicePackages() {

        serviceModel.setRowCount(0);

        try {
            prepareFile(SERVICE_FILE);

            File file = new File(SERVICE_FILE);

            // Add default services if file is empty
            if (file.length() == 0) {
                serviceModel.addRow(new Object[]{
                        "Normal Service",
                        "250",
                        "Engine oil change, oil filter replacement, tyre pressure check, and basic inspection"
                });

                serviceModel.addRow(new Object[]{
                        "Major Service",
                        "500",
                        "Full vehicle inspection, engine oil change, filters, brake check, and coolant check"
                });

                saveAllServicePackages();
                return;
            }

            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split("\\|");

                // File format: ServiceName|Price|Description
                if (data.length >= 3) {
                    serviceModel.addRow(new Object[]{
                            data[0], data[1], data[2]
                    });
                }
            }

            br.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading service packages.");
        }
    }

    // Save all service package rows into text file
    private void saveAllServicePackages() {

        try {
            prepareFile(SERVICE_FILE);

            BufferedWriter bw = new BufferedWriter(new FileWriter(SERVICE_FILE));

            for (int i = 0; i < serviceModel.getRowCount(); i++) {

                String serviceName = serviceModel.getValueAt(i, 0).toString();
                String price = serviceModel.getValueAt(i, 1).toString();
                String description = serviceModel.getValueAt(i, 2).toString();

                bw.write(serviceName + "|" + price + "|" + description);
                bw.newLine();
            }

            bw.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving service packages.");
        }
    }

    // Check duplicate service package name
    private boolean serviceExists(String serviceName) {

        for (int i = 0; i < serviceModel.getRowCount(); i++) {

            String existingName = serviceModel.getValueAt(i, 0).toString();

            if (existingName.equalsIgnoreCase(serviceName)) {
                return true;
            }
        }

        return false;
    }

    // Clear service package form
    private void clearServiceFields() {

        txtServiceName.setText("");
        txtServicePrice.setText("");
        txtServiceDesc.setText("");
    }

    // ================= FEEDBACK =================
    private JPanel createFeedbackTab() {

        JPanel bg = createBackground();

        JLabel title = createTitle("Feedback and Technician Work Records");
        title.setBounds(240, 35, 500, 35);
        bg.add(title);

        /*
         * This table reads feedback.txt.
         * Customer feedback and technician work records are shown together.
         *
         * Customer format:
         * appointmentId,customerUsername,comment
         *
         * Technician format:
         * TECHNICIAN,appointmentId,technicianId,status,workPerformed,partsRemarks,serviceNotes,date
         */
        String[] columns = {
                "Type", "Appointment ID", "User / Staff ID", "Status", "Details", "Date"
        };

        feedbackModel = new DefaultTableModel(columns, 0);

        JTable table = new JTable(feedbackModel);
        table.setRowHeight(26);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.getColumnModel().getColumn(0).setPreferredWidth(110);
        table.getColumnModel().getColumn(1).setPreferredWidth(130);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(420);
        table.getColumnModel().getColumn(5).setPreferredWidth(150);

        JScrollPane scroll = new JScrollPane(
                table,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        scroll.setBounds(50, 95, 840, 390);
        bg.add(scroll);

        JButton btnRefresh = createButton("Refresh Feedback", GREEN);
        btnRefresh.setBounds(360, 510, 180, 35);
        bg.add(btnRefresh);

        loadFeedback();

        btnRefresh.addActionListener(e -> {
            feedbackModel.setRowCount(0);
            loadFeedback();
        });

        return bg;
    }

    // Load customer feedback and technician work records from feedback.txt
    private void loadFeedback() {

        feedbackModel.setRowCount(0);

        try {
            prepareFile(FEEDBACK_FILE);

            BufferedReader br = new BufferedReader(new FileReader(FEEDBACK_FILE));
            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",", -1);

                // Technician work record format:
                // TECHNICIAN,appointmentId,technicianId,status,work,parts,notes,date
                if (data.length >= 8 && data[0].equalsIgnoreCase("TECHNICIAN")) {

                    String details =
                            "Work: " + data[4]
                            + " | Parts/Remarks: " + data[5]
                            + " | Notes: " + data[6];

                    feedbackModel.addRow(new Object[]{
                            "Technician",
                            data[1],
                            data[2],
                            data[3],
                            details,
                            data[7]
                    });

                }
                // Customer feedback format:
                // appointmentId,customerUsername,comment
                else if (data.length >= 3) {

                    feedbackModel.addRow(new Object[]{
                            "Customer",
                            data[0],
                            data[1],
                            "-",
                            data[2],
                            "-"
                    });
                }
            }

            br.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading feedback records.");
        }
    }

    // ================= TECHNICIAN RANKING =================
    private JPanel createTechnicianRankingTab() {

        JPanel bg = createBackground();

        JLabel title = createTitle("Technician Performance Ranking");
        title.setBounds(260, 35, 450, 35);
        bg.add(title);

        /*
         * Ranking is calculated from technician records in feedback.txt.
         * Completed service records count as completed tasks.
         */
        String[] columns = {
                "Rank", "Technician ID", "Technician Name", "Completed Services", "In Progress Records"
        };

        DefaultTableModel rankingModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(rankingModel);
        table.setRowHeight(26);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(95, 95, 750, 370);
        bg.add(scroll);

        JButton btnRefresh = createButton("Refresh Ranking", GREEN);
        btnRefresh.setBounds(375, 500, 180, 35);
        bg.add(btnRefresh);

        loadTechnicianRanking(rankingModel);

        btnRefresh.addActionListener(e -> {
            rankingModel.setRowCount(0);
            loadTechnicianRanking(rankingModel);
        });

        return bg;
    }

    // Load technician ranking records from feedback.txt
    private void loadTechnicianRanking(DefaultTableModel rankingModel) {

        try {
            prepareFile(FEEDBACK_FILE);

            java.util.Map<String, Integer> completedMap = new java.util.HashMap<>();
            java.util.Map<String, Integer> progressMap = new java.util.HashMap<>();

            BufferedReader br = new BufferedReader(new FileReader(FEEDBACK_FILE));
            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",", -1);

                if (data.length >= 8 && data[0].equalsIgnoreCase("TECHNICIAN")) {

                    String technicianId = data[2];
                    String status = data[3];

                    if (status.equalsIgnoreCase("Completed")) {
                        completedMap.put(technicianId,
                                completedMap.getOrDefault(technicianId, 0) + 1);
                    } else if (status.equalsIgnoreCase("In Progress")) {
                        progressMap.put(technicianId,
                                progressMap.getOrDefault(technicianId, 0) + 1);
                    }
                }
            }

            br.close();

            java.util.List<String> technicianIds =
                    new java.util.ArrayList<>(completedMap.keySet());

            // Include technicians who only have In Progress records
            for (String id : progressMap.keySet()) {
                if (!technicianIds.contains(id)) {
                    technicianIds.add(id);
                }
            }

            // Sort by highest completed services first
            technicianIds.sort((a, b) ->
                    completedMap.getOrDefault(b, 0)
                            - completedMap.getOrDefault(a, 0));

            int rank = 1;

            for (String technicianId : technicianIds) {

                rankingModel.addRow(new Object[]{
                        rank,
                        technicianId,
                        getStaffNameById(technicianId),
                        completedMap.getOrDefault(technicianId, 0),
                        progressMap.getOrDefault(technicianId, 0)
                });

                rank++;
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading technician ranking.");
        }
    }

    // Get staff name by ID from staff.txt
    private String getStaffNameById(String staffId) {

        try {
            prepareFile(STAFF_FILE);

            BufferedReader br = new BufferedReader(new FileReader(STAFF_FILE));
            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",", -1);

                if (data.length >= 2 && data[0].equalsIgnoreCase(staffId)) {
                    br.close();
                    return data[1];
                }
            }

            br.close();

        } catch (IOException e) {
            return "-";
        }

        return "-";
    }

    // ================= REPORTS =================
    private JPanel createReportsTab() {

        JPanel bg = createBackground();

        JPanel card = createCard(90, 45, 760, 485);
        bg.add(card);

        JLabel title = createTitle("Business Summary Reports");
        title.setBounds(190, 28, 400, 35);
        card.add(title);

        JLabel subTitle = new JLabel(
                "Overview of staff, requests, appointments and revenue.");
        subTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subTitle.setForeground(new Color(30, 45, 70));
        subTitle.setBounds(175, 65, 430, 25);
        card.add(subTitle);

        JSeparator topLine = new JSeparator();
        topLine.setBounds(110, 100, 540, 2);
        card.add(topLine);

        int totalStaff = countLines(STAFF_FILE);
        int totalRequests = countLines(REQUEST_FILE);
        int totalAppointments = countLines(APPOINTMENT_FILE);
        int totalFeedback = countLines(FEEDBACK_FILE);

        addReportRow(card, "Total Staff Accounts", String.valueOf(totalStaff),
                "Total created staff accounts.", 95, 135);

        addReportRow(card, "Service Requests", String.valueOf(totalRequests),
                "Customer submitted requests.", 95, 205);

        addReportRow(card, "Appointments", String.valueOf(totalAppointments),
                "Created appointment records.", 95, 275);

        addReportRow(card, "Feedback Records", String.valueOf(totalFeedback),
                "Customer feedback submissions.", 95, 345);

        JPanel revenuePanel = new JPanel(null);
        revenuePanel.setBackground(new Color(185, 205, 230));
        revenuePanel.setBounds(470, 150, 210, 190);
        revenuePanel.setBorder(BorderFactory.createLineBorder(DARK_BLUE, 2));
        card.add(revenuePanel);

        JLabel lblRevenueTitle = new JLabel("TOTAL REVENUE", JLabel.CENTER);
        lblRevenueTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblRevenueTitle.setForeground(new Color(20, 35, 60));
        lblRevenueTitle.setBounds(15, 28, 180, 25);
        revenuePanel.add(lblRevenueTitle);

        JSeparator revenueLine = new JSeparator();
        revenueLine.setBounds(40, 65, 130, 2);
        revenuePanel.add(revenueLine);

        JLabel lblRevenue = new JLabel("RM " + String.format("%.2f", calculateRevenue()),
                JLabel.CENTER);
        lblRevenue.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblRevenue.setForeground(DARK_BLUE);
        lblRevenue.setBounds(10, 82, 190, 45);
        revenuePanel.add(lblRevenue);

        JLabel lblRevenueDesc = new JLabel("Completed payment records", JLabel.CENTER);
        lblRevenueDesc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblRevenueDesc.setForeground(new Color(45, 55, 75));
        lblRevenueDesc.setBounds(10, 140, 190, 20);
        revenuePanel.add(lblRevenueDesc);

        JButton btnRefresh = createButton("Refresh Report", GREEN);
        btnRefresh.setBounds(495, 375, 160, 35);
        card.add(btnRefresh);

        btnRefresh.addActionListener(e -> {
            getContentPane().removeAll();
            buildDashboard();
            revalidate();
            repaint();
        });

        return bg;
    }

    // Create report row
    private void addReportRow(JPanel panel, String title, String value,
                              String desc, int x, int y) {

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setForeground(new Color(20, 35, 60));
        lblTitle.setBounds(x, y, 220, 25);
        panel.add(lblTitle);

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblValue.setForeground(DARK_BLUE);
        lblValue.setBounds(x + 250, y, 80, 25);
        panel.add(lblValue);

        JLabel lblDesc = new JLabel(desc);
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDesc.setForeground(new Color(45, 55, 75));
        lblDesc.setBounds(x, y + 25, 300, 20);
        panel.add(lblDesc);
    }

    // Calculate revenue from payments.txt
    private double calculateRevenue() {

        double total = 0;

        try {
            File file = new File(PAYMENT_FILE);

            if (!file.exists()) {
                return 0;
            }

            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",");

                // Payment amount is assumed at index 2
                if (data.length >= 3) {
                    try {
                        total += Double.parseDouble(data[2]);
                    } catch (NumberFormatException ignored) {
                    }
                }
            }

            br.close();

        } catch (IOException e) {
            return 0;
        }

        return total;
    }

    // Count records inside file
    private int countLines(String fileName) {

        int count = 0;

        try {
            File file = new File(fileName);

            if (!file.exists()) {
                return 0;
            }

            BufferedReader br = new BufferedReader(new FileReader(file));

            while (br.readLine() != null) {
                count++;
            }

            br.close();

        } catch (IOException e) {
            return 0;
        }

        return count;
    }

    // Check duplicate email
    private boolean emailExists(String email) {

        try {
            prepareFile(STAFF_FILE);

            BufferedReader br = new BufferedReader(new FileReader(STAFF_FILE));
            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",");

                if (data.length >= 7 && data[4].equalsIgnoreCase(email)) {
                    br.close();
                    return true;
                }
            }

            br.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error checking email.");
        }

        return false;
    }

    // Check duplicate phone
    private boolean phoneExists(String phone) {

        try {
            prepareFile(STAFF_FILE);

            BufferedReader br = new BufferedReader(new FileReader(STAFF_FILE));
            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",");

                if (data.length >= 7 && data[5].equals(phone)) {
                    br.close();
                    return true;
                }
            }

            br.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error checking phone.");
        }

        return false;
    }

    // Create text file if missing
    private void prepareFile(String filePath) throws IOException {

        File folder = new File("data");

        if (!folder.exists()) {
            folder.mkdir();
        }

        File file = new File(filePath);

        if (!file.exists()) {
            file.createNewFile();
        }
    }

    // Clear staff form
    private void clearStaffFields() {

        txtStaffId.setText("");
        txtName.setText("");
        txtPassword.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        txtSalary.setText("");
        cmbRole.setSelectedIndex(0);
    }

    // ================= REUSABLE UI METHODS =================
    private JPanel createBackground() {

        JPanel panel = new JPanel(null);
        panel.setBackground(MAIN_BLUE);
        return panel;
    }

    private JPanel createCard(int x, int y, int width, int height) {

        JPanel card = new JPanel(null);
        card.setBackground(PANEL_BLUE);
        card.setBounds(x, y, width, height);
        card.setBorder(BorderFactory.createLineBorder(DARK_BLUE, 2));
        return card;
    }

    private JLabel createTitle(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 24));
        label.setForeground(new Color(0, 40, 95));
        return label;
    }

    private void addLabel(JPanel panel, String text, int x, int y) {

        JLabel label = new JLabel(text);
        label.setBounds(x, y, 140, 30);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(20, 35, 60));
        panel.add(label);
    }

    private JTextField createTextField(int x, int y) {

        JTextField field = new JTextField();
        field.setBounds(x, y, 200, 30);
        return field;
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(
                new Color(210, 230, 255), 1));
        return button;
    }
}