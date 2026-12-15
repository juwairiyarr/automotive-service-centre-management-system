package apu.asc.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CustomerDashboard extends JFrame {

    private String username;

    private DefaultTableModel requestTableModel;
    private DefaultTableModel appointmentTableModel;
    private DefaultTableModel paymentTableModel;
    private DefaultTableModel technicianFeedbackTableModel;

    private JComboBox<String> cmbService;
    private JTextArea txtServiceDetails;
    private JLabel lblEstimatedPrice;

    private final String REQUEST_FILE = "data/service_requests.txt";
    private final String SERVICE_FILE = "data/service_prices.txt";
    private final String FEEDBACK_FILE = "data/feedback.txt";
    private final String APPOINTMENT_FILE = "data/appointments.txt";
    private final String PAYMENT_FILE = "data/payments.txt";
    private final String RECEIPT_FILE = "data/receipts.txt";
    private final String CUSTOMER_FILE = "data/customers.txt";
    private final String STAFF_FILE = "data/staff.txt";

    private final Color MAIN_BLUE = new Color(85, 120, 170);
    private final Color PANEL_BLUE = new Color(170, 195, 225);
    private final Color DARK_BLUE = new Color(0, 70, 140);
    private final Color GREEN = new Color(39, 174, 96);
    private final Color RED = new Color(192, 57, 43);
    private final Color BUTTON_BLUE = new Color(0, 95, 180);

    public CustomerDashboard(String username) {
        this.username = username;

        setTitle("Customer Dashboard | " + username);
        setSize(1100, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        buildDashboard();
        refreshAllTables();

        // Show appointment reminder after the dashboard opens.
        SwingUtilities.invokeLater(() -> showAppointmentReminder());

        // Auto refresh keeps customer status updated when technician changes progress.
        startAutoRefreshTimer();
    }

    // ================= MAIN DASHBOARD =================
    private void buildDashboard() {
        setLayout(new BorderLayout());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(DARK_BLUE);
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel lblWelcome = new JLabel("Welcome, " + username + " | Customer");
        lblWelcome.setForeground(Color.WHITE);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 16));
        topBar.add(lblWelcome, BorderLayout.WEST);

        JButton btnLogout = createButton("Logout", RED);
        btnLogout.setPreferredSize(new Dimension(180, 40));
        topBar.add(btnLogout, BorderLayout.EAST);

        btnLogout.addActionListener(e -> {
            new CustomerLogin().setVisible(true);
            dispose();
        });

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabs.addTab("My Profile", createProfileTab());
        tabs.addTab("Submit Request", createServiceRequestTab());
        tabs.addTab("Request Status", createRequestStatusTab());
        tabs.addTab("Service History", createAppointmentTab());
        tabs.addTab("Payment / Receipt", createPaymentTab());
        tabs.addTab("Technician Feedback", createTechnicianFeedbackTab());
        tabs.addTab("Give Feedback", createFeedbackTab());

        add(topBar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }


    // ================= AUTO REFRESH / ACTIVITY TRACKING =================
    private void startAutoRefreshTimer() {

        /*
         * This timer refreshes customer tables every 5 seconds.
         * When Technician changes appointment status to In Progress or Completed,
         * the customer's Service History and Technician Feedback tabs update
         * from appointments.txt and feedback.txt automatically.
         */
        Timer refreshTimer = new Timer(5000, e -> refreshAllTables());
        refreshTimer.start();
    }

    // ================= PROFILE TAB =================
    private JPanel createProfileTab() {
        JPanel card = createBasePanel();

        JLabel title = createTitle("Edit My Profile");
        title.setBounds(90, 35, 460, 35);
        card.add(title);

        String[] customerData = getCustomerData();

        int labelX = 90;
        int fieldX = 260;

        addLabel(card, "Full Name:", labelX, 110);
        JTextField txtFullName = createTextField(fieldX, 110);
        if (customerData != null) txtFullName.setText(customerData[1]);
        card.add(txtFullName);

        addLabel(card, "Username:", labelX, 160);
        JTextField txtUsername = createTextField(fieldX, 160);
        txtUsername.setText(username);
        txtUsername.setEditable(false);
        card.add(txtUsername);

        addLabel(card, "Email:", labelX, 210);
        JTextField txtEmail = createTextField(fieldX, 210);
        if (customerData != null && customerData.length > 4) txtEmail.setText(customerData[4]);
        card.add(txtEmail);

        addLabel(card, "Phone:", labelX, 260);
        JTextField txtPhone = createTextField(fieldX, 260);
        if (customerData != null && customerData.length > 5) txtPhone.setText(customerData[5]);
        card.add(txtPhone);

        addLabel(card, "Password:", labelX, 310);
        JPasswordField txtPassword = new JPasswordField();
        txtPassword.setBounds(fieldX, 310, 300, 32);
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        if (customerData != null && customerData.length > 3) txtPassword.setText(customerData[3]);
        card.add(txtPassword);

        JButton btnUpdate = createButton("Update Profile", GREEN);
        btnUpdate.setBounds(320, 390, 190, 38);
        card.add(btnUpdate);

        btnUpdate.addActionListener(e -> updateCustomerProfile(
                txtFullName.getText().trim(),
                txtEmail.getText().trim(),
                txtPhone.getText().trim(),
                new String(txtPassword.getPassword()).trim()
        ));

        return wrapCard(card);
    }

    // ================= SERVICE REQUEST TAB =================
    private JPanel createServiceRequestTab() {
        JPanel card = createBasePanel();

        JLabel title = createTitle("Submit Service Request");
        title.setBounds(90, 25, 460, 35);
        card.add(title);

        int labelX = 90;
        int fieldX = 260;
        int fieldW = 300;

        addLabel(card, "Service Type:", labelX, 80);
        cmbService = new JComboBox<>();
        cmbService.setBounds(fieldX, 80, fieldW, 32);
        cmbService.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(cmbService);

        addLabel(card, "Service Details:", labelX, 125);
        txtServiceDetails = new JTextArea();
        txtServiceDetails.setEditable(false);
        txtServiceDetails.setLineWrap(true);
        txtServiceDetails.setWrapStyleWord(true);
        txtServiceDetails.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtServiceDetails.setBackground(new Color(235, 245, 255));

        JScrollPane detailScroll = new JScrollPane(txtServiceDetails);
        detailScroll.setBounds(fieldX, 125, fieldW, 60);
        card.add(detailScroll);

        addLabel(card, "Estimated Price:", labelX, 200);
        lblEstimatedPrice = new JLabel("RM 0.00");
        lblEstimatedPrice.setBounds(fieldX, 200, fieldW, 32);
        lblEstimatedPrice.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblEstimatedPrice.setForeground(DARK_BLUE);
        card.add(lblEstimatedPrice);

        addLabel(card, "Preferred Date:", labelX, 245);
        JTextField txtDate = createTextField(fieldX, 245);
        card.add(txtDate);

        addLabel(card, "Preferred Time:", labelX, 290);
        JTextField txtTime = createTextField(fieldX, 290);
        card.add(txtTime);

        addLabel(card, "Vehicle Number:", labelX, 335);
        JTextField txtVehicle = createTextField(fieldX, 335);
        card.add(txtVehicle);

        addLabel(card, "Vehicle Issue:", labelX, 380);
        JTextArea txtIssue = new JTextArea();
        txtIssue.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtIssue.setLineWrap(true);
        txtIssue.setWrapStyleWord(true);

        JScrollPane issueScroll = new JScrollPane(txtIssue);
        issueScroll.setBounds(fieldX, 380, fieldW, 65);
        card.add(issueScroll);

        JButton btnSubmit = createButton("Submit Request", GREEN);
        btnSubmit.setBounds(340, 465, 180, 35);
        card.add(btnSubmit);

        loadServicePackagesToCombo();
        cmbService.addActionListener(e -> updateServiceDetails());

        btnSubmit.addActionListener(e -> {
            if (cmbService.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "No service type available.");
                return;
            }

            String serviceType = cmbService.getSelectedItem().toString();
            String date = txtDate.getText().trim();
            String time = txtTime.getText().trim();
            String vehicle = txtVehicle.getText().trim();
            String issue = txtIssue.getText().trim();

            if (date.isEmpty() || time.isEmpty() || vehicle.isEmpty() || issue.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all service request fields.");
                return;
            }

            String requestId = generateRequestId();
            saveRequestToFile(requestId, serviceType, date, time, vehicle, issue, "Pending");

            JOptionPane.showMessageDialog(this, "Service request submitted successfully.");

            txtDate.setText("");
            txtTime.setText("");
            txtVehicle.setText("");
            txtIssue.setText("");

            refreshAllTables();
        });

        return wrapCard(card);
    }

    // ================= REQUEST STATUS TAB =================
    private JPanel createRequestStatusTab() {
        JPanel panel = createTablePanel();

        JLabel title = createTableTitle("My Service Request Status");
        panel.add(title, BorderLayout.NORTH);

        String[] columns = {"Request ID", "Service Type", "Date", "Time", "Vehicle No", "Issue", "Status"};
        requestTableModel = new DefaultTableModel(columns, 0);

        JTable table = createTable(requestTableModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(createRefreshPanel(), BorderLayout.SOUTH);

        return panel;
    }

    // ================= SERVICE HISTORY TAB =================
    private JPanel createAppointmentTab() {
        JPanel panel = createTablePanel();

        JLabel title = createTableTitle("My Service History / Appointments");
        panel.add(title, BorderLayout.NORTH);

        String[] columns = {"Appointment ID", "Service Type", "Date", "Time", "Vehicle No", "Technician", "Status"};
        appointmentTableModel = new DefaultTableModel(columns, 0);

        JTable table = createTable(appointmentTableModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(createRefreshPanel(), BorderLayout.SOUTH);

        return panel;
    }

    // ================= PAYMENT TAB =================
    private JPanel createPaymentTab() {
        JPanel panel = createTablePanel();

        JLabel title = createTableTitle("Payment History and Receipts");
        panel.add(title, BorderLayout.NORTH);

        String[] columns = {"Payment ID", "Appointment ID", "Amount", "Payment Method", "Status", "Date"};
        paymentTableModel = new DefaultTableModel(columns, 0);

        JTable table = createTable(paymentTableModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        buttonPanel.setBackground(MAIN_BLUE);

        JButton btnViewReceipt = createButton("View Receipt", BUTTON_BLUE);
        JButton btnRefresh = createButton("Refresh", GREEN);

        buttonPanel.add(btnViewReceipt);
        buttonPanel.add(btnRefresh);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        btnViewReceipt.addActionListener(e -> {
            int row = table.getSelectedRow();

            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select a payment to view receipt.");
                return;
            }

            String paymentId = paymentTableModel.getValueAt(row, 0).toString();
            viewReceipt(paymentId);
        });

        btnRefresh.addActionListener(e -> refreshAllTables());

        return panel;
    }

    // ================= TECHNICIAN FEEDBACK TAB =================
    private JPanel createTechnicianFeedbackTab() {
        JPanel panel = createTablePanel();

        JLabel title = createTableTitle("Technician Feedback / Service Notes");
        panel.add(title, BorderLayout.NORTH);

        /*
         * This tab shows messages/work notes written by technicians.
         * Long text is shown in two ways:
         * 1. The table shows each separate part.
         * 2. The details box at the bottom shows the FULL selected message.
         */
        String[] columns = {
                "Appointment ID",
                "Service Type",
                "Technician",
                "Status",
                "Work Performed",
                "Parts Remarks",
                "Service Notes",
                "Date"
        };

        technicianFeedbackTableModel = new DefaultTableModel(columns, 0);

        JTable table = createTable(technicianFeedbackTableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowHeight(42);

        // Wider columns + horizontal scroll allow customers to read long text better.
        table.getColumnModel().getColumn(0).setPreferredWidth(120);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(170);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(320);
        table.getColumnModel().getColumn(5).setPreferredWidth(360);
        table.getColumnModel().getColumn(6).setPreferredWidth(420);
        table.getColumnModel().getColumn(7).setPreferredWidth(160);

        JScrollPane tableScroll = new JScrollPane(
                table,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        // Full details area: customer can see the complete technician message here.
        JTextArea txtFullDetails = new JTextArea();
        txtFullDetails.setEditable(false);
        txtFullDetails.setLineWrap(true);
        txtFullDetails.setWrapStyleWord(true);
        txtFullDetails.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtFullDetails.setBackground(new Color(245, 250, 255));
        txtFullDetails.setText("Select a technician feedback row to view the full message here.");

        JScrollPane detailScroll = new JScrollPane(
                txtFullDetails,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        detailScroll.setBorder(BorderFactory.createTitledBorder("Full Technician Message"));
        detailScroll.setPreferredSize(new Dimension(1000, 150));

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(MAIN_BLUE);
        centerPanel.add(tableScroll, BorderLayout.CENTER);
        centerPanel.add(detailScroll, BorderLayout.SOUTH);

        panel.add(centerPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        buttonPanel.setBackground(MAIN_BLUE);

        JButton btnViewFull = createButton("View Full Notes", BUTTON_BLUE);
        JButton btnRefresh = createButton("Refresh", GREEN);

        buttonPanel.add(btnViewFull);
        buttonPanel.add(btnRefresh);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // When the customer selects a row, show the complete technician message below the table.
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();

                if (row >= 0) {
                    String fullText =
                            "Appointment ID: " + technicianFeedbackTableModel.getValueAt(row, 0) + "\n"
                                    + "Service Type: " + technicianFeedbackTableModel.getValueAt(row, 1) + "\n"
                                    + "Technician: " + technicianFeedbackTableModel.getValueAt(row, 2) + "\n"
                                    + "Status: " + technicianFeedbackTableModel.getValueAt(row, 3) + "\n"
                                    + "Date: " + technicianFeedbackTableModel.getValueAt(row, 7) + "\n\n"
                                    + "Work Performed:\n" + technicianFeedbackTableModel.getValueAt(row, 4) + "\n\n"
                                    + "Parts Remarks:\n" + technicianFeedbackTableModel.getValueAt(row, 5) + "\n\n"
                                    + "Service Notes / Technician Message:\n" + technicianFeedbackTableModel.getValueAt(row, 6);

                    txtFullDetails.setText(fullText);
                    txtFullDetails.setCaretPosition(0);
                }
            }
        });

        // Popup view for even easier reading.
        btnViewFull.addActionListener(e -> {
            int row = table.getSelectedRow();

            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select a technician feedback record first.");
                return;
            }

            JTextArea textArea = new JTextArea(txtFullDetails.getText());
            textArea.setEditable(false);
            textArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);

            JScrollPane noteScroll = new JScrollPane(textArea);
            noteScroll.setPreferredSize(new Dimension(620, 420));

            JOptionPane.showMessageDialog(
                    this,
                    noteScroll,
                    "Full Technician Service Notes",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        btnRefresh.addActionListener(e -> {
            loadTechnicianFeedbackFromFile();
            txtFullDetails.setText("Select a technician feedback row to view the full message here.");
        });

        return panel;
    }

    // ================= GIVE FEEDBACK TAB =================
    private JPanel createFeedbackTab() {
        JPanel card = createBasePanel();

        JLabel title = createTitle("Rate Completed Technician Service");
        title.setBounds(90, 35, 460, 35);
        card.add(title);

        int labelX = 90;
        int fieldX = 260;

        addLabel(card, "Completed Appointment:", labelX, 105);
        JComboBox<String> cmbCompletedAppointment = new JComboBox<>();
        cmbCompletedAppointment.setBounds(fieldX, 105, 300, 32);
        cmbCompletedAppointment.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(cmbCompletedAppointment);

        addLabel(card, "Technician:", labelX, 155);
        JTextField txtTechnician = createTextField(fieldX, 155);
        txtTechnician.setEditable(false);
        txtTechnician.setBackground(new Color(235, 245, 255));
        card.add(txtTechnician);

        addLabel(card, "Rating:", labelX, 205);
        JComboBox<Integer> cmbRating = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        cmbRating.setBounds(fieldX, 205, 300, 32);
        cmbRating.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(cmbRating);

        addLabel(card, "Comment:", labelX, 255);
        JTextArea txtComment = new JTextArea();
        txtComment.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtComment.setLineWrap(true);
        txtComment.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(txtComment);
        scroll.setBounds(fieldX, 255, 300, 100);
        card.add(scroll);

        JButton btnRefresh = createButton("Refresh List", BUTTON_BLUE);
        btnRefresh.setBounds(255, 405, 145, 35);
        card.add(btnRefresh);

        JButton btnSubmit = createButton("Submit Rating", GREEN);
        btnSubmit.setBounds(415, 405, 145, 35);
        card.add(btnSubmit);

        // Load completed appointments that are ready for customer rating.
        loadCompletedAppointmentsToCombo(cmbCompletedAppointment);

        cmbCompletedAppointment.addActionListener(e -> {
            String selected = (String) cmbCompletedAppointment.getSelectedItem();

            if (selected == null || selected.equals("No completed appointment available")) {
                txtTechnician.setText("");
                return;
            }

            String appointmentId = selected.split(" - ")[0];
            txtTechnician.setText(getTechnicianForAppointment(appointmentId));
        });

        btnRefresh.addActionListener(e -> {
            loadCompletedAppointmentsToCombo(cmbCompletedAppointment);
            txtComment.setText("");
        });

        btnSubmit.addActionListener(e -> {
            String selected = (String) cmbCompletedAppointment.getSelectedItem();

            if (selected == null || selected.equals("No completed appointment available")) {
                JOptionPane.showMessageDialog(this, "No completed appointment is available for rating.");
                return;
            }

            String appointmentId = selected.split(" - ")[0];
            String technician = txtTechnician.getText().trim();
            String comment = txtComment.getText().trim();
            int rating = (int) cmbRating.getSelectedItem();

            if (comment.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your comment.");
                return;
            }

            if (!isCompletedAppointmentBelongsToCustomer(appointmentId)) {
                JOptionPane.showMessageDialog(this, "You can only rate your own completed appointment.");
                return;
            }

            if (hasCustomerAlreadyRated(appointmentId)) {
                JOptionPane.showMessageDialog(this, "You have already rated this completed appointment.");
                return;
            }

            saveFeedback(appointmentId, technician, comment, rating);

            JOptionPane.showMessageDialog(this, "Technician rating submitted successfully.");
            txtComment.setText("");
            loadCompletedAppointmentsToCombo(cmbCompletedAppointment);
        });

        return wrapCard(card);
    }

    // ================= REFRESH DATA =================
    private void refreshAllTables() {
        loadRequestsFromFile();
        loadAppointmentsFromFile();
        loadPaymentsFromFile();
        loadTechnicianFeedbackFromFile();
    }

    private void loadRequestsFromFile() {
        if (requestTableModel == null) return;

        requestTableModel.setRowCount(0);

        try {
            prepareFile(REQUEST_FILE);
            BufferedReader br = new BufferedReader(new FileReader(REQUEST_FILE));
            String line;

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length >= 8 && data[1].equalsIgnoreCase(username)) {
                    requestTableModel.addRow(new Object[]{
                            data[0], data[2], data[3], data[4], data[5], data[6], data[7]
                    });
                }
            }

            br.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading service requests.");
        }
    }

    private void loadAppointmentsFromFile() {
        if (appointmentTableModel == null) return;

        appointmentTableModel.setRowCount(0);

        try {
            prepareFile(APPOINTMENT_FILE);
            BufferedReader br = new BufferedReader(new FileReader(APPOINTMENT_FILE));
            String line;

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length >= 10 && data[2].equalsIgnoreCase(username)) {
                    appointmentTableModel.addRow(new Object[]{
                            data[0], data[3], data[4], data[5], data[6], data[8], data[9]
                    });
                }
            }

            br.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading appointments.");
        }
    }

    private void loadPaymentsFromFile() {
        if (paymentTableModel == null) return;

        paymentTableModel.setRowCount(0);

        try {
            prepareFile(PAYMENT_FILE);
            BufferedReader br = new BufferedReader(new FileReader(PAYMENT_FILE));
            String line;

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length >= 6 && isAppointmentBelongsToCustomer(data[1])) {
                    paymentTableModel.addRow(new Object[]{
                            data[0], data[1], data[2], data[3], data[4], data[5]
                    });
                }
            }

            br.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading payment history.");
        }
    }

    private void loadTechnicianFeedbackFromFile() {
        if (technicianFeedbackTableModel == null) return;

        technicianFeedbackTableModel.setRowCount(0);

        try {
            prepareFile(FEEDBACK_FILE);

            BufferedReader br = new BufferedReader(new FileReader(FEEDBACK_FILE));
            String line;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split(",", -1);

                /*
                 * Technician feedback/work note format:
                 * TECHNICIAN,appointmentId,technicianId,status,workPerformed,partsRemarks,serviceNotes,date
                 *
                 * The customer should only see technician records for their own appointments.
                 */
                if (data.length >= 8 && data[0].equalsIgnoreCase("TECHNICIAN")) {
                    String appointmentId = data[1];

                    if (isAppointmentBelongsToCustomer(appointmentId)) {
                        technicianFeedbackTableModel.addRow(new Object[]{
                                data[1],                            // Appointment ID
                                getServiceTypeForAppointment(data[1]), // Service Type
                                getStaffNameById(data[2]) + " (" + data[2] + ")", // Technician name and ID
                                data[3],                            // Status
                                data[4],                            // Work Performed
                                data[5],                            // Parts Remarks
                                data[6],                            // Service Notes
                                data[7]                             // Date
                        });
                    }
                }
            }

            br.close();

            /*
             * Backup display:
             * If no TECHNICIAN record exists in feedback.txt yet, show the completed
             * appointment note from appointments.txt so the customer still sees service notes.
             */
            if (technicianFeedbackTableModel.getRowCount() == 0) {
                loadTechnicianNotesFromAppointmentFile();
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading technician feedback.");
        }
    }

    // Backup method used only when feedback.txt has no TECHNICIAN record yet.
    private void loadTechnicianNotesFromAppointmentFile() {
        try {
            prepareFile(APPOINTMENT_FILE);

            BufferedReader br = new BufferedReader(new FileReader(APPOINTMENT_FILE));
            String line;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split(",", -1);

                /*
                 * Appointment file format:
                 * appointmentId,requestId,customerUsername,serviceType,date,time,vehicleNo,issue,technician,status,notes
                 */
                if (data.length >= 11
                        && data[2].equalsIgnoreCase(username)
                        && data[9].equalsIgnoreCase("Completed")
                        && !data[10].trim().isEmpty()) {

                    technicianFeedbackTableModel.addRow(new Object[]{
                            data[0],
                            data[3],
                            data[8],
                            data[9],
                            data[10],
                            "-",
                            "Service completed. Please refer to work performed notes.",
                            data[4] + " " + data[5]
                    });
                }
            }

            br.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading appointment service notes.");
        }
    }


    // ================= APPOINTMENT REMINDER =================
    private void showAppointmentReminder() {
        StringBuilder reminder = new StringBuilder();

        try {
            prepareFile(APPOINTMENT_FILE);

            BufferedReader br = new BufferedReader(new FileReader(APPOINTMENT_FILE));
            String line;

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);

                /*
                 * Appointment file format used in this system:
                 * appointmentId, requestId, customerUsername, serviceType,
                 * date, time, vehicleNo, issue, technician, status, notes
                 */
                if (data.length >= 10
                        && data[2].equalsIgnoreCase(username)
                        && (data[9].equalsIgnoreCase("Scheduled")
                        || data[9].equalsIgnoreCase("In Progress"))) {

                    reminder.append("Appointment ID: ").append(data[0]).append("\n")
                            .append("Service Type: ").append(data[3]).append("\n")
                            .append("Date: ").append(data[4]).append("\n")
                            .append("Time: ").append(data[5]).append("\n")
                            .append("Vehicle No: ").append(data[6]).append("\n")
                            .append("Technician: ").append(data[8]).append("\n")
                            .append("Status: ").append(data[9]).append("\n\n");
                }
            }

            br.close();

            if (reminder.length() > 0) {
                JTextArea textArea = new JTextArea(
                        "You have the following appointment reminder(s):\n\n"
                                + reminder
                );

                textArea.setEditable(false);
                textArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                textArea.setLineWrap(true);
                textArea.setWrapStyleWord(true);

                JOptionPane.showMessageDialog(
                        this,
                        new JScrollPane(textArea),
                        "Appointment Reminder",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading appointment reminder.");
        }
    }

    // ================= COMPLETED APPOINTMENT RATING METHODS =================
    private void loadCompletedAppointmentsToCombo(JComboBox<String> comboBox) {
        comboBox.removeAllItems();

        try {
            prepareFile(APPOINTMENT_FILE);

            BufferedReader br = new BufferedReader(new FileReader(APPOINTMENT_FILE));
            String line;
            boolean found = false;

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length >= 10
                        && data[2].equalsIgnoreCase(username)
                        && data[9].equalsIgnoreCase("Completed")
                        && !hasCustomerAlreadyRated(data[0])) {

                    comboBox.addItem(data[0] + " - " + data[3] + " - " + data[4]);
                    found = true;
                }
            }

            br.close();

            if (!found) {
                comboBox.addItem("No completed appointment available");
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading completed appointments.");
        }
    }

    private String getTechnicianForAppointment(String appointmentId) {
        try {
            prepareFile(APPOINTMENT_FILE);

            BufferedReader br = new BufferedReader(new FileReader(APPOINTMENT_FILE));
            String line;

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length >= 10
                        && data[0].equalsIgnoreCase(appointmentId)
                        && data[2].equalsIgnoreCase(username)) {
                    br.close();
                    return data[8];
                }
            }

            br.close();

        } catch (IOException e) {
            return "";
        }

        return "";
    }

    // Gets the service type for an appointment so the technician feedback table is clear.
    private String getServiceTypeForAppointment(String appointmentId) {
        try {
            prepareFile(APPOINTMENT_FILE);

            BufferedReader br = new BufferedReader(new FileReader(APPOINTMENT_FILE));
            String line;

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length >= 10
                        && data[0].equalsIgnoreCase(appointmentId)
                        && data[2].equalsIgnoreCase(username)) {
                    br.close();
                    return data[3];
                }
            }

            br.close();

        } catch (IOException e) {
            return "";
        }

        return "";
    }

    private boolean hasCustomerAlreadyRated(String appointmentId) {
        try {
            prepareFile(FEEDBACK_FILE);

            BufferedReader br = new BufferedReader(new FileReader(FEEDBACK_FILE));
            String line;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split(",", -1);

                /*
                 * New customer feedback format:
                 * CUSTOMER,appointmentId,customerUsername,technician,rating,comment,date
                 */
                if (data.length >= 7
                        && data[0].equalsIgnoreCase("CUSTOMER")
                        && data[1].equalsIgnoreCase(appointmentId)
                        && data[2].equalsIgnoreCase(username)) {
                    br.close();
                    return true;
                }

                /*
                 * Old customer feedback format support:
                 * appointmentId,username,technician,rating,comment,date
                 */
                if (data.length >= 6
                        && !data[0].equalsIgnoreCase("TECHNICIAN")
                        && data[0].equalsIgnoreCase(appointmentId)
                        && data[1].equalsIgnoreCase(username)) {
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

    // ================= PROFILE FILE HANDLING =================
    private String[] getCustomerData() {
        try {
            prepareFile(CUSTOMER_FILE);
            BufferedReader br = new BufferedReader(new FileReader(CUSTOMER_FILE));
            String line;

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length >= 6 && data[2].equalsIgnoreCase(username)) {
                    br.close();
                    return data;
                }
            }

            br.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading customer data.");
        }

        return null;
    }

    private void updateCustomerProfile(String fullName, String email, String phone, String password) {
        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all profile fields.");
            return;
        }

        try {
            prepareFile(CUSTOMER_FILE);

            File inputFile = new File(CUSTOMER_FILE);
            File tempFile = new File("data/customers_temp.txt");

            BufferedReader reader = new BufferedReader(new FileReader(inputFile));
            BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile));

            String line;
            boolean updated = false;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length >= 6 && data[2].equalsIgnoreCase(username)) {
                    writer.write(data[0] + "," + clean(fullName) + "," + data[2] + ","
                            + clean(password) + "," + clean(email) + "," + clean(phone));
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
                JOptionPane.showMessageDialog(this, "Profile updated successfully.");
            } else {
                tempFile.delete();
                JOptionPane.showMessageDialog(this, "Customer record not found.");
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error updating profile.");
        }
    }

    // ================= REQUEST FILE HANDLING =================
    private void saveRequestToFile(String requestId, String serviceType,
                                   String date, String time, String vehicle,
                                   String issue, String status) {
        try {
            prepareFile(REQUEST_FILE);

            BufferedWriter bw = new BufferedWriter(new FileWriter(REQUEST_FILE, true));

            bw.write(requestId + "," + username + "," + clean(serviceType) + ","
                    + clean(date) + "," + clean(time) + "," + clean(vehicle) + ","
                    + clean(issue) + "," + status);

            bw.newLine();
            bw.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving service request.");
        }
    }

    private String generateRequestId() {
        int count = 0;

        try {
            prepareFile(REQUEST_FILE);
            BufferedReader br = new BufferedReader(new FileReader(REQUEST_FILE));

            while (br.readLine() != null) count++;

            br.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error generating request ID.");
        }

        return String.format("R%03d", count + 1);
    }

    // ================= SERVICE PRICE HANDLING =================
    private void loadServicePackagesToCombo() {
        try {
            prepareFile(SERVICE_FILE);
            File file = new File(SERVICE_FILE);

            if (file.length() == 0) {
                BufferedWriter bw = new BufferedWriter(new FileWriter(file));

                bw.write("Normal Service|250|Engine oil change, oil filter replacement, tyre pressure check, and basic inspection");
                bw.newLine();
                bw.write("Major Service|500|Full vehicle inspection, engine oil change, filters, brake check, coolant check, and complete safety check");
                bw.newLine();

                bw.close();
            }

            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;

            cmbService.removeAllItems();

            while ((line = br.readLine()) != null) {
                String[] data = line.split("\\|", -1);

                if (data.length >= 3) {
                    cmbService.addItem(data[0]);
                }
            }

            br.close();
            updateServiceDetails();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading service packages.");
        }
    }

    private void updateServiceDetails() {
        if (cmbService.getSelectedItem() == null) return;

        String selectedService = cmbService.getSelectedItem().toString();

        try {
            prepareFile(SERVICE_FILE);
            BufferedReader br = new BufferedReader(new FileReader(SERVICE_FILE));
            String line;

            while ((line = br.readLine()) != null) {
                String[] data = line.split("\\|", -1);

                if (data.length >= 3 && data[0].equalsIgnoreCase(selectedService)) {
                    lblEstimatedPrice.setText("RM " + data[1]);
                    txtServiceDetails.setText(data[2]);
                    br.close();
                    return;
                }
            }

            br.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error showing service details.");
        }
    }

    // ================= PAYMENT / RECEIPT METHODS =================
    private boolean isAppointmentBelongsToCustomer(String appointmentId) {
        try {
            prepareFile(APPOINTMENT_FILE);
            BufferedReader br = new BufferedReader(new FileReader(APPOINTMENT_FILE));
            String line;

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length >= 3
                        && data[0].equalsIgnoreCase(appointmentId)
                        && data[2].equalsIgnoreCase(username)) {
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

    private boolean isCompletedAppointmentBelongsToCustomer(String appointmentId) {
        try {
            prepareFile(APPOINTMENT_FILE);
            BufferedReader br = new BufferedReader(new FileReader(APPOINTMENT_FILE));
            String line;

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length >= 10
                        && data[0].equalsIgnoreCase(appointmentId)
                        && data[2].equalsIgnoreCase(username)
                        && data[9].equalsIgnoreCase("Completed")) {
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

    private void viewReceipt(String paymentId) {
        try {
            prepareFile(RECEIPT_FILE);

            BufferedReader br = new BufferedReader(new FileReader(RECEIPT_FILE));
            String line;
            String receiptDetails = "";

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length >= 6 && data[1].equalsIgnoreCase(paymentId)) {
                    receiptDetails =
                            "============= RECEIPT =============\n\n"
                                    + "Receipt ID: " + data[0] + "\n"
                                    + "Payment ID: " + data[1] + "\n"
                                    + "Appointment ID: " + data[2] + "\n"
                                    + "Amount: RM " + data[3] + "\n"
                                    + "Payment Method: " + data[4] + "\n"
                                    + "Date: " + data[5] + "\n\n"
                                    + "===================================\n"
                                    + "Thank you for your payment.\n"
                                    + "===================================";
                    break;
                }
            }

            br.close();

            if (!receiptDetails.isEmpty()) {
                JTextArea textArea = new JTextArea(receiptDetails);
                textArea.setEditable(false);
                textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

                JOptionPane.showMessageDialog(this, new JScrollPane(textArea),
                        "Receipt Details", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Receipt not found.");
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading receipt.");
        }
    }

    // ================= FEEDBACK FILE HANDLING =================
    private void saveFeedback(String appointmentId, String technician, String comment, int rating) {
        try {
            prepareFile(FEEDBACK_FILE);

            BufferedWriter bw = new BufferedWriter(new FileWriter(FEEDBACK_FILE, true));

            String feedbackDate = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

            /*
             * Customer feedback format:
             * CUSTOMER,appointmentId,customerUsername,technicianId,rating,comment,date
             *
             * IMPORTANT:
             * Only the technician ID is saved here.
             * This makes ManagerDashboard technician ranking accurate and easy to calculate.
             */
            String technicianId = extractTechnicianId(technician);

            bw.write("CUSTOMER," + appointmentId + "," + username + "," + technicianId + ","
                    + rating + "," + clean(comment) + "," + feedbackDate);

            bw.newLine();
            bw.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving feedback.");
        }
    }

    // Extract technician ID from text such as "T001 - David" or "David (T001)"
    private String extractTechnicianId(String technician) {
        if (technician == null) {
            return "";
        }

        technician = technician.trim();

        if (technician.contains(" - ")) {
            return technician.split(" - ")[0].trim();
        }

        int open = technician.lastIndexOf("(");
        int close = technician.lastIndexOf(")");

        if (open >= 0 && close > open) {
            return technician.substring(open + 1, close).trim();
        }

        return technician;
    }

    // Get staff name from staff.txt using staff ID
    private String getStaffNameById(String staffId) {
        try {
            prepareFile(STAFF_FILE);

            BufferedReader br = new BufferedReader(new FileReader(STAFF_FILE));
            String line;

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);

                // staff.txt format: staffId,name,password,role,email,phone,salary
                if (data.length >= 2 && data[0].equalsIgnoreCase(staffId)) {
                    br.close();
                    return data[1];
                }
            }

            br.close();

        } catch (IOException e) {
            return staffId;
        }

        return staffId;
    }

    // ================= GENERAL FILE METHODS =================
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

    private String clean(String text) {
        return text.replace(",", " ")
                .replace("\n", " ")
                .replace("\r", " ")
                .trim();
    }

    // ================= REUSABLE DESIGN METHODS =================
    private JPanel wrapCard(JPanel card) {
        JPanel background = new JPanel(null);
        background.setBackground(MAIN_BLUE);

        card.setBounds(230, 30, 640, 520);

        background.add(card);
        return background;
    }

    private JPanel createBasePanel() {
        JPanel card = new JPanel(null);
        card.setBackground(PANEL_BLUE);
        card.setBorder(BorderFactory.createLineBorder(DARK_BLUE, 2));
        return card;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(MAIN_BLUE);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 35, 30, 35));
        return panel;
    }

    private JLabel createTableTitle(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 22));
        label.setForeground(Color.WHITE);
        label.setBorder(BorderFactory.createEmptyBorder(5, 0, 15, 0));
        return label;
    }

    private JPanel createRefreshPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        buttonPanel.setBackground(MAIN_BLUE);

        JButton btnRefresh = createButton("Refresh", GREEN);
        btnRefresh.addActionListener(e -> refreshAllTables());

        buttonPanel.add(btnRefresh);
        return buttonPanel;
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setGridColor(new Color(210, 220, 235));
        table.setSelectionBackground(new Color(200, 220, 245));

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(PANEL_BLUE);
        table.getTableHeader().setForeground(new Color(20, 35, 60));

        return table;
    }

    private JLabel createTitle(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 24));
        label.setForeground(new Color(0, 40, 95));
        return label;
    }

    private void addLabel(JPanel panel, String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setBounds(x, y, 150, 30);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(20, 35, 60));
        panel.add(label);
    }

    private JTextField createTextField(int x, int y) {
        JTextField field = new JTextField();
        field.setBounds(x, y, 300, 32);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return field;
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(150, 35));
        button.setBorder(BorderFactory.createLineBorder(new Color(210, 230, 255), 1));
        return button;
    }
}