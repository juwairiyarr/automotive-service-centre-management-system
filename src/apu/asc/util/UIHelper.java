package apu.asc.util;

import javax.swing.*;
import java.awt.*;

public class UIHelper {

    // Main colours used for APU-ASC layout
    public static final Color APU_BLUE = new Color(0, 84, 166);
    public static final Color SUCCESS = new Color(39, 174, 96);
    public static final Color DANGER = new Color(192, 57, 43);
    public static final Color BG_LIGHT = new Color(245, 247, 252);

    // Fonts used in dashboard
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 13);

    // Create styled button
    public static JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(HEADER_FONT);
        btn.setFocusPainted(false);
        return btn;
    }

    // Create styled text field
    public static JTextField createTextField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(BODY_FONT);
        return tf;
    }

    // Show information message
    public static void showInfo(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Information",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // Show error message
    public static void showError(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}