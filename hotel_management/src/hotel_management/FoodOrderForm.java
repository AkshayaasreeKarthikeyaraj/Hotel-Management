package hotel_management;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;  // <-- Add this import
import java.awt.*;
import java.awt.event.*;
import java.sql.*;


public class FoodOrderForm extends JFrame {
    private JTable menuTable;
    private JTable cartTable;
    private DefaultTableModel cartModel;
    private JButton addToCartButton, placeOrderButton, backButton;
    private JComboBox<String> customerIdComboBox;
    private JLabel outputLabel;
    private Connection conn;
    private Runnable onBack;

    public FoodOrderForm(Runnable onBack) {
        this.onBack = onBack;

        setTitle("Food Booking System");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 222, 179)); // Wheat background (Golden Brown theme)

        // DB connection
        try {
            conn = DriverManager.getConnection("jdbc:oracle:thin:@Akshu006:1521:orcl", "system", "Jerry786");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "DB Connection Error: " + e.getMessage());
            return;
        }

        // Top Panel - Customer ID (Dropdown)
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        topPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Customer Info", TitledBorder.LEFT, TitledBorder.TOP));
        topPanel.setBackground(new Color(245, 222, 179)); // Wheat background (Golden Brown theme)

        topPanel.add(new JLabel("Customer ID:"));
        customerIdComboBox = new JComboBox<>();
        topPanel.add(customerIdComboBox);
        loadCustomerIds();
        add(topPanel, BorderLayout.NORTH);

        // Menu Table Panel
        menuTable = new JTable();
        JScrollPane menuScroll = new JScrollPane(menuTable);
        menuScroll.setPreferredSize(new Dimension(500, 300));
        JPanel menuPanel = new JPanel(new BorderLayout());
        menuPanel.setBorder(BorderFactory.createTitledBorder("Available Food Items"));
        menuPanel.add(menuScroll, BorderLayout.CENTER);
        loadAvailableFoodItems();

        // Cart Table Panel
        cartModel = new DefaultTableModel(new Object[]{"Menu ID", "Food Name", "Price", "Quantity"}, 0);
        cartTable = new JTable(cartModel);
        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartScroll.setPreferredSize(new Dimension(500, 300));
        JPanel cartPanel = new JPanel(new BorderLayout());
        cartPanel.setBorder(BorderFactory.createTitledBorder("Cart"));
        cartPanel.add(cartScroll, BorderLayout.CENTER);

        // Split Panel
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, menuPanel, cartPanel);
        splitPane.setDividerLocation(600);
        add(splitPane, BorderLayout.CENTER);

        // Bottom Panel - Buttons + Output + Back
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomPanel.setBackground(new Color(245, 222, 179)); // Wheat background (Golden Brown theme)
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        addToCartButton = new JButton("Add to Cart");
        placeOrderButton = new JButton("Place Order");
        backButton = new JButton("Back to Main Menu");
        outputLabel = new JLabel("Output: ");
        outputLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        outputLabel.setForeground(new Color(75, 46, 29));

        // Styling Buttons
        styleButton(addToCartButton, new Color(196, 154, 108)); // Golden Brown Button
        styleButton(placeOrderButton, new Color(196, 154, 108)); // Green Button
        styleButton(backButton, new Color(196, 154, 108)); // Red Button

        bottomPanel.add(addToCartButton);
        bottomPanel.add(placeOrderButton);
        bottomPanel.add(backButton);
        bottomPanel.add(outputLabel);

        add(bottomPanel, BorderLayout.SOUTH);

        // Listeners
        addToCartButton.addActionListener(e -> addToCart());
        placeOrderButton.addActionListener(e -> placeOrder());
        backButton.addActionListener(e -> {
            dispose();
            onBack.run();
        });

        setVisible(true);
    }

    private void styleButton(JButton button, Color color) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(160, 40));
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setBackground(new Color(255, 255, 255)); // White background for the table
        table.setRowHeight(30);
        table.setSelectionBackground(new Color(196, 154, 108)); // Golden Brown selection color
        table.setSelectionForeground(Color.WHITE);

        // Table Header Styling
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(196, 154, 108)); // Golden Brown
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
    }

    private void loadAvailableFoodItems() {
        try {
            String sql = "SELECT MENU_ID, FOOD_NAME, PRICE, AVAIL FROM FOOD_MENU WHERE UPPER(AVAIL) = 'YES'";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            DefaultTableModel model = new DefaultTableModel(new Object[]{"Menu ID", "Food Name", "Price", "Availability"}, 0);
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("MENU_ID"),
                        rs.getString("FOOD_NAME"),
                        rs.getDouble("PRICE"),
                        rs.getString("AVAIL")
                });
            }
            menuTable.setModel(model);
            styleTable(menuTable); // Apply styling to the menu table
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading food items: " + e.getMessage());
        }
    }

    private void loadCustomerIds() {
        try {
            String sql = "SELECT CUSTOMER_ID FROM CUSTOMER";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                customerIdComboBox.addItem(rs.getString("CUSTOMER_ID"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading customer IDs: " + e.getMessage());
        }
    }

    private void addToCart() {
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a food item to add to cart.");
            return;
        }

        String menuId = menuTable.getValueAt(selectedRow, 0).toString();
        String foodName = menuTable.getValueAt(selectedRow, 1).toString();
        double price = (Double) menuTable.getValueAt(selectedRow, 2);

        String quantityStr = JOptionPane.showInputDialog(this, "Enter quantity for " + foodName + ":");
        if (quantityStr == null || quantityStr.isEmpty()) return;
        int quantity = Integer.parseInt(quantityStr);

        cartModel.addRow(new Object[]{menuId, foodName, price, quantity});
        styleTable(cartTable); // Apply table styling to the cart table
    }

    private String generateNextFoodOrderId() {
        String nextId = "FO001";
        try {
            String sql = "SELECT FOOD_ORDER_ID FROM FOOD_ORDER WHERE FOOD_ORDER_ID LIKE 'FO%' ORDER BY FOOD_ORDER_ID DESC";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            int idNum = 1; // Start from 1

            if (rs.next()) {
                String lastId = rs.getString(1);
                idNum = Integer.parseInt(lastId.substring(2)) + 1;
            }

            // Now check for duplicates and increment if needed
            while (true) {
                nextId = String.format("FO%03d", idNum);
                PreparedStatement checkStmt = conn.prepareStatement("SELECT 1 FROM FOOD_ORDER WHERE FOOD_ORDER_ID = ?");
                checkStmt.setString(1, nextId);
                ResultSet checkRs = checkStmt.executeQuery();
                if (!checkRs.next()) {
                    break; // It's unique
                }
                idNum++; // Try next
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return nextId;
    }

    private void placeOrder() {
        String customerId = (String) customerIdComboBox.getSelectedItem();
        if (customerId == null || customerId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select Customer ID.");
            return;
        }

        if (cartModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Cart is empty.");
            return;
        }

        String foodOrderId = generateNextFoodOrderId();

        try {
            conn.setAutoCommit(false);
            String insertSql = "INSERT INTO FOOD_ORDER (FOOD_ORDER_ID, MENU_ID, CUSTOMER_ID, QUANTITY, TOTAL_AMOUNT, STATUS, ORDER_TIME) VALUES (?, ?, ?, ?, ?, ?, SYSTIMESTAMP)";
            PreparedStatement stmt = conn.prepareStatement(insertSql);

            for (int i = 0; i < cartModel.getRowCount(); i++) {
                String menuId = cartModel.getValueAt(i, 0).toString();
                int quantity = Integer.parseInt(cartModel.getValueAt(i, 3).toString());
                double price = Double.parseDouble(cartModel.getValueAt(i, 2).toString());
                double total = price * quantity;

                stmt.setString(1, foodOrderId);
                stmt.setString(2, menuId);
                stmt.setString(3, customerId);
                stmt.setInt(4, quantity);
                stmt.setDouble(5, total);
                stmt.setString(6, "PENDING");
                stmt.addBatch();
            }

            stmt.executeBatch();

            CallableStatement cstmt = conn.prepareCall("{ ? = call PLACE_FOOD_ORDER(?) }");
            cstmt.registerOutParameter(1, Types.VARCHAR);
            cstmt.setString(2, foodOrderId);
            cstmt.execute();

            String result = cstmt.getString(1);
            outputLabel.setText("Output: " + result);

            conn.commit();
            JOptionPane.showMessageDialog(this, "Order placed successfully!");
            cartModel.setRowCount(0); // Clear cart
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                JOptionPane.showMessageDialog(this, "Rollback Error: " + rollbackEx.getMessage());
            }
            JOptionPane.showMessageDialog(this, "Order Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> 
            new FoodOrderForm(() -> System.out.println("Back to Main Menu"))
        );
    }
}
