// EmployeeForm.java
package hotel_management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class EmployeeForm extends JFrame {
    private JTextField tfInsertEmpId, tfInsertName, tfInsertEmail, tfInsertPosition, tfInsertDob, tfInsertHireDate,
            tfInsertPlot, tfInsertStreet, tfInsertCity, tfInsertBranchId, tfInsertManagerId;

    private JTextField tfUpdateEmpId, tfNewValue;
    private JComboBox<String> cbUpdateField;

    private JTextField tfDeleteId;

    private JTextArea taOutput;
    private Connection conn;
    Runnable onBack;

    Color bgColor = new Color(245, 222, 179);  // Light golden-brown
    Color btnColor = new Color(205, 133, 63);  // Peru shade
    Font labelFont = new Font("Segoe UI", Font.PLAIN, 18);
    Font inputFont = new Font("Segoe UI", Font.PLAIN, 16);
    Font outputFont = new Font("Monospaced", Font.PLAIN, 16);

    public EmployeeForm(Runnable onBack) {
        this.onBack = onBack;
        setTitle("Employee Management");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        connectToDatabase();
        initializeUI();
        setVisible(true);
    }

    private void connectToDatabase() {
        try {
            conn = DriverManager.getConnection("jdbc:oracle:thin:@Akshu006:1521:orcl", "system", "Jerry786");
        } catch (SQLException e) {
            showError("Database connection failed: " + e.getMessage());
        }
    }

    private void initializeUI() {
        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Insert", createInsertTab());
        tabbedPane.addTab("Update/Delete", createUpdateDeleteTab());
        tabbedPane.addTab("View", createViewTab());

        add(tabbedPane);
    }

    private JPanel createInsertTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bgColor);

        JPanel formPanel = new JPanel(new GridLayout(11, 2, 10, 8));
        formPanel.setBackground(bgColor);

        tfInsertEmpId = createInput(); tfInsertName = createInput(); tfInsertEmail = createInput();
        tfInsertPosition = createInput(); tfInsertDob = createInput(); tfInsertHireDate = createInput();
        tfInsertPlot = createInput(); tfInsertStreet = createInput(); tfInsertCity = createInput();
        tfInsertBranchId = createInput(); tfInsertManagerId = createInput();

        addLabelField(formPanel, "Employee ID", tfInsertEmpId);
        addLabelField(formPanel, "Name", tfInsertName);
        addLabelField(formPanel, "Email", tfInsertEmail);
        addLabelField(formPanel, "Position", tfInsertPosition);
        addLabelField(formPanel, "DOB (yyyy-mm-dd)", tfInsertDob);
        addLabelField(formPanel, "Hire Date (yyyy-mm-dd)", tfInsertHireDate);
        addLabelField(formPanel, "Plot No", tfInsertPlot);
        addLabelField(formPanel, "Street", tfInsertStreet);
        addLabelField(formPanel, "City", tfInsertCity);
        addLabelField(formPanel, "Branch ID", tfInsertBranchId);
        addLabelField(formPanel, "Manager ID", tfInsertManagerId);

        JButton insertBtn = createButton("Insert");
        insertBtn.setPreferredSize(new Dimension(180, 40));
        insertBtn.addActionListener(e -> handleInsert());

        JButton backBtn = createButton("Back to Main Menu");
        backBtn.setPreferredSize(new Dimension(220, 40));
        backBtn.addActionListener(e -> {
            dispose();
            onBack.run();
        });

        JPanel bottom = new JPanel();
        bottom.setBackground(bgColor);
        bottom.add(insertBtn);
        bottom.add(backBtn);

        panel.add(formPanel, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createUpdateDeleteTab() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(bgColor);

        // Update Panel
        JPanel updatePanel = new JPanel(new FlowLayout());
        updatePanel.setBackground(bgColor);
        updatePanel.setBorder(BorderFactory.createTitledBorder("Update Employee"));

        tfUpdateEmpId = createInput(10);
        cbUpdateField = new JComboBox<>(new String[]{"emp_name", "email", "position", "d_o_b", "hire_date", "add_plot", "add_street", "add_city", "br_id", "manager_id"});
        cbUpdateField.setFont(inputFont);
        tfNewValue = createInput(10);

        JButton updateBtn = createButton("Update");
        updateBtn.addActionListener(e -> handleUpdateField(tfNewValue.getText()));

        updatePanel.add(new JLabel("Emp ID")); updatePanel.add(tfUpdateEmpId);
        updatePanel.add(new JLabel("Field")); updatePanel.add(cbUpdateField);
        updatePanel.add(new JLabel("New Value")); updatePanel.add(tfNewValue);
        updatePanel.add(updateBtn);

        // Delete Panel
        JPanel deletePanel = new JPanel(new FlowLayout());
        deletePanel.setBackground(bgColor);
        deletePanel.setBorder(BorderFactory.createTitledBorder("Delete Employee"));

        tfDeleteId = createInput(10);
        JButton deleteBtn = createButton("Delete");
        deleteBtn.addActionListener(e -> handleDelete());

        deletePanel.add(new JLabel("Emp ID")); deletePanel.add(tfDeleteId);
        deletePanel.add(deleteBtn);

        panel.add(updatePanel);
        panel.add(Box.createVerticalStrut(20));
        panel.add(deletePanel);

        return panel;
    }

    private JPanel createViewTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bgColor);

        JButton viewBtn = createButton("View All");
        viewBtn.setPreferredSize(new Dimension(120, 30));
        viewBtn.addActionListener(e -> handleViewAll());

        taOutput = new JTextArea(20, 100);
        taOutput.setFont(outputFont);
        taOutput.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(taOutput);

        JPanel top = new JPanel();
        top.setBackground(bgColor);
        top.add(viewBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void handleInsert() {
        try {
            PreparedStatement ps = conn.prepareStatement("INSERT INTO employee (emp_id, emp_name, email, position, d_o_b, hire_date, add_plot, add_street, add_city, br_id, manager_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
            ps.setString(1, tfInsertEmpId.getText());
            ps.setString(2, tfInsertName.getText());
            ps.setString(3, tfInsertEmail.getText());
            ps.setString(4, tfInsertPosition.getText());
            ps.setDate(5, Date.valueOf(tfInsertDob.getText()));
            ps.setDate(6, Date.valueOf(tfInsertHireDate.getText()));
            ps.setInt(7, Integer.parseInt(tfInsertPlot.getText()));
            ps.setString(8, tfInsertStreet.getText());
            ps.setString(9, tfInsertCity.getText());
            ps.setString(10, tfInsertBranchId.getText());
            ps.setString(11, tfInsertManagerId.getText());
            ps.executeUpdate();
            showMessage("Employee inserted successfully.");
            clearInsertFields();
        } catch (Exception e) {
            showError("Insert error: " + e.getMessage());
        }
    }

    private void handleUpdateField(String newValue) {
        try {
            if (tfUpdateEmpId.getText().isEmpty()) {
                showError("Employee ID required.");
                return;
            }
            String field = cbUpdateField.getSelectedItem().toString();
            String query = "UPDATE employee SET " + field + " = ? WHERE emp_id = ?";
            PreparedStatement ps = conn.prepareStatement(query);
            if (field.contains("date")) {
                ps.setDate(1, Date.valueOf(newValue));
            } else if (field.equals("add_plot")) {
                ps.setInt(1, Integer.parseInt(newValue));
            } else {
                ps.setString(1, newValue);
            }
            ps.setString(2, tfUpdateEmpId.getText());
            ps.executeUpdate();
            showMessage("Updated successfully.");
            tfUpdateEmpId.setText("");
            tfNewValue.setText("");
        } catch (Exception e) {
            showError("Update error: " + e.getMessage());
        }
    }

    private void handleDelete() {
        try {``1
            if (tfDeleteId.getText().isEmpty()) {
                showError("Employee ID required.");
                return;
            }
            PreparedStatement ps = conn.prepareStatement("DELETE FROM employee WHERE emp_id = ?");
            ps.setString(1, tfDeleteId.getText());
            ps.executeUpdate();
            showMessage("Employee deleted successfully.");
            tfDeleteId.setText("");
        } catch (Exception e) {
            showError("Delete error: " + e.getMessage());
        }
    }

    private void handleViewAll() {
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT emp_id, emp_name, email, position FROM employee");
            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                sb.append(String.format("ID: %-10s Name: %-20s Email: %-30s Position: %-15s\n",
                        rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)));
            }
            taOutput.setText(sb.toString());
        } catch (Exception e) {
            showError("View error: " + e.getMessage());
        }
    }

    private void showMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void clearInsertFields() {
        tfInsertEmpId.setText(""); tfInsertName.setText(""); tfInsertEmail.setText(""); tfInsertPosition.setText(""); tfInsertDob.setText(""); tfInsertHireDate.setText("");
        tfInsertPlot.setText(""); tfInsertStreet.setText(""); tfInsertCity.setText(""); tfInsertBranchId.setText(""); tfInsertManagerId.setText("");
    }

    // Utility
    private void addLabelField(JPanel panel, String label, JTextField field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(labelFont);
        field.setFont(inputFont);
        field.setPreferredSize(new Dimension(200, 30));
        panel.add(lbl);
        panel.add(field);
    }

    private JTextField createInput() {
        return new JTextField(15);
    }

    private JTextField createInput(int size) {
        return new JTextField(size);
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(btnColor);
        btn.setForeground(Color.WHITE);
        return btn;
    }
}
