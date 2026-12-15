package apu.asc.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TechnicianDashboard extends JFrame {

    // ================= LOGGED-IN TECHNICIAN DATA =================
    private String technicianId;
    private String technicianName;

    // ================= TABLE MODEL =================
    private DefaultTableModel appointmentModel;

    // ================= PROFILE FIELDS =================
    private JTextField txtName;
    private JTextField txtEmail;
    private JTextField txtPhone;
    private JPasswordField txtPassword;

    // ================= SERVICE WORK FIELDS =================
    private JComboBox<String> cmbWorkAppointment;
    private JTextArea txtWorkPerformed;
    private JTextArea txtPartsRemarks;
    private JTextArea txtServiceNotes;

    // ================= TEXT FILE PATHS =================
    private final String APPOINTMENT_FILE = "data/appointments.txt";
    private final String STAFF_FILE = "data/staff.txt";
    private final String FEEDBACK_FILE = "data/feedback.txt";

    // ================= THEME COLOURS =================
    private final Color MAIN_BLUE = new Color(85, 120, 170);
    private final Color PANEL_BLUE = new Color(170, 195, 225);
    private final Color DARK_BLUE = new Color(0, 70, 140);
    private final Color GREEN = new Color(39, 174, 96);
    private final Color RED = new Color(192, 57, 43);
    private final Color BUTTON_BLUE = new Color(0, 95, 180);
    private final Color PURPLE = new Color(110, 25, 150);

    // ================= CONSTRUCTOR =================
    public TechnicianDashboard(String technicianId) {
        this.technicianId = technicianId;
        this.technicianName = getTechnicianName(technicianId);

        setTitle("Technician Dashboard | " + technicianId);
        setSize(1100, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        buildDashboard();
    }

    // ================= MAIN DASHBOARD =================
    private void buildDashboard() {
        setLayout(new BorderLayout());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(DARK_BLUE);
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel lblWelcome = new JLabel("Welcome, " + technicianId + " | " + technicianName);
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

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabs.addTab("My Profile", createProfileTab());
        tabs.addTab("Assigned Appointments", createAppointmentTab());
        tabs.addTab("Service Work", createServiceWorkTab());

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

        addLabel(card, "Technician ID:", labelX, 115);
        JTextField txtId = createTextField(fieldX, 115);
        txtId.setText(technicianId);
        txtId.setEditable(false);
        card.add(txtId);

        addLabel(card, "Full Name:", labelX, 165);
        txtName = createTextField(fieldX, 165);
        card.add(txtName);

        addLabel(card, "Email:", labelX, 215);
        txtEmail = createTextField(fieldX, 215);
        card.add(txtEmail);

        addLabel(card, "Phone:", labelX, 265);
        txtPhone = createTextField(fieldX, 265);
        card.add(txtPhone);

        addLabel(card, "Password:", labelX, 315);
        txtPassword = new JPasswordField();
        txtPassword.setBounds(fieldX, 315, 300, 32);
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(txtPassword);

        // Load technician details from staff.txt
        loadTechnicianProfile();

        JButton btnUpdate = createButton("Update Profile", GREEN);
        btnUpdate.setBounds(320, 395, 190, 38);
        card.add(btnUpdate);

        // Save profile changes into staff.txt
        btnUpdate.addActionListener(e -> updateTechnicianProfile());

        return wrapCard(card);
    }

    // ================= ASSIGNED APPOINTMENTS TAB =================
    private JPanel createAppointmentTab() {
        JPanel panel = createWidePanel();

        JLabel title = createTableTitle("Assigned Appointments and Customer Details");
        panel.add(title, BorderLayout.NORTH);

        /*
         * This table shows all appointments assigned to the logged-in technician.
         * The technician can select an appointment and click "Start Work".
         * After clicking Start Work, the appointment status is updated in appointments.txt.
         * Because CustomerDashboard and CounterStaffDashboard also read appointments.txt,
         * they can track the appointment as "In Progress" after refresh/auto-refresh.
         */
        String[] columns = {
                "Appointment ID",
                "Customer",
                "Service",
                "Date",
                "Time",
                "Vehicle",
                "Issue",
                "Technician",
                "Status",
                "Service Notes"
        };

        appointmentModel = new DefaultTableModel(columns, 0);
        JTable table = createTable(appointmentModel);

        // Make table readable with horizontal scroll.
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.getColumnModel().getColumn(0).setPreferredWidth(140);
        table.getColumnModel().getColumn(1).setPreferredWidth(130);
        table.getColumnModel().getColumn(2).setPreferredWidth(160);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);
        table.getColumnModel().getColumn(5).setPreferredWidth(150);
        table.getColumnModel().getColumn(6).setPreferredWidth(260);
        table.getColumnModel().getColumn(7).setPreferredWidth(170);
        table.getColumnModel().getColumn(8).setPreferredWidth(120);
        table.getColumnModel().getColumn(9).setPreferredWidth(420);

        JScrollPane scroll = new JScrollPane(
                table,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        panel.add(scroll, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        buttonPanel.setBackground(MAIN_BLUE);

        JButton btnStartWork = createButton("Start Work", BUTTON_BLUE);
        JButton btnViewDetails = createButton("View Details", GREEN);
        JButton btnRefresh = createButton("Refresh", PURPLE);

        buttonPanel.add(btnStartWork);
        buttonPanel.add(btnViewDetails);
        buttonPanel.add(btnRefresh);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        loadAssignedAppointments();

        /*
         * Start Work button:
         * - Technician selects one assigned appointment.
         * - System changes its status to In Progress.
         * - The updated status is saved into appointments.txt.
         * - Counter staff and customer dashboards will see the update from the same file.
         */
        btnStartWork.addActionListener(e -> startSelectedAppointmentWork(table));

        // View full details popup so long issue/notes are not cut off in the table.
        btnViewDetails.addActionListener(e -> showSelectedAppointmentDetails(table));

        // Double-click can also show full appointment details.
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    showSelectedAppointmentDetails(table);
                }
            }
        });

        btnRefresh.addActionListener(e -> {
            loadAssignedAppointments();
            loadWorkAppointmentCombo();
        });

        return panel;
    }

    /*
     * Starts work for the selected appointment directly from the Assigned Appointments tab.
     * This is useful because technician can quickly mark an appointment as In Progress
     * without filling in full completion notes yet.
     */
    private void startSelectedAppointmentWork(JTable table) {
        int selectedRow = table.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an appointment to start work.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        String appointmentId = appointmentModel.getValueAt(modelRow, 0).toString();
        String currentStatus = appointmentModel.getValueAt(modelRow, 8).toString();

        if (currentStatus.equalsIgnoreCase("Completed")) {
            JOptionPane.showMessageDialog(this, "This appointment is already completed.");
            return;
        }

        if (currentStatus.equalsIgnoreCase("In Progress")) {
            JOptionPane.showMessageDialog(this, "This appointment is already In Progress.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Start work for Appointment " + appointmentId + "?\n"
                        + "The status will be changed to In Progress for Customer and Counter Staff.",
                "Confirm Start Work",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String startNote = "Technician started the service work.";

        // Update the shared appointment file so the whole system can track the status.
        updateAppointmentRecord(appointmentId, "In Progress", startNote);

        // Save this action into feedback.txt as technician work history for manager monitoring.
        saveTechnicianRecord(appointmentId, "In Progress", "Work started", "-", startNote);

        JOptionPane.showMessageDialog(
                this,
                "Appointment status updated to In Progress.\n"
                        + "Customer and Counter Staff can now track this update."
        );

        loadAssignedAppointments();
        loadWorkAppointmentCombo();
    }

    /*
     * Shows complete appointment information in a popup.
     * This avoids the problem where long issue or service notes are hidden in the table.
     */
    private void showSelectedAppointmentDetails(JTable table) {
        int selectedRow = table.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an appointment to view details.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        String details =
                "Appointment ID: " + appointmentModel.getValueAt(modelRow, 0) + "\n"
                + "Customer: " + appointmentModel.getValueAt(modelRow, 1) + "\n"
                + "Service: " + appointmentModel.getValueAt(modelRow, 2) + "\n"
                + "Date: " + appointmentModel.getValueAt(modelRow, 3) + "\n"
                + "Time: " + appointmentModel.getValueAt(modelRow, 4) + "\n"
                + "Vehicle: " + appointmentModel.getValueAt(modelRow, 5) + "\n"
                + "Technician: " + appointmentModel.getValueAt(modelRow, 7) + "\n"
                + "Status: " + appointmentModel.getValueAt(modelRow, 8) + "\n\n"
                + "Customer Issue:\n" + appointmentModel.getValueAt(modelRow, 6) + "\n\n"
                + "Service Notes:\n" + appointmentModel.getValueAt(modelRow, 9);

        JTextArea textArea = new JTextArea(details);
        textArea.setEditable(false);
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 400));

        JOptionPane.showMessageDialog(
                this,
                scrollPane,
                "Full Appointment Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ================= SERVICE WORK TAB =================
    private JPanel createServiceWorkTab() {
        JPanel card = createBasePanel();

        JLabel title = createTitle("Service Work Update");
        title.setBounds(90, 25, 460, 35);
        card.add(title);

        int labelX = 75;
        int fieldX = 245;
        int fieldW = 320;

        addLabel(card, "Appointment:", labelX, 80);
        cmbWorkAppointment = new JComboBox<>();
        cmbWorkAppointment.setBounds(fieldX, 80, fieldW, 32);
        cmbWorkAppointment.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(cmbWorkAppointment);

        addLabel(card, "Work Performed:", labelX, 130);
        txtWorkPerformed = createTextArea();
        JScrollPane workScroll = new JScrollPane(txtWorkPerformed);
        workScroll.setBounds(fieldX, 130, fieldW, 70);
        card.add(workScroll);

        addLabel(card, "Parts / Remarks:", labelX, 220);
        txtPartsRemarks = createTextArea();
        JScrollPane partsScroll = new JScrollPane(txtPartsRemarks);
        partsScroll.setBounds(fieldX, 220, fieldW, 70);
        card.add(partsScroll);

        addLabel(card, "Service Notes:", labelX, 310);
        txtServiceNotes = createTextArea();
        JScrollPane notesScroll = new JScrollPane(txtServiceNotes);
        notesScroll.setBounds(fieldX, 310, fieldW, 70);
        card.add(notesScroll);

        JButton btnSaveProgress = createButton("Save Work Update", BUTTON_BLUE);
        btnSaveProgress.setBounds(235, 425, 170, 38);
        card.add(btnSaveProgress);

        JButton btnComplete = createButton("Complete Service", GREEN);
        btnComplete.setBounds(425, 425, 170, 38);
        card.add(btnComplete);

        // Load assigned unfinished appointments into combo box
        loadWorkAppointmentCombo();

        // Save update as In Progress
        btnSaveProgress.addActionListener(e -> saveWorkUpdate());

        // Save update and mark service as Completed
        btnComplete.addActionListener(e -> completeService());

        return wrapCard(card);
    }

    // ================= LOAD APPOINTMENTS =================
    private void loadAssignedAppointments() {
        if (appointmentModel == null) {
            return;
        }

        appointmentModel.setRowCount(0);

        try {
            prepareFile(APPOINTMENT_FILE);

            BufferedReader br = new BufferedReader(new FileReader(APPOINTMENT_FILE));
            String line;

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);

                /*
                 * appointments.txt format:
                 * 0 appointmentId
                 * 1 requestId       -> hidden from technician
                 * 2 customerUsername
                 * 3 serviceType
                 * 4 date
                 * 5 time
                 * 6 vehicleNo
                 * 7 issue
                 * 8 technician
                 * 9 status
                 * 10 serviceNotes
                 */
                if (data.length >= 10 && data[8].startsWith(technicianId)) {
                    String notes = "";

                    if (data.length >= 11) {
                        notes = data[10];
                    }

                    appointmentModel.addRow(new Object[]{
                            data[0],  // Appointment ID
                            data[2],  // Customer
                            data[3],  // Service
                            data[4],  // Date
                            data[5],  // Time
                            data[6],  // Vehicle
                            data[7],  // Issue
                            data[8],  // Technician
                            data[9],  // Status
                            notes     // Service Notes
                    });
                }
            }

            br.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading assigned appointments.");
        }
    }

    // Load only non-completed appointments into Service Work combo box
    private void loadWorkAppointmentCombo() {
        if (cmbWorkAppointment == null) {
            return;
        }

        cmbWorkAppointment.removeAllItems();

        try {
            prepareFile(APPOINTMENT_FILE);

            BufferedReader br = new BufferedReader(new FileReader(APPOINTMENT_FILE));
            String line;

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length >= 10
                        && data[8].startsWith(technicianId)
                        && !data[9].equalsIgnoreCase("Completed")) {

                    cmbWorkAppointment.addItem(data[0] + " - " + data[2] + " - " + data[3]);
                }
            }

            br.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading work appointments.");
        }
    }

    // ================= WORK UPDATE FUNCTIONS =================
    private void saveWorkUpdate() {
        if (cmbWorkAppointment.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select an appointment.");
            return;
        }

        String appointmentId = getSelectedAppointmentId();
        String work = txtWorkPerformed.getText().trim();
        String parts = txtPartsRemarks.getText().trim();
        String notes = txtServiceNotes.getText().trim();

        if (work.isEmpty() || notes.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter work performed and service notes.");
            return;
        }

        String finalNotes =
                "Work Performed: " + work
                        + " | Parts/Remarks: " + parts
                        + " | Service Notes: " + notes;

        updateAppointmentRecord(appointmentId, "In Progress", finalNotes);
        saveTechnicianRecord(appointmentId, "In Progress", work, parts, notes);

        JOptionPane.showMessageDialog(this,
                "Work update saved successfully.\nAppointment status changed to In Progress.");

        clearWorkFields();
        loadAssignedAppointments();
        loadWorkAppointmentCombo();
    }

    private void completeService() {
        if (cmbWorkAppointment.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select an appointment.");
            return;
        }

        String appointmentId = getSelectedAppointmentId();
        String work = txtWorkPerformed.getText().trim();
        String parts = txtPartsRemarks.getText().trim();
        String notes = txtServiceNotes.getText().trim();

        if (work.isEmpty() || notes.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter work performed and service notes before completing service.");
            return;
        }

        String finalNotes =
                "Work Performed: " + work
                        + " | Parts/Remarks: " + parts
                        + " | Service Notes: " + notes;

        updateAppointmentRecord(appointmentId, "Completed", finalNotes);
        saveTechnicianRecord(appointmentId, "Completed", work, parts, notes);

        JOptionPane.showMessageDialog(this,
                "Service completed successfully.\nCustomer and Counter Staff can now see Completed status.");

        clearWorkFields();
        loadAssignedAppointments();
        loadWorkAppointmentCombo();
    }

    /*
     * This updates appointments.txt.
     * CustomerDashboard and CounterStaffDashboard also read appointments.txt,
     * so updated status appears in both dashboards.
     */
    private void updateAppointmentRecord(String appointmentId, String status, String notes) {
        try {
            prepareFile(APPOINTMENT_FILE);

            File inputFile = new File(APPOINTMENT_FILE);
            File tempFile = new File("data/appointments_temp.txt");

            BufferedReader reader = new BufferedReader(new FileReader(inputFile));
            BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile));

            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length >= 10
                        && data[0].equalsIgnoreCase(appointmentId)
                        && data[8].startsWith(technicianId)) {

                    writer.write(data[0] + "," + data[1] + "," + data[2] + ","
                            + data[3] + "," + data[4] + "," + data[5] + ","
                            + data[6] + "," + data[7] + "," + data[8] + ","
                            + status + "," + clean(notes));

                } else {
                    writer.write(line);
                }

                writer.newLine();
            }

            reader.close();
            writer.close();

            inputFile.delete();
            tempFile.renameTo(inputFile);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error updating appointment record.");
        }
    }

    // Save technician work history into feedback.txt for manager monitoring
    private void saveTechnicianRecord(String appointmentId, String status,
                                      String work, String parts, String notes) {
        try {
            prepareFile(FEEDBACK_FILE);

            BufferedWriter bw = new BufferedWriter(new FileWriter(FEEDBACK_FILE, true));

            String date = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

            /*
             * IMPORTANT:
             * This exact format is used by ManagerDashboard to show technician feedback
             * and calculate technician ranking.
             *
             * Format:
             * TECHNICIAN,appointmentId,technicianId,status,workPerformed,partsRemarks,serviceNotes,date
             */
            bw.write("TECHNICIAN," + appointmentId + "," + technicianId + ","
                    + clean(status) + "," + clean(work) + ","
                    + clean(parts) + "," + clean(notes) + "," + date);

            bw.newLine();
            bw.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving technician work record.");
        }
    }

    private String getSelectedAppointmentId() {
        String selected = cmbWorkAppointment.getSelectedItem().toString();
        return selected.split(" - ")[0].trim();
    }

    private void clearWorkFields() {
        txtWorkPerformed.setText("");
        txtPartsRemarks.setText("");
        txtServiceNotes.setText("");
    }

    // ================= PROFILE FUNCTIONS =================
    private void loadTechnicianProfile() {
        try {
            prepareFile(STAFF_FILE);

            BufferedReader br = new BufferedReader(new FileReader(STAFF_FILE));
            String line;

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);

                // staffId, name, password, role, email, phone, salary
                if (data.length >= 6 && data[0].equalsIgnoreCase(technicianId)) {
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
            JOptionPane.showMessageDialog(this, "Error loading technician profile.");
        }
    }

    private void updateTechnicianProfile() {
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all profile fields.");
            return;
        }

        try {
            prepareFile(STAFF_FILE);

            File inputFile = new File(STAFF_FILE);
            File tempFile = new File("data/staff_temp.txt");

            BufferedReader reader = new BufferedReader(new FileReader(inputFile));
            BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile));

            String line;
            boolean updated = false;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length >= 7 && data[0].equalsIgnoreCase(technicianId)) {
                    writer.write(data[0] + "," + clean(name) + "," + clean(password) + ","
                            + data[3] + "," + clean(email) + "," + clean(phone) + "," + data[6]);
                    updated = true;
                } else {
                    writer.write(line);
                }

                writer.newLine();
            }

            reader.close();
            writer.close();

            if (updated) {
                inputFile.delete();
                tempFile.renameTo(inputFile);
                technicianName = name;
                JOptionPane.showMessageDialog(this, "Profile updated successfully.");
            } else {
                tempFile.delete();
                JOptionPane.showMessageDialog(this, "Technician record not found.");
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error updating technician profile.");
        }
    }

    private String getTechnicianName(String id) {
        try {
            prepareFile(STAFF_FILE);

            BufferedReader br = new BufferedReader(new FileReader(STAFF_FILE));
            String line;

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length >= 2 && data[0].equalsIgnoreCase(id)) {
                    br.close();
                    return data[1];
                }
            }

            br.close();

        } catch (IOException e) {
            return "Technician";
        }

        return "Technician";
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

    // ================= DESIGN METHODS =================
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

    private JPanel createWidePanel() {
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

    private JLabel createTitle(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 24));
        label.setForeground(new Color(0, 40, 95));
        return label;
    }

    private void addLabel(JPanel panel, String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setBounds(x, y, 155, 30);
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

    private JTextArea createTextArea() {
        JTextArea area = new JTextArea();
        area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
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