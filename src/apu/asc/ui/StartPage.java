package apu.asc.ui;

import java.awt.*;
import java.awt.event.ActionEvent;
import javax.swing.*;

public class StartPage extends JFrame {

    public StartPage() {

        // Frame setup
        setTitle("APU Automotive Service Centre");
        setSize(900, 540);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Create background panel
        BackgroundPanel bgPanel = new BackgroundPanel();
        bgPanel.setLayout(null);
        setContentPane(bgPanel);

        // Soft transparent panel behind text and buttons
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(null);
        cardPanel.setOpaque(false);
        cardPanel.setBounds(530, 240, 260, 210);
        bgPanel.add(cardPanel);

        // Title
        JLabel lblTitle = new JLabel("SELECT YOUR CATEGORY", JLabel.CENTER);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setBounds(0, 10, 260, 30);
        cardPanel.add(lblTitle);

        // Small neon line
        JLabel line = new JLabel("━━━━", JLabel.CENTER);
        line.setForeground(new Color(0, 220, 255));
        line.setBounds(85, 38, 90, 18);
        cardPanel.add(line);

        // Subtitle
        JLabel lblSub = new JLabel("Please choose your access type", JLabel.CENTER);
        lblSub.setForeground(new Color(235, 235, 245));
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setBounds(0, 70, 260, 25);
        cardPanel.add(lblSub);

        // Customer button
        JButton btnCustomer = createButton("CUSTOMER", new Color(0, 95, 180));
        btnCustomer.setBounds(10, 125, 115, 42);
        cardPanel.add(btnCustomer);

        // Staff button
        JButton btnStaff = createButton("STAFF", new Color(110, 25, 150));
        btnStaff.setBounds(135, 125, 115, 42);
        cardPanel.add(btnStaff);

        // Customer action
        btnCustomer.addActionListener((ActionEvent e) -> {
            new CustomerLogin().setVisible(true);
            dispose();
        });

        // Staff action
        // Staff action
        btnStaff.addActionListener((ActionEvent e) -> {
        new StaffLogin().setVisible(true);
        dispose();
});
    }

    // Create styled button
    private JButton createButton(String text, Color bgColor) {

        JButton button = new JButton(text);

        // Button text style
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);

        // Button colour
        button.setBackground(bgColor);

        // Remove focus line
        button.setFocusPainted(false);

        // Thin neon border only on button
        button.setBorder(BorderFactory.createLineBorder(new Color(100, 210, 255), 1));

        return button;
    }

    // Background image panel
    class BackgroundPanel extends JPanel {

        // Load background image
        private Image bgImage = new ImageIcon(
                getClass().getResource("/apu/asc/images/car.png")
        ).getImage();

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;

            // Draw full background image
            g2.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);

            // Slight dark overlay for readability
            g2.setColor(new Color(0, 0, 0, 30));
            g2.fillRect(0, 0, getWidth(), getHeight());

            // Soft dark rounded panel behind category area
            g2.setColor(new Color(0, 0, 25, 95));
            g2.fillRoundRect(515, 225, 290, 200, 30, 30);
        }
    }
}