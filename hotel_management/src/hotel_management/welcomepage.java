package hotel_management;


import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class welcomepage {
    private JPanel mainPanel;

    public welcomepage(JFrame frame) {
        mainPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(255, 228, 225), getWidth(), getHeight(), new Color(255, 182, 193));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(100, 100, 100, 100));

        JLabel label = new JLabel("Welcome to StitchGrid 🌟");
        label.setFont(new Font("Serif", Font.BOLD, 28));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(label);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        JButton adminBtn = new JButton("Admin");
        JButton managerBtn = new JButton("Manager");

        adminBtn.setFont(new Font("SansSerif", Font.BOLD, 18));
        managerBtn.setFont(new Font("SansSerif", Font.BOLD, 18));

        adminBtn.setBackground(new Color(255, 105, 180));
        managerBtn.setBackground(new Color(135, 206, 250));

        adminBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        managerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        adminBtn.addActionListener(e -> new AdminDashboard(frame));
        managerBtn.addActionListener(e -> new ManagerDashBoard(frame));

        mainPanel.add(adminBtn);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        mainPanel.add(managerBtn);
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }
}
