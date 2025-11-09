package hotel_management;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class FeedbackForm extends JFrame {
    private JComboBox<Integer> ratingDropdown;
    private JTextField emailField;
    private JTextArea textArea;
    private JLabel resultLabel;

    Runnable onBack;

    // Golden Brown theme colors
    Color bgColor = new Color(245, 222, 179);  // Light golden-brown
    Color btnColor = new Color(205, 133, 63);  // Peru shade for buttons
    Color labelColor = new Color(139, 69, 19); // Brown color for labels
    Color resultSuccessColor = new Color(0, 128, 0);  // Green for success
    Color resultErrorColor = new Color(255, 0, 0);  // Red for error

    public FeedbackForm(Runnable onBack) {
        this.onBack = onBack;
        setTitle("Customer Feedback Form");
        setExtendedState(JFrame.MAXIMIZED_BOTH); // ✅ Full screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        panel.setBackground(bgColor);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.anchor = GridBagConstraints.WEST;

        Font labelFont = new Font("SansSerif", Font.BOLD, 16);
        Font fieldFont = new Font("SansSerif", Font.PLAIN, 15);

        // Rating
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel ratingLabel = new JLabel("Rating (1 to 5):");
        ratingLabel.setFont(labelFont);
        ratingLabel.setForeground(labelColor);
        panel.add(ratingLabel, gbc);

        ratingDropdown = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        ratingDropdown.setFont(fieldFont);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(ratingDropdown, gbc);

        // Feedback text
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel feedbackLabel = new JLabel("Feedback Text:");
        feedbackLabel.setFont(labelFont);
        feedbackLabel.setForeground(labelColor);
        panel.add(feedbackLabel, gbc);

        textArea = new JTextArea(5, 30);
        textArea.setFont(fieldFont);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(textArea);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        panel.add(scrollPane, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel emailLabel = new JLabel("Customer Email:");
        emailLabel.setFont(labelFont);
        emailLabel.setForeground(labelColor);
        panel.add(emailLabel, gbc);

        emailField = new JTextField(30);
        emailField.setFont(fieldFont);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(emailField, gbc);

        // Submit Button
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton submitBtn = new JButton("Submit Feedback");
        submitBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        submitBtn.setBackground(btnColor);
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);
        submitBtn.setPreferredSize(new Dimension(200, 40));
        submitBtn.addActionListener(e -> submitFeedback());
        panel.add(submitBtn, gbc);

        // Result Label
        gbc.gridy = 4;
        resultLabel = new JLabel(" ");
        resultLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        resultLabel.setForeground(resultSuccessColor);
        panel.add(resultLabel, gbc);

        // Back Button
        gbc.gridy = 5;
        JButton backBtn = new JButton("Back to Main Menu");
        backBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        backBtn.setBackground(new Color(139, 69, 19)); // Darker brown for back button
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.setPreferredSize(new Dimension(200, 40));
        backBtn.addActionListener(e -> {
            dispose();
            onBack.run();
        });
        panel.add(backBtn, gbc);

        add(panel);
        setVisible(true);
    }

    private void submitFeedback() {
        int rating = (int) ratingDropdown.getSelectedItem();
        String feedbackText = textArea.getText().trim();
        String email = emailField.getText().trim();

        if (email.isEmpty()) {
            resultLabel.setForeground(resultErrorColor);
            resultLabel.setText("Email is required.");
            return;
        }

        try {
            Connection conn = DriverManager.getConnection(
                "jdbc:oracle:thin:@Akshu006:1521:orcl", "system", "Jerry786");

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT NVL(MAX(TO_NUMBER(SUBSTR(feedback_id, 2))), 0) + 1 AS next_id FROM feedback");
            rs.next();
            int nextId = rs.getInt("next_id");
            String feedbackId = "F" + String.format("%03d", nextId);

            CallableStatement cs = conn.prepareCall("{call insert_feedback_proc(?, ?, ?, ?, ?)}");
            cs.setString(1, feedbackId);
            cs.setInt(2, rating);
            cs.setString(3, feedbackText);
            cs.setString(4, email);
            cs.registerOutParameter(5, Types.VARCHAR);

            cs.execute();

            String message = cs.getString(5);
            resultLabel.setForeground(resultSuccessColor);
            resultLabel.setText(message);

            cs.close();
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException ex) {
            resultLabel.setForeground(resultErrorColor);
            resultLabel.setText("Database Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FeedbackForm(() -> System.out.println("Back to menu")));
    }
}
