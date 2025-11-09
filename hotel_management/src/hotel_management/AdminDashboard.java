package hotel_management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AdminDashboard {
    private JPanel mainPanel;

    public AdminDashboard(JFrame frame) {
        mainPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(255, 182, 193), getWidth(), getHeight(), new Color(255, 105, 180));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        mainPanel.setLayout(new BorderLayout());

        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(40, 100, 40, 100));

        JLabel title = new JLabel("Welcome Admin 💼", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(title);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        String[] options = {
            "Manage Employees 👥", "View Importers 🌍", "Products 🎨",
            "Warehouses 🏭", "Customers & Orders 🛍", "Sales Report 💰"
        };

        Color[] hoverColors = {
            new Color(170, 120, 255), new Color(255, 105, 180),
            new Color(135, 206, 250), new Color(255, 218, 185),
            new Color(152, 251, 152), new Color(255, 160, 122)
        };

        for (int i = 0; i < options.length; i++) {
            JPanel card = createCard(options[i], hoverColors[i]);
            card.setAlignmentX(Component.CENTER_ALIGNMENT);
            contentPanel.add(card);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        }

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JButton back = new JButton("← Back");
        back.setBackground(new Color(255, 192, 203));
        back.setFocusPainted(false);
        back.setForeground(Color.DARK_GRAY);
        back.setFont(new Font("SansSerif", Font.PLAIN, 14));
        back.setCursor(new Cursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> {
            frame.getContentPane().removeAll();
            frame.setContentPane(new welcomepage(frame).getMainPanel());
            frame.revalidate();
            frame.repaint();
        });

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setOpaque(false);
        topPanel.add(back);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        frame.setContentPane(mainPanel);
        frame.revalidate();
        frame.repaint();
    }

    private JPanel createCard(String text, Color hoverColor) {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(255, 255, 255, 80));
        panel.setLayout(new BorderLayout());
        panel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        panel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        panel.setMaximumSize(new Dimension(400, 60));

        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 18));
        label.setForeground(Color.WHITE);
        panel.add(label, BorderLayout.CENTER);

        panel.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                panel.setBackground(hoverColor);
            }

            public void mouseExited(MouseEvent e) {
                panel.setBackground(new Color(255, 255, 255, 80));
            }
        });

        return panel;
    }
}
