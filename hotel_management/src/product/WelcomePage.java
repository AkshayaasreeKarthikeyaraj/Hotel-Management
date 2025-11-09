
package product;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class WelcomePage{
    private JFrame frame;
  
    public JPanel getMainPanel() {
        return mainPanel;
    }
    CardLayout cardLayout = new CardLayout();
    JPanel mainPanel = new JPanel(cardLayout);


    


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            WelcomePage wp = new WelcomePage();
            wp.showSplashScreen();
        });
    }

    private void showSplashScreen() {
        frame = new JFrame("StitchGrid");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 600);
        frame.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Splash Panel
        JPanel splashPanel = new GradientPanel(new Color(255, 230, 255), new Color(210, 140, 255));
        splashPanel.setLayout(new GridBagLayout());
        JLabel logo = new JLabel("StitchGrid ✨");
        logo.setFont(new Font("Serif", Font.BOLD, 40));
        logo.setForeground(new Color(90, 0, 120));
        splashPanel.add(logo);

        mainPanel.add(splashPanel, "splash");
        mainPanel.add(createWelcomePanel(), "welcome");
        mainPanel.add(createLoginPanel(), "login");
 
        mainPanel.add(createEmployeeDashboard(), "employee");
        mainPanel.add(createManagerDashboard(), "manager");


        frame.setContentPane(mainPanel);
        frame.setVisible(true);

        // Delay and show welcome
        Timer timer = new Timer(2000, e -> cardLayout.show(mainPanel, "welcome"));
        timer.setRepeats(false);
        timer.start();
    }


    public void createUI() {
        frame = new JFrame("StitchGrid");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 600);
        frame.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createWelcomePanel(), "welcome");
        mainPanel.add(createLoginPanel(), "login");
  
        mainPanel.add(createEmployeeDashboard(), "employee");

        frame.setContentPane(mainPanel);
        frame.setVisible(true);
    }

    private JPanel createWelcomePanel() {
        JPanel panel = new GradientPanel(new Color(255, 240, 255), new Color(180, 130, 255));
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel title = new JLabel("Welcome to StitchGrid");
        title.setFont(new Font("Serif", Font.BOLD, 36));
        title.setForeground(new Color(60, 0, 90));

        JLabel slogan = new JLabel("<html><i>Crafted in Threads. Designed for Tomorrow.</i></html>");
        slogan.setFont(new Font("Serif", Font.ITALIC, 20));
        slogan.setForeground(new Color(80, 0, 110));

        JButton getStarted = new JButton("Get Started");
        getStarted.setForeground(Color.WHITE);
        getStarted.setBackground(new Color(120, 60, 180));
        getStarted.setFocusPainted(false);
        getStarted.setFont(new Font("SansSerif", Font.BOLD, 18));
        getStarted.setPreferredSize(new Dimension(150, 40));

        getStarted.addActionListener(e -> cardLayout.show(mainPanel, "login"));
        getStarted.addMouseListener(new HoverEffect(getStarted, new Color(160, 100, 220), new Color(120, 60, 180)));

        gbc.insets = new Insets(20, 0, 20, 0);
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(title, gbc);

        gbc.gridy = 1;
        panel.add(slogan, gbc);

        gbc.gridy = 2;
        panel.add(getStarted, gbc);

        return panel;
    }

    private JPanel createLoginPanel() {
        JPanel panel = new GradientPanel(new Color(255, 240, 255), new Color(200, 150, 255));
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel loginLabel = new JLabel("Login to StitchGrid");
        loginLabel.setFont(new Font("Serif", Font.BOLD, 30));
        loginLabel.setForeground(new Color(60, 0, 90));

        JTextField usernameField = new JTextField();
        usernameField.setPreferredSize(new Dimension(200, 30));

        JPasswordField passwordField = new JPasswordField();
        passwordField.setPreferredSize(new Dimension(200, 30));

        //String[] roles = {"Admin", "Employee"};
        String[] roles = {"Admin", "Manager", "Employee"};

        JComboBox<String> roleBox = new JComboBox<>(roles);
        roleBox.setPreferredSize(new Dimension(200, 30));

        JButton loginButton = new JButton("Login");
        loginButton.setBackground(new Color(120, 60, 180));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        loginButton.setPreferredSize(new Dimension(100, 35));

        JButton backButton = new JButton("Back");
        backButton.setPreferredSize(new Dimension(100, 35));
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "welcome"));

        loginButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            String role = (String) roleBox.getSelectedItem();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please fill in all fields ", "Missing Info", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (role.equals("Admin")) {
                frame.getContentPane().removeAll();
                frame.repaint();
                new AdminDashboard(frame);
            } else if (role.equals("Manager")) {
                cardLayout.show(mainPanel, "manager");
            } else {
                cardLayout.show(mainPanel, "employee");
            }
        });

        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(loginLabel, gbc);

        gbc.gridy++;
        panel.add(usernameField, gbc);

        gbc.gridy++;
        panel.add(passwordField, gbc);

        gbc.gridy++;
        panel.add(roleBox, gbc);

        gbc.gridy++;
        panel.add(loginButton, gbc);

        gbc.gridy++;
        panel.add(backButton, gbc);

        return panel;
    }

   

    private JPanel createEmployeeDashboard() {
        JPanel panel = new GradientPanel(new Color(255, 230, 240), new Color(255, 170, 200));
        panel.setLayout(new GridBagLayout());

        JLabel label = new JLabel("Welcome Employee 🧵");
        label.setFont(new Font("Serif", Font.BOLD, 28));
        label.setForeground(new Color(100, 0, 90));
        panel.add(label);

        return panel;
    }
    
    private JPanel createManagerDashboard() {
        JPanel panel = new GradientPanel(new Color(240, 255, 240), new Color(180, 230, 190));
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

        assignTaskBtn.setFocusPainted(false);
        logoutBtn.setFocusPainted(false);
        assignTaskBtn.addActionListener(e -> {
            JFrame taskFrame = new JFrame("Assign Task");
            taskFrame.setSize(500, 600);
            taskFrame.setLocationRelativeTo(null);
            taskFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            new ScheduleInsert(taskFrame);
            taskFrame.setVisible(true);
        });
        assignTaskBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        logoutBtn.setFont(new Font("SansSerif", Font.BOLD, 16));

        assignTaskBtn.addMouseListener(new HoverEffect(assignTaskBtn, new Color(70, 160, 120), new Color(50, 130, 100)));
        logoutBtn.addMouseListener(new HoverEffect(logoutBtn, new Color(130, 60, 90), new Color(90, 30, 60)));

        logoutBtn.addActionListener(e -> cardLayout.show(mainPanel, "login"));

        gbc.insets = new Insets(20, 0, 20, 0);
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(label, gbc);

        gbc.gridy++;
        panel.add(assignTaskBtn, gbc);

        gbc.gridy++;
        panel.add(logoutBtn, gbc);

        return panel;
    }
    public class ScheduleInsert {
        private JFrame frame;
        private JPanel panel;
        private JTextField scheduleIdField, managerIdField, taskField, quantityField;
        private JTextField startTimeField, endTimeField;
        private JComboBox<String> statusBox;

        public ScheduleInsert(JFrame frame) {
            this.frame = frame;
            panel = new JPanel();
            panel.setLayout(new GridBagLayout());
            panel.setBackground(new Color(240, 248, 255));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            // Fields
            JLabel titleLabel = new JLabel("Assign Task to Employee");
            titleLabel.setFont(new Font("Serif", Font.BOLD, 22));
            titleLabel.setForeground(new Color(0, 102, 102));
            gbc.gridwidth = 2;
            gbc.gridx = 0;
            gbc.gridy = 0;
            panel.add(titleLabel, gbc);

            gbc.gridwidth = 1;

            addLabelAndField("Schedule ID:", scheduleIdField = new JTextField(15), gbc, 1);
            addLabelAndField("Manager ID:", managerIdField = new JTextField(15), gbc, 2);
            addLabelAndField("Task:", taskField = new JTextField(15), gbc, 3);
            addLabelAndField("Start Time (YYYY-MM-DD HH:MM:SS):", startTimeField = new JTextField(15), gbc, 4);
            addLabelAndField("End Time (YYYY-MM-DD HH:MM:SS):", endTimeField = new JTextField(15), gbc, 5);
            addLabelAndField("Quantity:", quantityField = new JTextField(15), gbc, 6);

            // Status dropdown
            JLabel statusLabel = new JLabel("Status:");
            statusBox = new JComboBox<>(new String[]{"Assigned", "In Progress", "Completed"});
            gbc.gridx = 0;
            gbc.gridy = 7;
            panel.add(statusLabel, gbc);
            gbc.gridx = 1;
            panel.add(statusBox, gbc);

            // Submit Button
            JButton submitBtn = new JButton("Assign Task");
            submitBtn.setBackground(new Color(0, 150, 100));
            submitBtn.setForeground(Color.WHITE);
            submitBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
            gbc.gridx = 0;
            gbc.gridy = 8;
            gbc.gridwidth = 2;
            panel.add(submitBtn, gbc);

            submitBtn.addActionListener(e -> insertSchedule());

            frame.getContentPane().add(panel);
        }

        private void addLabelAndField(String labelText, JTextField field, GridBagConstraints gbc, int y) {
            JLabel label = new JLabel(labelText);
            label.setFont(new Font("SansSerif", Font.PLAIN, 14));
            gbc.gridx = 0;
            gbc.gridy = y;
            panel.add(label, gbc);
            gbc.gridx = 1;
            panel.add(field, gbc);
        }

        private void insertSchedule() {
            String scheduleId = scheduleIdField.getText();
            String managerId = managerIdField.getText();
            String task = taskField.getText();
            String startTime = startTimeField.getText();
            String endTime = endTimeField.getText();
            String quantity = quantityField.getText();
            String status = (String) statusBox.getSelectedItem();

            try {
                Connection conn = DriverManager.getConnection("jdbc:oracle:thin:@Akshu006:1521:orcl","system", "Jerry786");
                String query = "INSERT INTO SCHEDULE (SCHEDULE_ID, MANAGER_ID, TASK, START_TIME, END_TIME, QUANTITY, STATUS) VALUES (?, ?, ?, TO_TIMESTAMP(?, 'YYYY-MM-DD HH24:MI:SS'), TO_TIMESTAMP(?, 'YYYY-MM-DD HH24:MI:SS'), ?, ?)";
                PreparedStatement pst = conn.prepareStatement(query);

                pst.setInt(1, Integer.parseInt(scheduleId));
                pst.setInt(2, Integer.parseInt(managerId));
                pst.setString(3, task);
                pst.setString(4, startTime);
                pst.setString(5, endTime);
                pst.setInt(6, Integer.parseInt(quantity));
                pst.setString(7, status);

                int rows = pst.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(frame, "Task Assigned Successfully!");
                    frame.dispose();
                } else {
                    JOptionPane.showMessageDialog(frame, "Failed to assign task.");
                }

                pst.close();
                conn.close();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }
        }
    }


    // Custom Gradient Panel
    class GradientPanel extends JPanel {
        Color color1, color2;

        public GradientPanel(Color c1, Color c2) {
            this.color1 = c1;
            this.color2 = c2;
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    // Hover effect for buttons
    class HoverEffect extends MouseAdapter {
        private final JButton button;
        private final Color hoverColor, originalColor;

        public HoverEffect(JButton button, Color hover, Color original) {
            this.button = button;
            this.hoverColor = hover;
            this.originalColor = original;
        }

        public void mouseEntered(MouseEvent e) {
            button.setBackground(hoverColor);
        }

        public void mouseExited(MouseEvent e) {
            button.setBackground(originalColor);
        }
    }
}
