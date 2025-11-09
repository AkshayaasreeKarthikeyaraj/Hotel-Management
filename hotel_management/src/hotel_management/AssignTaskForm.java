package hotel_management;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AssignTaskForm {
    public AssignTaskForm(JFrame frame) {
        JPanel panel = new JPanel(new GridLayout(8, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JTextField managerIdField = new JTextField();
        JTextField taskField = new JTextField();
        JTextField startField = new JTextField();
        JTextField endField = new JTextField();
        JTextField qtyField = new JTextField();
        JTextField statusField = new JTextField();

        panel.add(new JLabel("Manager ID:"));
        panel.add(managerIdField);
        panel.add(new JLabel("Task:"));
        panel.add(taskField);
        panel.add(new JLabel("Start Time (YYYY-MM-DD HH:MM:SS):"));
        panel.add(startField);
        panel.add(new JLabel("End Time (YYYY-MM-DD HH:MM:SS):"));
        panel.add(endField);
        panel.add(new JLabel("Quantity:"));
        panel.add(qtyField);
        panel.add(new JLabel("Status:"));
        panel.add(statusField);

        JButton submit = new JButton("Assign");
        panel.add(submit);

        JButton back = new JButton("Back");
        panel.add(back);

        submit.addActionListener(e -> {
            try {
                Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/stitchgrid", "root", "yourpassword");
                PreparedStatement stmt = conn.prepareStatement("INSERT INTO SCHEDULE (SCHEDULE_ID, MANAGER_ID, TASK, START_TIME, END_TIME, QUANTITY, STATUS) VALUES (?, ?, ?, ?, ?, ?, ?)");

                int sid = (int) (Math.random() * 10000);
                stmt.setInt(1, sid);
                stmt.setInt(2, Integer.parseInt(managerIdField.getText()));
                stmt.setString(3, taskField.getText());
                stmt.setTimestamp(4, Timestamp.valueOf(startField.getText()));
                stmt.setTimestamp(5, Timestamp.valueOf(endField.getText()));
                stmt.setInt(6, Integer.parseInt(qtyField.getText()));
                stmt.setString(7, statusField.getText());

                stmt.executeUpdate();
                JOptionPane.showMessageDialog(panel, "Task Assigned!");

                conn.close();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Error: " + ex.getMessage());
            }
        });

        back.addActionListener(e -> new ManagerDashBoard(frame));

        frame.setContentPane(panel);
        frame.revalidate();
        frame.repaint();
    }
}
