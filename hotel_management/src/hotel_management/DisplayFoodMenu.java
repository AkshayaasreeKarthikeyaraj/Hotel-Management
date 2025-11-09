package hotel_management;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class DisplayFoodMenu extends JFrame {
    public DisplayFoodMenu(Runnable onBack) {
        setTitle("Food Menu");
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Full screen
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Title
        JLabel heading = new JLabel("FOOD MENU", SwingConstants.CENTER);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 30));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(new Color(0, 123, 255));
        heading.setPreferredSize(new Dimension(getWidth(), 60));

        // Text area
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));
        area.setBackground(new Color(245, 245, 245));
        area.setMargin(new Insets(15, 15, 15, 15));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Fetch data from DB
        try {
            Connection conn = DriverManager.getConnection(
                "jdbc:oracle:thin:@Akshu006:1521:orcl", "system", "Jerry786");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM food_menu");

            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                sb.append("MENU_ID     : ").append(rs.getString("MENU_ID")).append("\n");
                sb.append("FOOD_NAME   : ").append(rs.getString("FOOD_NAME")).append("\n");
                sb.append("CUISINE     : ").append(rs.getString("CUISINE")).append("\n");
                sb.append("CATEGORY    : ").append(rs.getString("CATEGORY")).append("\n");
                sb.append("PRICE       : ₹").append(rs.getInt("PRICE")).append("\n");
                sb.append("SERV SIZE   : ").append(rs.getInt("SERV_SIZE")).append("\n");
                sb.append("AVAIL       : ").append(rs.getString("AVAIL")).append("\n");
                sb.append("PREP TIME   : ").append(rs.getInt("PREP_TIME")).append(" mins\n");
                sb.append("DESCRIPTION : ").append(rs.getString("DESCRIPTION")).append("\n");
                sb.append("------------------------------------------------------------\n");
            }

            area.setText(sb.toString());

            rs.close();
            stmt.close();
            conn.close();
        } catch (Exception e) {
            area.setText("Error loading food menu:\n" + e.getMessage());
        }

        // Back button
        JButton backBtn = new JButton("Back to Main Menu");
        styleButton(backBtn);
        backBtn.addActionListener(e -> {
            dispose();
            onBack.run();
        });

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(backBtn);

        // Main layout
        setLayout(new BorderLayout());
        add(heading, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setBackground(new Color(0, 123, 255));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(220, 40));
    }
}
