package hotel_management;

import javax.swing.*;
import java.awt.*;

public class ManagerDashBoard {
    public ManagerDashBoard(JFrame frame) {
        JPanel panel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setPaint(new GradientPaint(0, 0, new Color(240, 255, 240), getWidth(), getHeight(), new Color(180, 230, 190)));
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel label = new JLabel("Welcome Manager 🌟");
        label.setFont(new Font("Serif", Font.BOLD, 28));
        label.setForeground(new Color(0, 90, 60));

        JButton assignTaskBtn = new JButton("Assign Task");
        JButton logoutBtn = new JButton("Logout");

        assignTaskBtn.setPreferredSize(new Dimension(150, 35));
        logoutBtn.setPreferredSize(new Dimension(150, 35));

        assignTaskBtn.setBackground(new Color(50, 130, 100));
        assignTaskBtn.setForeground(Color.WHITE);
        logoutBtn.setBackground(new Color(90, 30, 60));
        logoutBtn.setForeground(Color.WHITE);

        assignTaskBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        logoutBtn.setFont(new Font("SansSerif", Font.BOLD, 16));

        assignTaskBtn.addActionListener(e -> new AssignTaskForm(frame));
        logoutBtn.addActionListener(e -> {
            frame.setContentPane(new welcomepage(frame).getMainPanel());
            frame.revalidate();
            frame.repaint();
        });

        gbc.insets = new Insets(20, 0, 20, 0);
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(label, gbc);

        gbc.gridy++;
        panel.add(assignTaskBtn, gbc);

        gbc.gridy++;
        panel.add(logoutBtn, gbc);

        frame.setContentPane(panel);
        frame.revalidate();
        frame.repaint();
    }
}
