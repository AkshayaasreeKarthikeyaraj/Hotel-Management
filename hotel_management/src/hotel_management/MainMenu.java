package hotel_management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MainMenu extends JFrame {

    private Image backgroundImage;

    public MainMenu() {
        setTitle("Hotel Management System");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Load and store background image
        backgroundImage = new ImageIcon(getClass().getResource("/resources/bag.jpg")).getImage();

        // Custom background panel
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        };
        backgroundPanel.setLayout(new BorderLayout());
        setContentPane(backgroundPanel);

        // Title label
        JLabel title = new JLabel("Hotel Management - Main Menu", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(40, 10, 40, 10));
        backgroundPanel.add(title, BorderLayout.NORTH);

        // Center panel with buttons
        JPanel centerPanel = new JPanel(new GridLayout(6, 1, 20, 20)); // 6 buttons
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(50, 500, 50, 500));

        // Add buttons
        centerPanel.add(createNavButton("Room Booking", () -> {
            dispose();
            new RoomBookingSystem(() -> new MainMenu().setVisible(true));
        }));

        centerPanel.add(createNavButton("Food Order", () -> {
            dispose();
            new FoodOrderForm(() -> new MainMenu().setVisible(true));
        }));

        centerPanel.add(createNavButton("Employee Management", () -> {
            dispose();
            new EmployeeForm(() -> new MainMenu().setVisible(true));
        }));

        centerPanel.add(createNavButton("Customer Feedback", () -> {
            dispose();
            new FeedbackForm(() -> new MainMenu().setVisible(true));
        }));

        // Room Report
        centerPanel.add(createNavButton("Room Report", () -> {
            dispose();
            new BookingReport();  // ✅ Fixed: no argument constructor
        }));

        // Food Report
        centerPanel.add(createNavButton("Food Report", () -> {
            dispose();
            new FoodReport();  // ✅ Fixed: no argument constructor
        }));

        backgroundPanel.add(centerPanel, BorderLayout.CENTER);
    }

    private JButton createNavButton(String text, Runnable action) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 20));
        button.setFocusPainted(false);
        button.setBackground(new Color(222, 184, 135)); // Light beige/golden
        button.setForeground(new Color(60, 30, 15)); // Dark brown text
        button.setHorizontalAlignment(SwingConstants.CENTER);
        button.setPreferredSize(new Dimension(350, 50));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(new Color(210, 170, 120)); // Slightly deeper on hover
            }

            public void mouseExited(MouseEvent evt) {
                button.setBackground(new Color(222, 184, 135));
            }
        });

        button.addActionListener(e -> action.run());
        return button;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            System.out.println("Launching MainMenu...");
            new MainMenu().setVisible(true);
        });
    }
}
