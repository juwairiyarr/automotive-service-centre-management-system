package apu.asc.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CounterStaffDashboard extends JFrame {

    // ================= LOGGED-IN STAFF DATA =================
    private String staffId;
    private String staffName;

    // ================= CUSTOMER FORM FIELDS =================
    private JTextField txtCustomerId;
    private JTextField txtFullName;
    private JTextField txtUsername;
    private JTextField txtPassword;
    private JTextField txtEmail;
    private JTextField txtPhone;

    // ================= APPOINTMENT FORM FIELDS =================
    private JComboBox<String> cmbAcceptedRequest;
    private JComboBox<String> cmbTechnician;
    private JComboBox<String> cmbAppointmentStatus;
    private JTextField txtAppointmentDate;
    private JTextField txtAppointmentTime;
    private JTable appointmentTable;
    private String selectedAppointmentId;

    // ================= PAYMENT FORM FIELDS =================
    private JComboBox<String> cmbCompletedAppointment;
    private JComboBox<String> cmbPaymentMethod;
    private JTextField txtAmount;

    // ================= TABLE MODELS =================
    private DefaultTableModel customerModel;
    private DefaultTableModel requestModel;
    private DefaultTableModel appointmentModel;

    // ================= TEXT FILE PATHS =================
    private final String CUSTOMER_FILE = "data/customers.txt";
    private final String REQUEST_FILE = "data/service_requests.txt";
    private final String APPOINTMENT_FILE = "data/appointments.txt";
    private final String STAFF_FILE = "data/staff.txt";
    private final String PAYMENT_FILE = "data/payments.txt";
    private final String RECEIPT_FILE = "data/receipts.txt";

    // ================= THEME COLOURS =================
    private final Color MAIN_BLUE = new Color(85, 120, 170);
    private final Color PANEL_BLUE = new Color(170, 195, 225);
    private final Color DARK_BLUE = new Color(0, 70, 140);
    private final Color GREEN = new Color(39, 174, 96);
    private final Color PURPLE = new Color(110, 25, 150);
    private final Color RED = new Color(192, 57, 43);
    private final Color BUTTON_BLUE = new Color(0, 95, 180);

    // ================= CONSTRUCTOR =================
    public CounterStaffDashboard(String staffId) {
        this.staffId = staffId;
        this.staffName = getStaffName(staffId);

        // Frame setting
        setTitle("Counter Staff Dashboard | " + staffId);
        setSize(1100, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        buildDashboard();

        // Auto refresh keeps Counter Staff updated when Technician changes status.
        startAutoRefreshTimer();
    }

    // ================= MAIN DASHBOARD =================
    private void buildDashboard() {
        setLayout(new BorderLayout());

        // Top navigation bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(DARK_BLUE);
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel lblWelcome = new JLabel("Welcome, " + staffId + " | " + staffName);
        lblWelcome.setForeground(Color.WHITE);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 16));
        topBar.add(lblWelcome, BorderLayout.WEST);

        JButton btnLogout = createButton("Logout", RED);
        btnLogout.setPreferredSize(new Dimension(180, 40));
        topBar.add(btnLogout, BorderLayout.EAST);

        // Logout back to staff login page
        btnLogout.addActionListener(e -> {
            new StaffLogin().setVisible(true);
            dispose();
        });

        // Tabs based on counter staff requirements
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabs.addTab("My Profile", createProfileTab());
        tabs.addTab("Customer Records", createCustomerTab());
        tabs.addTab("Service Requests", createRequestTab());
        tabs.addTab("Appointments", createAppointmentTab());
        tabs.addTab("Payments / Receipts", createPaymentTab());

        add(topBar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    // ================= MY PROFILE TAB =================
    private JPanel createProfileTab() {
        JPanel card = createBasePanel();

        JLabel title = createTitle("Edit My Profile");
        title.setBounds(90, 40, 460, 35);
        card.add(title);

        int labelX = 90;
        int fieldX = 260;

        addLabel(card, "Staff ID:", labelX, 115);
        JTextField txtId = createTextField(fieldX, 115);
        txtId.setText(staffId);
        txtId.setEditable(false);
        card.add(txtId);

        addLabel(card, "Full Name:", labelX, 165);
        JTextField txtName = createTextField(fieldX, 165);
        txtName.setText(staffName);
        card.add(txtName);

        addLabel(card, "Email:", labelX, 215);
        JTextField txtStaffEmail = createTextField(fieldX, 215);
        card.add(txtStaffEmail);

        addLabel(card, "Phone:", labelX, 265);
        JTextField txtStaffPhone = createTextField(fieldX, 265);
        card.add(txtStaffPhone);

        addLabel(card, "Password:", labelX, 315);
        JPasswordField txtStaffPassword = new JPasswordField();
        txtStaffPassword.setBounds(fieldX, 315, 300, 32);
        txtStaffPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(txtStaffPassword);

        // Load existing staff information from staff.txt
        loadStaffProfile(txtName, txtStaffEmail, txtStaffPhone, txtStaffPassword);

        JButton btnUpdate = createButton("Update Profile", GREEN);
        btnUpdate.setBounds(320, 395, 190, 38);
        card.add(btnUpdate);

        // Update counter staff personal profile
        btnUpdate.addActionListener(e -> updateStaffProfile(
                txtName.getText().trim(),
                txtStaffEmail.getText().trim(),
                txtStaffPhone.getText().trim(),
                new String(txtStaffPassword.getPassword()).trim()
        ));

        return wrapCard(card);
    }

    // ================= CUSTOMER RECORDS TAB =================
    private JPanel createCustomerTab() {
        JPanel panel = createWidePanel();

        JLabel title = createTableTitle("Customer Records Management");
        panel.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(null);
        content.setBackground(MAIN_BLUE);

        // Left customer form
        JPanel formCard = createSmallCard();
        formCard.setBounds(20, 10, 360, 470);
        content.add(formCard);

        addLabel(formCard, "Customer ID:", 25, 40);
        txtCustomerId = createSmallTextField(150, 40);
        txtCustomerId.setEditable(false);
        formCard.add(txtCustomerId);

        addLabel(formCard, "Full Name:", 25, 85);
        txtFullName = createSmallTextField(150, 85);
        formCard.add(txtFullName);

        addLabel(formCard, "Username:", 25, 130);
        txtUsername = createSmallTextField(150, 130);
        formCard.add(txtUsername);

        addLabel(formCard, "Password:", 25, 175);
        txtPassword = createSmallTextField(150, 175);
        formCard.add(txtPassword);

        addLabel(formCard, "Email:", 25, 220);
        txtEmail = createSmallTextField(150, 220);
        formCard.add(txtEmail);

        addLabel(formCard, "Phone:", 25, 265);
        txtPhone = createSmallTextField(150, 265);
        formCard.add(txtPhone);

        JButton btnCreate = createButton("Create", GREEN);
        btnCreate.setBounds(25, 330, 145, 35);
        formCard.add(btnCreate);

        JButton btnUpdate = createButton("Update", BUTTON_BLUE);
        btnUpdate.setBounds(185, 330, 145, 35);
        formCard.add(btnUpdate);

        JButton btnDelete = createButton("Delete", RED);
        btnDelete.setBounds(25, 380, 145, 35);
        formCard.add(btnDelete);

        JButton btnClear = createButton("Clear", PURPLE);
        btnClear.setBounds(185, 380, 145, 35);
        formCard.add(btnClear);

        // Customer table
        String[] columns = {"ID", "Full Name", "Username", "Password", "Email", "Phone"};
        customerModel = new DefaultTableModel(columns, 0);

        JTable table = createTable(customerModel);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(400, 10, 610, 470);
        content.add(scroll);

        loadCustomers();

        // Display selected customer data into form fields
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();

                if (row >= 0) {
                    txtCustomerId.setText(customerModel.getValueAt(row, 0).toString());
                    txtFullName.setText(customerModel.getValueAt(row, 1).toString());
                    txtUsername.setText(customerModel.getValueAt(row, 2).toString());
                    txtPassword.setText(customerModel.getValueAt(row, 3).toString());
                    txtEmail.setText(customerModel.getValueAt(row, 4).toString());
                    txtPhone.setText(customerModel.getValueAt(row, 5).toString());
                }
            }
        });

        // CRUD button functions
        btnCreate.addActionListener(e -> createCustomer());
        btnUpdate.addActionListener(e -> updateCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        btnClear.addActionListener(e -> clearCustomerFields());

        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    // ================= SERVICE REQUESTS TAB =================
    private JPanel createRequestTab() {
        JPanel panel = createWidePanel();

        JLabel title = createTableTitle("Review Customer Service Requests");
        panel.add(title, BorderLayout.NORTH);

        String[] columns = {
                "Request ID", "Customer", "Service",
                "Date", "Time", "Vehicle", "Issue", "Status"
        };

        requestModel = new DefaultTableModel(columns, 0);
        JTable table = createTable(requestModel);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        buttonPanel.setBackground(MAIN_BLUE);

        JButton btnAccept = createButton("Accept Request", GREEN);
        JButton btnReject = createButton("Reject Request", RED);
        JButton btnRefresh = createButton("Refresh", BUTTON_BLUE);

        buttonPanel.add(btnAccept);
        buttonPanel.add(btnReject);
        buttonPanel.add(btnRefresh);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        loadRequests();

        // Counter staff can accept or reject customer requests
        btnAccept.addActionListener(e -> updateRequestStatus(table, "Accepted"));
        btnReject.addActionListener(e -> updateRequestStatus(table, "Rejected"));
        btnRefresh.addActionListener(e -> loadRequests());

        return panel;
    }

    // ================= APPOINTMENTS TAB =================
    private JPanel createAppointmentTab() {
        JPanel panel = createWidePanel();

        JLabel title = createTableTitle("Appointment Management");
        panel.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(null);
        content.setBackground(MAIN_BLUE);

        // Appointment form card
        JPanel formCard = createSmallCard();
        formCard.setBounds(20, 10, 470, 470);
        content.add(formCard);

        int labelX = 30;
        int fieldX = 190;
        int fieldW = 250;

        addLabel(formCard, "Accepted Request:", labelX, 35);
        cmbAcceptedRequest = new JComboBox<>();
        cmbAcceptedRequest.setBounds(fieldX, 35, fieldW, 32);
        cmbAcceptedRequest.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formCard.add(cmbAcceptedRequest);

        addLabel(formCard, "Technician:", labelX, 90);
        cmbTechnician = new JComboBox<>();
        cmbTechnician.setBounds(fieldX, 90, fieldW, 32);
        cmbTechnician.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formCard.add(cmbTechnician);

        addLabel(formCard, "Date:", labelX, 145);
        txtAppointmentDate = new JTextField();
        txtAppointmentDate.setBounds(fieldX, 145, fieldW, 32);
        txtAppointmentDate.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtAppointmentDate.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        formCard.add(txtAppointmentDate);

        addLabel(formCard, "Time:", labelX, 200);
        txtAppointmentTime = new JTextField();
        txtAppointmentTime.setBounds(fieldX, 200, fieldW, 32);
        txtAppointmentTime.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtAppointmentTime.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        formCard.add(txtAppointmentTime);

        addLabel(formCard, "Status:", labelX, 255);
        cmbAppointmentStatus = new JComboBox<>(new String[]{
                "Scheduled", "In Progress", "Completed"
        });
        cmbAppointmentStatus.setBounds(fieldX, 255, fieldW, 32);
        cmbAppointmentStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formCard.add(cmbAppointmentStatus);

        JButton btnCreate = createButton("Create Appointment", GREEN);
        btnCreate.setBounds(30, 330, 195, 38);
        formCard.add(btnCreate);

        JButton btnUpdate = createButton("Update Appointment", BUTTON_BLUE);
        btnUpdate.setBounds(245, 330, 195, 38);
        formCard.add(btnUpdate);

        JButton btnDelete = createButton("Delete", RED);
        btnDelete.setBounds(30, 390, 195, 38);
        formCard.add(btnDelete);

        JButton btnRefresh = createButton("Refresh", PURPLE);
        btnRefresh.setBounds(245, 390, 195, 38);
        formCard.add(btnRefresh);

        String[] columns = {
                "Appointment ID", "Request ID", "Customer", "Service",
                "Date", "Time", "Vehicle", "Issue", "Technician", "Status", "Service Notes"
        };

        appointmentModel = new DefaultTableModel(columns, 0);
        appointmentTable = createTable(appointmentModel);

        // Prevent table columns from squeezing too much
        appointmentTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        appointmentTable.getColumnModel().getColumn(0).setPreferredWidth(110);
        appointmentTable.getColumnModel().getColumn(1).setPreferredWidth(90);
        appointmentTable.getColumnModel().getColumn(2).setPreferredWidth(110);
        appointmentTable.getColumnModel().getColumn(3).setPreferredWidth(130);
        appointmentTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        appointmentTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        appointmentTable.getColumnModel().getColumn(6).setPreferredWidth(110);
        appointmentTable.getColumnModel().getColumn(7).setPreferredWidth(180);
        appointmentTable.getColumnModel().getColumn(8).setPreferredWidth(160);
        appointmentTable.getColumnModel().getColumn(9).setPreferredWidth(110);
        // Service Notes column is important because technician progress messages are saved here.
        appointmentTable.getColumnModel().getColumn(10).setPreferredWidth(360);

        JScrollPane scroll = new JScrollPane(
                appointmentTable,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        scroll.setBounds(515, 10, 500, 470);
        content.add(scroll);

        // Load required appointment data
        loadAppointments();
        loadRequests();
        refreshAppointmentCombo();
        loadTechnicians();

        // When selected, show appointment data in the left form correctly
        appointmentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = appointmentTable.getSelectedRow();

                if (row >= 0) {
                    int modelRow = appointmentTable.convertRowIndexToModel(row);
                    loadSelectedAppointmentIntoForm(modelRow);
                }
            }
        });

        // Appointment button functions
        btnCreate.addActionListener(e -> createAppointment());
        btnUpdate.addActionListener(e -> updateAppointment());
        btnDelete.addActionListener(e -> deleteAppointment());

        btnRefresh.addActionListener(e -> {
            loadAppointments();
            loadRequests();
            refreshAppointmentCombo();
            loadTechnicians();
            selectedAppointmentId = null;
        });

        panel.add(content, BorderLayout.CENTER);
        return panel;
    }
        // ================= PAYMENTS AND RECEIPTS TAB =================
    private JPanel createPaymentTab() {
        JPanel card = createBasePanel();

        JLabel title = createTitle("Payment and Receipt");
        title.setBounds(90, 40, 460, 35);
        card.add(title);

        int labelX = 90;
        int fieldX = 260;

        addLabel(card, "Completed Appt:", labelX, 120);
        cmbCompletedAppointment = new JComboBox<>();
        cmbCompletedAppointment.setBounds(fieldX, 120, 300, 32);
        cmbCompletedAppointment.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(cmbCompletedAppointment);

        addLabel(card, "Amount:", labelX, 180);
        txtAmount = createTextField(fieldX, 180);
        card.add(txtAmount);

        addLabel(card, "Payment Method:", labelX, 240);
        cmbPaymentMethod = new JComboBox<>(new String[]{
            "Cash",
            "Card",
            "Online Transfer"
        });

        cmbPaymentMethod.setBounds(fieldX, 240, 300, 32);
        cmbPaymentMethod.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(cmbPaymentMethod);

        JButton btnPay = createButton("Collect Payment", GREEN);
        btnPay.setBounds(320, 330, 190, 38);
        card.add(btnPay);

        JButton btnView = createButton("View All Payments", BUTTON_BLUE);
        btnView.setBounds(320, 385, 190, 38);
        card.add(btnView);

        loadCompletedAppointments();

        // Collect payment
        btnPay.addActionListener(e -> collectPayment());

        // View all payment records
        btnView.addActionListener(e -> viewAllPayments());

        return wrapCard(card);
    }


    // ================= AUTO REFRESH / ACTIVITY TRACKING =================
    private void startAutoRefreshTimer() {

        /*
         * This timer refreshes shared data from text files every 5 seconds.
         * So when Technician changes appointment to In Progress or Completed,
         * Counter Staff can see the new status without closing the dashboard.
         */
        Timer refreshTimer = new Timer(5000, e -> {
            loadAppointments();
            loadRequests();
            refreshAppointmentCombo();
            loadCompletedAppointments();
        });

        refreshTimer.start();
    }

    // ================= CUSTOMER CRUD FUNCTIONS =================

    // Create new customer
    private void createCustomer() {

        String fullName = txtFullName.getText().trim();
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        if (fullName.isEmpty()
                || username.isEmpty()
                || password.isEmpty()
                || email.isEmpty()
                || phone.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please fill in all customer fields.");
            return;
        }

        if (customerUsernameExists(username)) {

            JOptionPane.showMessageDialog(this,
                    "Username already exists.");
            return;
        }

        String id = generateCustomerId();

        customerModel.addRow(new Object[]{
            id,
            clean(fullName),
            clean(username),
            clean(password),
            clean(email),
            clean(phone)
        });

        saveAllCustomers();

        JOptionPane.showMessageDialog(this,
                "Customer created successfully.");

        clearCustomerFields();
    }

    // Update customer
    private void updateCustomer() {

        String id = txtCustomerId.getText().trim();

        if (id.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please select customer to update.");
            return;
        }

        int row = findRowByValue(customerModel, id, 0);

        if (row >= 0) {

            customerModel.setValueAt(clean(txtFullName.getText()), row, 1);
            customerModel.setValueAt(clean(txtUsername.getText()), row, 2);
            customerModel.setValueAt(clean(txtPassword.getText()), row, 3);
            customerModel.setValueAt(clean(txtEmail.getText()), row, 4);
            customerModel.setValueAt(clean(txtPhone.getText()), row, 5);

            saveAllCustomers();

            JOptionPane.showMessageDialog(this,
                    "Customer updated successfully.");

            clearCustomerFields();
        }
    }

    // Delete customer
    private void deleteCustomer() {

        String id = txtCustomerId.getText().trim();

        if (id.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please select customer to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete this customer?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int row = findRowByValue(customerModel, id, 0);

        if (row >= 0) {

            customerModel.removeRow(row);

            saveAllCustomers();

            JOptionPane.showMessageDialog(this,
                    "Customer deleted successfully.");

            clearCustomerFields();
        }
    }

    // Load customers from file
    private void loadCustomers() {

        customerModel.setRowCount(0);

        try {

            prepareFile(CUSTOMER_FILE);

            BufferedReader br = new BufferedReader(
                    new FileReader(CUSTOMER_FILE));

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",", -1);

                if (data.length >= 6) {

                    customerModel.addRow(new Object[]{
                        data[0],
                        data[1],
                        data[2],
                        data[3],
                        data[4],
                        data[5]
                    });
                }
            }

            br.close();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(this,
                    "Error loading customers.");
        }
    }

    // Save all customers to file
    private void saveAllCustomers() {

        try {

            prepareFile(CUSTOMER_FILE);

            BufferedWriter bw = new BufferedWriter(
                    new FileWriter(CUSTOMER_FILE));

            for (int i = 0; i < customerModel.getRowCount(); i++) {

                bw.write(
                        customerModel.getValueAt(i, 0) + ","
                        + customerModel.getValueAt(i, 1) + ","
                        + customerModel.getValueAt(i, 2) + ","
                        + customerModel.getValueAt(i, 3) + ","
                        + customerModel.getValueAt(i, 4) + ","
                        + customerModel.getValueAt(i, 5)
                );

                bw.newLine();
            }

            bw.close();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(this,
                    "Error saving customers.");
        }
    }

    // ================= REQUEST FUNCTIONS =================

    // Load service requests
    private void loadRequests() {

        if (requestModel == null) {
            return;
        }

        requestModel.setRowCount(0);

        try {

            prepareFile(REQUEST_FILE);

            BufferedReader br = new BufferedReader(
                    new FileReader(REQUEST_FILE));

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",", -1);

                if (data.length >= 8) {

                    requestModel.addRow(new Object[]{
                        data[0],
                        data[1],
                        data[2],
                        data[3],
                        data[4],
                        data[5],
                        data[6],
                        data[7]
                    });
                }
            }

            br.close();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(this,
                    "Error loading requests.");
        }
    }

    // Accept or reject request
    private void updateRequestStatus(JTable table, String status) {

        int row = table.getSelectedRow();

        if (row < 0) {

            JOptionPane.showMessageDialog(this,
                    "Please select request.");
            return;
        }

        requestModel.setValueAt(status, row, 7);

        saveAllRequests();

        JOptionPane.showMessageDialog(this,
                "Request updated to " + status);

        refreshAppointmentCombo();
    }

    // Save request status
    private void saveAllRequests() {

        try {

            prepareFile(REQUEST_FILE);

            BufferedWriter bw = new BufferedWriter(
                    new FileWriter(REQUEST_FILE));

            for (int i = 0; i < requestModel.getRowCount(); i++) {

                bw.write(
                        requestModel.getValueAt(i, 0) + ","
                        + requestModel.getValueAt(i, 1) + ","
                        + requestModel.getValueAt(i, 2) + ","
                        + requestModel.getValueAt(i, 3) + ","
                        + requestModel.getValueAt(i, 4) + ","
                        + requestModel.getValueAt(i, 5) + ","
                        + requestModel.getValueAt(i, 6) + ","
                        + requestModel.getValueAt(i, 7)
                );

                bw.newLine();
            }

            bw.close();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(this,
                    "Error saving requests.");
        }
    }
        // ================= APPOINTMENT FUNCTIONS =================

    // Load selected appointment data into the left form
    private void loadSelectedAppointmentIntoForm(int row) {

        selectedAppointmentId = appointmentModel.getValueAt(row, 0).toString();

        String requestId = appointmentModel.getValueAt(row, 1).toString();
        String date = appointmentModel.getValueAt(row, 4).toString();
        String time = appointmentModel.getValueAt(row, 5).toString();
        String technician = appointmentModel.getValueAt(row, 8).toString();
        String status = appointmentModel.getValueAt(row, 9).toString();

        setComboBoxValue(cmbAcceptedRequest, requestId);
        setComboBoxValue(cmbTechnician, technician);
        setComboBoxValue(cmbAppointmentStatus, status);

        txtAppointmentDate.setText(date);
        txtAppointmentTime.setText(time);
    }

    // Create appointment from accepted service request
    private void createAppointment() {

        if (cmbAcceptedRequest.getSelectedItem() == null
                || cmbTechnician.getSelectedItem() == null) {

            JOptionPane.showMessageDialog(this,
                    "Please select request and technician.");
            return;
        }

        String requestId = cmbAcceptedRequest.getSelectedItem().toString();
        String technician = cmbTechnician.getSelectedItem().toString();
        String date = txtAppointmentDate.getText().trim();
        String time = txtAppointmentTime.getText().trim();
        String status = cmbAppointmentStatus.getSelectedItem().toString();

        if (date.isEmpty() || time.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter appointment date and time.");
            return;
        }

        if (appointmentAlreadyExistsForRequest(requestId)) {
            JOptionPane.showMessageDialog(this,
                    "Appointment already exists for this request.");
            return;
        }

        String[] request = getRequestById(requestId);

        if (request == null) {
            JOptionPane.showMessageDialog(this,
                    "Request not found.");
            return;
        }

        String appointmentId = generateAppointmentId();

        appointmentModel.addRow(new Object[]{
            appointmentId,
            request[0],
            request[1],
            request[2],
            date,
            time,
            request[5],
            request[6],
            technician,
            status,
            "" // Blank service notes when appointment is first created.
        });

        updateRequestStatusById(requestId, "Appointment Created");
        saveAllAppointments();

        loadRequests();
        refreshAppointmentCombo();
        loadCompletedAppointments();

        JOptionPane.showMessageDialog(this,
                "Appointment created successfully.");
    }

    // Update selected appointment
    private void updateAppointment() {

        if (selectedAppointmentId == null || selectedAppointmentId.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please select appointment from table.");
            return;
        }

        int row = findAppointmentRow(selectedAppointmentId);

        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Appointment not found.");
            return;
        }

        String requestId = cmbAcceptedRequest.getSelectedItem().toString();
        String technician = cmbTechnician.getSelectedItem().toString();
        String date = txtAppointmentDate.getText().trim();
        String time = txtAppointmentTime.getText().trim();
        String status = cmbAppointmentStatus.getSelectedItem().toString();

        if (date.isEmpty() || time.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter appointment date and time.");
            return;
        }

        String[] request = getRequestById(requestId);

        if (request != null) {
            appointmentModel.setValueAt(request[0], row, 1);
            appointmentModel.setValueAt(request[1], row, 2);
            appointmentModel.setValueAt(request[2], row, 3);
            appointmentModel.setValueAt(request[5], row, 6);
            appointmentModel.setValueAt(request[6], row, 7);
        }

        appointmentModel.setValueAt(date, row, 4);
        appointmentModel.setValueAt(time, row, 5);
        appointmentModel.setValueAt(technician, row, 8);
        appointmentModel.setValueAt(status, row, 9);

        saveAllAppointments();
        loadCompletedAppointments();

        JOptionPane.showMessageDialog(this,
                "Appointment updated successfully.");
    }

    // Delete selected appointment
    private void deleteAppointment() {

        if (selectedAppointmentId == null || selectedAppointmentId.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please select appointment to delete.");
            return;
        }

        int row = findAppointmentRow(selectedAppointmentId);

        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Appointment not found.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this appointment?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String requestId = appointmentModel.getValueAt(row, 1).toString();

        appointmentModel.removeRow(row);

        updateRequestStatusById(requestId, "Accepted");
        saveAllAppointments();

        loadRequests();
        refreshAppointmentCombo();
        loadCompletedAppointments();

        selectedAppointmentId = null;
        txtAppointmentDate.setText("");
        txtAppointmentTime.setText("");
        cmbAppointmentStatus.setSelectedIndex(0);

        JOptionPane.showMessageDialog(this,
                "Appointment deleted successfully.");
    }

    // Load appointments from appointments.txt
    private void loadAppointments() {

        if (appointmentModel == null) {
            return;
        }

        appointmentModel.setRowCount(0);

        try {
            prepareFile(APPOINTMENT_FILE);

            BufferedReader br = new BufferedReader(
                    new FileReader(APPOINTMENT_FILE));

            String line;

            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split(",", -1);

                /*
                 * Standard appointments.txt format used by all dashboards:
                 * 0 Appointment ID
                 * 1 Request ID
                 * 2 Customer Username
                 * 3 Service Type
                 * 4 Date
                 * 5 Time
                 * 6 Vehicle Number
                 * 7 Vehicle Issue
                 * 8 Technician
                 * 9 Status
                 * 10 Service Notes / Technician progress notes
                 *
                 * TechnicianDashboard updates index 9 and 10.
                 * CounterStaffDashboard MUST load index 10 too, otherwise
                 * technician notes will disappear when counter staff saves appointments.
                 */
                if (data.length >= 10) {

                    String serviceNotes = "";

                    if (data.length >= 11) {
                        serviceNotes = data[10];
                    }

                    appointmentModel.addRow(new Object[]{
                        data[0],
                        data[1],
                        data[2],
                        data[3],
                        data[4],
                        data[5],
                        data[6],
                        data[7],
                        data[8],
                        data[9],
                        serviceNotes
                    });
                }
            }

            br.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading appointments.");
        }
    }

    // Save all appointments to appointments.txt
    private void saveAllAppointments() {

        try {
            prepareFile(APPOINTMENT_FILE);

            BufferedWriter bw = new BufferedWriter(
                    new FileWriter(APPOINTMENT_FILE));

            for (int i = 0; i < appointmentModel.getRowCount(); i++) {

                /*
                 * VERY IMPORTANT:
                 * Always save 11 columns, including Service Notes.
                 * This keeps technician In Progress / Completed messages
                 * visible to both Counter Staff and Customer dashboards.
                 */
                String serviceNotes = "";

                if (appointmentModel.getColumnCount() > 10
                        && appointmentModel.getValueAt(i, 10) != null) {
                    serviceNotes = appointmentModel.getValueAt(i, 10).toString();
                }

                bw.write(
                        clean(appointmentModel.getValueAt(i, 0).toString()) + ","
                        + clean(appointmentModel.getValueAt(i, 1).toString()) + ","
                        + clean(appointmentModel.getValueAt(i, 2).toString()) + ","
                        + clean(appointmentModel.getValueAt(i, 3).toString()) + ","
                        + clean(appointmentModel.getValueAt(i, 4).toString()) + ","
                        + clean(appointmentModel.getValueAt(i, 5).toString()) + ","
                        + clean(appointmentModel.getValueAt(i, 6).toString()) + ","
                        + clean(appointmentModel.getValueAt(i, 7).toString()) + ","
                        + clean(appointmentModel.getValueAt(i, 8).toString()) + ","
                        + clean(appointmentModel.getValueAt(i, 9).toString()) + ","
                        + clean(serviceNotes)
                );

                bw.newLine();
            }

            bw.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error saving appointments.");
        }
    }

    // ================= PAYMENT AND RECEIPT FUNCTIONS =================

    // Collect payment from customer after service completion
    private void collectPayment() {

        if (cmbCompletedAppointment.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                    "No completed appointment selected.");
            return;
        }

        String appointmentId = cmbCompletedAppointment.getSelectedItem().toString();
        String amount = txtAmount.getText().trim();
        String method = cmbPaymentMethod.getSelectedItem().toString();

        if (amount.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter payment amount.");
            return;
        }

        try {
            Double.parseDouble(amount);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter valid amount.");
            return;
        }

        String paymentId = generatePaymentId();
        String receiptId = generateReceiptId();

        String paymentDate = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        try {
            prepareFile(PAYMENT_FILE);
            prepareFile(RECEIPT_FILE);

            BufferedWriter payWriter = new BufferedWriter(
                    new FileWriter(PAYMENT_FILE, true));

            payWriter.write(paymentId + "," + appointmentId + ","
                    + clean(amount) + "," + clean(method) + ",Paid,"
                    + paymentDate);

            payWriter.newLine();
            payWriter.close();

            BufferedWriter receiptWriter = new BufferedWriter(
                    new FileWriter(RECEIPT_FILE, true));

            receiptWriter.write(receiptId + "," + paymentId + ","
                    + appointmentId + "," + clean(amount) + ","
                    + clean(method) + "," + paymentDate);

            receiptWriter.newLine();
            receiptWriter.close();

            JOptionPane.showMessageDialog(this,
                    "Payment collected successfully.\nReceipt ID: " + receiptId);

            txtAmount.setText("");
            loadCompletedAppointments();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error saving payment and receipt.");
        }
    }

    // Show all payment records
    private void viewAllPayments() {

        JDialog dialog = new JDialog(this, "All Payments", true);
        dialog.setSize(750, 420);
        dialog.setLocationRelativeTo(this);

        String[] columns = {
            "Payment ID", "Appointment ID", "Amount",
            "Method", "Status", "Date"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = createTable(model);

        try {
            prepareFile(PAYMENT_FILE);

            BufferedReader br = new BufferedReader(
                    new FileReader(PAYMENT_FILE));

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",", -1);

                if (data.length >= 6) {
                    model.addRow(new Object[]{
                        data[0],
                        data[1],
                        data[2],
                        data[3],
                        data[4],
                        data[5]
                    });
                }
            }

            br.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading payments.");
        }

        dialog.add(new JScrollPane(table));
        dialog.setVisible(true);
    }

    // ================= SUPPORTING METHODS =================

    // Get full service request data by request ID
    private String[] getRequestById(String requestId) {

        if (requestModel == null) {
            return null;
        }

        for (int i = 0; i < requestModel.getRowCount(); i++) {

            if (requestModel.getValueAt(i, 0).toString()
                    .equalsIgnoreCase(requestId)) {

                return new String[]{
                    requestModel.getValueAt(i, 0).toString(),
                    requestModel.getValueAt(i, 1).toString(),
                    requestModel.getValueAt(i, 2).toString(),
                    requestModel.getValueAt(i, 3).toString(),
                    requestModel.getValueAt(i, 4).toString(),
                    requestModel.getValueAt(i, 5).toString(),
                    requestModel.getValueAt(i, 6).toString()
                };
            }
        }

        return null;
    }

    // Refresh accepted service requests in appointment combo box
    private void refreshAppointmentCombo() {

        if (cmbAcceptedRequest == null || requestModel == null) {
            return;
        }

        cmbAcceptedRequest.removeAllItems();

        for (int i = 0; i < requestModel.getRowCount(); i++) {

            String status = requestModel.getValueAt(i, 7).toString();

            if (status.equalsIgnoreCase("Accepted")) {
                cmbAcceptedRequest.addItem(
                        requestModel.getValueAt(i, 0).toString());
            }
        }
    }

    // Load all technicians from staff.txt into technician combo box
    private void loadTechnicians() {

        if (cmbTechnician == null) {
            return;
        }

        cmbTechnician.removeAllItems();

        try {
            prepareFile(STAFF_FILE);

            BufferedReader br = new BufferedReader(
                    new FileReader(STAFF_FILE));

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",", -1);

                if (data.length >= 4
                        && data[3].equalsIgnoreCase("Technician")) {

                    cmbTechnician.addItem(data[0] + " - " + data[1]);
                }
            }

            br.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading technicians.");
        }
    }

    // Load completed appointments that have not been paid yet
    private void loadCompletedAppointments() {

        if (cmbCompletedAppointment == null) {
            return;
        }

        cmbCompletedAppointment.removeAllItems();

        try {
            prepareFile(APPOINTMENT_FILE);

            BufferedReader br = new BufferedReader(
                    new FileReader(APPOINTMENT_FILE));

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",", -1);

                if (data.length >= 10
                        && data[9].equalsIgnoreCase("Completed")
                        && !paymentExists(data[0])) {

                    cmbCompletedAppointment.addItem(data[0]);
                }
            }

            br.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading completed appointments.");
        }
    }

    // Check whether payment already exists for an appointment
    private boolean paymentExists(String appointmentId) {

        try {
            prepareFile(PAYMENT_FILE);

            BufferedReader br = new BufferedReader(
                    new FileReader(PAYMENT_FILE));

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",", -1);

                if (data.length >= 2
                        && data[1].equalsIgnoreCase(appointmentId)) {

                    br.close();
                    return true;
                }
            }

            br.close();

        } catch (IOException e) {
            return false;
        }

        return false;
    }

    // Prevent duplicate appointment creation for the same request
    private boolean appointmentAlreadyExistsForRequest(String requestId) {

        if (appointmentModel == null) {
            return false;
        }

        for (int i = 0; i < appointmentModel.getRowCount(); i++) {

            if (appointmentModel.getValueAt(i, 1).toString()
                    .equalsIgnoreCase(requestId)) {

                return true;
            }
        }

        return false;
    }

    // Update request status by request ID
    private void updateRequestStatusById(String requestId, String newStatus) {

        if (requestModel == null) {
            return;
        }

        for (int i = 0; i < requestModel.getRowCount(); i++) {

            if (requestModel.getValueAt(i, 0).toString()
                    .equalsIgnoreCase(requestId)) {

                requestModel.setValueAt(newStatus, i, 7);
                break;
            }
        }

        saveAllRequests();
    }

    // Find appointment table row by appointment ID
    private int findAppointmentRow(String appointmentId) {

        for (int i = 0; i < appointmentModel.getRowCount(); i++) {

            if (appointmentModel.getValueAt(i, 0).toString()
                    .equalsIgnoreCase(appointmentId)) {

                return i;
            }
        }

        return -1;
    }

    // Set combo box value even if item format is slightly different
    private void setComboBoxValue(JComboBox<String> comboBox, String value) {

        if (value == null) {
            return;
        }

        for (int i = 0; i < comboBox.getItemCount(); i++) {

            String item = comboBox.getItemAt(i);

            if (item.equalsIgnoreCase(value)
                    || item.startsWith(value + " -")) {

                comboBox.setSelectedIndex(i);
                return;
            }
        }

        comboBox.addItem(value);
        comboBox.setSelectedItem(value);
    }

    // Get staff name from staff.txt
    private String getStaffName(String id) {

        try {
            prepareFile(STAFF_FILE);

            BufferedReader br = new BufferedReader(
                    new FileReader(STAFF_FILE));

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",", -1);

                if (data.length >= 2
                        && data[0].equalsIgnoreCase(id)) {

                    br.close();
                    return data[1];
                }
            }

            br.close();

        } catch (IOException e) {
            return "Counter Staff";
        }

        return "Counter Staff";
    }

    // Load counter staff profile details
    private void loadStaffProfile(JTextField txtName,
                                  JTextField txtEmail,
                                  JTextField txtPhone,
                                  JPasswordField txtPassword) {

        try {
            prepareFile(STAFF_FILE);

            BufferedReader br = new BufferedReader(
                    new FileReader(STAFF_FILE));

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",", -1);

                // staffId, name, password, role, email, phone, salary
                if (data.length >= 6
                        && data[0].equalsIgnoreCase(staffId)) {

                    txtName.setText(data[1]);
                    txtPassword.setText(data[2]);
                    txtEmail.setText(data[4]);
                    txtPhone.setText(data[5]);

                    br.close();
                    return;
                }
            }

            br.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading staff profile.");
        }
    }

    // Update counter staff profile details
    private void updateStaffProfile(String name,
                                    String email,
                                    String phone,
                                    String password) {

        if (name.isEmpty()
                || email.isEmpty()
                || phone.isEmpty()
                || password.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please fill in all profile fields.");
            return;
        }

        try {
            prepareFile(STAFF_FILE);

            File inputFile = new File(STAFF_FILE);
            File tempFile = new File("data/staff_temp.txt");

            BufferedReader reader = new BufferedReader(
                    new FileReader(inputFile));

            BufferedWriter writer = new BufferedWriter(
                    new FileWriter(tempFile));

            String line;
            boolean updated = false;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split(",", -1);

                if (data.length >= 7
                        && data[0].equalsIgnoreCase(staffId)) {

                    writer.write(data[0] + "," + clean(name) + ","
                            + clean(password) + "," + data[3] + ","
                            + clean(email) + "," + clean(phone) + ","
                            + data[6]);

                    updated = true;

                } else {
                    writer.write(line);
                }

                writer.newLine();
            }

            writer.close();
            reader.close();

            if (updated) {
                inputFile.delete();
                tempFile.renameTo(inputFile);

                staffName = name;

                JOptionPane.showMessageDialog(this,
                        "Profile updated successfully.");
            } else {
                tempFile.delete();

                JOptionPane.showMessageDialog(this,
                        "Staff record not found.");
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error updating staff profile.");
        }
    }

    // Generate customer ID
    private String generateCustomerId() {
        return "C" + String.format("%03d",
                countLines(CUSTOMER_FILE) + 1);
    }

    // Generate appointment ID
    private String generateAppointmentId() {
        return "A" + String.format("%03d",
                countLines(APPOINTMENT_FILE) + 1);
    }

    // Generate payment ID
    private String generatePaymentId() {
        return "P" + String.format("%03d",
                countLines(PAYMENT_FILE) + 1);
    }

    // Generate receipt ID
    private String generateReceiptId() {
        return "RC" + String.format("%03d",
                countLines(RECEIPT_FILE) + 1);
    }

    // Check if username already exists
    private boolean customerUsernameExists(String username) {

        for (int i = 0; i < customerModel.getRowCount(); i++) {

            if (customerModel.getValueAt(i, 2).toString()
                    .equalsIgnoreCase(username)) {

                return true;
            }
        }

        return false;
    }

    // Find row in table by value
    private int findRowByValue(DefaultTableModel model,
                               String value,
                               int column) {

        for (int i = 0; i < model.getRowCount(); i++) {

            if (model.getValueAt(i, column).toString()
                    .equalsIgnoreCase(value)) {

                return i;
            }
        }

        return -1;
    }

    // Count file lines for ID generation
    private int countLines(String fileName) {

        int count = 0;

        try {
            File file = new File(fileName);

            if (!file.exists()) {
                return 0;
            }

            BufferedReader br = new BufferedReader(
                    new FileReader(file));

            while (br.readLine() != null) {
                count++;
            }

            br.close();

        } catch (IOException e) {
            return 0;
        }

        return count;
    }

    // Create data folder and file if missing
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

    // Clean text before saving into CSV-style text files
    private String clean(String text) {

        return text.replace(",", " ")
                .replace("\n", " ")
                .replace("\r", " ")
                .trim();
    }

    // Clear customer form fields
    private void clearCustomerFields() {

        txtCustomerId.setText("");
        txtFullName.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
    }

    // ================= REUSABLE DESIGN METHODS =================

    // Used for centered form pages
    private JPanel wrapCard(JPanel card) {

        JPanel background = new JPanel(null);
        background.setBackground(MAIN_BLUE);

        card.setBounds(230, 30, 640, 520);

        background.add(card);
        return background;
    }

    // Main light-blue card
    private JPanel createBasePanel() {

        JPanel card = new JPanel(null);
        card.setBackground(PANEL_BLUE);
        card.setBorder(BorderFactory.createLineBorder(DARK_BLUE, 2));
        return card;
    }

    // Small form card for wide pages
    private JPanel createSmallCard() {

        JPanel card = new JPanel(null);
        card.setBackground(PANEL_BLUE);
        card.setBorder(BorderFactory.createLineBorder(DARK_BLUE, 2));
        return card;
    }

    // Wide page panel for table pages
    private JPanel createWidePanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(MAIN_BLUE);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 35, 30, 35));
        return panel;
    }

    // White table title
    private JLabel createTableTitle(String text) {

        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 22));
        label.setForeground(Color.WHITE);
        label.setBorder(BorderFactory.createEmptyBorder(5, 0, 15, 0));
        return label;
    }

    // Styled table
    private JTable createTable(DefaultTableModel model) {

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setGridColor(new Color(210, 220, 235));
        table.setSelectionBackground(new Color(200, 220, 245));

        table.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        table.getTableHeader().setBackground(PANEL_BLUE);
        table.getTableHeader().setForeground(
                new Color(20, 35, 60));

        return table;
    }

    // Blue title inside form cards
    private JLabel createTitle(String text) {

        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 24));
        label.setForeground(new Color(0, 40, 95));
        return label;
    }

    // Styled label
    private void addLabel(JPanel panel,
                          String text,
                          int x,
                          int y) {

        JLabel label = new JLabel(text);
        label.setBounds(x, y, 155, 30);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(20, 35, 60));

        panel.add(label);
    }

    // Normal text field
    private JTextField createTextField(int x, int y) {

        JTextField field = new JTextField();
        field.setBounds(x, y, 300, 32);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return field;
    }

    // Smaller text field for side forms
    private JTextField createSmallTextField(int x, int y) {

        JTextField field = new JTextField();
        field.setBounds(x, y, 185, 32);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return field;
    }

    // Styled button
    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(150, 35));
        button.setBorder(BorderFactory.createLineBorder(
                new Color(210, 230, 255), 1));

        return button;
    }
}