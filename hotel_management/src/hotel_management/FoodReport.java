package hotel_management;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;

public class FoodReport extends JFrame {
    private JComboBox<String> startMonthBox, startYearBox, endMonthBox, endYearBox;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private JLabel summaryLabel;

    public FoodReport() {
        setTitle("Monthly Food Report");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Month and Year dropdowns
        String[] months = {
            "01 - Jan", "02 - Feb", "03 - Mar", "04 - Apr", "05 - May", "06 - Jun",
            "07 - Jul", "08 - Aug", "09 - Sep", "10 - Oct", "11 - Nov", "12 - Dec"
        };
        String[] years = {"2023", "2024", "2025"};

        startMonthBox = new JComboBox<>(months);
        startYearBox = new JComboBox<>(years);
        endMonthBox = new JComboBox<>(months);
        endYearBox = new JComboBox<>(years);

        // Panel for the dropdowns and button above the table
        JPanel inputPanel = new JPanel();
        inputPanel.setBackground(new Color(255, 239, 185));  // Golden beige background for the panel
        inputPanel.setBorder(BorderFactory.createTitledBorder("Select Month Range"));

        inputPanel.add(new JLabel("Start:"));
        inputPanel.add(startMonthBox);
        inputPanel.add(startYearBox);
        inputPanel.add(Box.createHorizontalStrut(30));
        inputPanel.add(new JLabel("End:"));
        inputPanel.add(endMonthBox);
        inputPanel.add(endYearBox);

        // Create the "Generate Report" button with golden brown theme
        JButton generateButton = new JButton("Generate Report");
        generateButton.setBackground(new Color(204, 153, 102));  // Golden brown button background
        generateButton.setForeground(Color.WHITE);  // White text color for contrast
        generateButton.setFont(new Font("SansSerif", Font.BOLD, 14)); // Set font style and size
        generateButton.setFocusPainted(false);  // Remove button focus border

        // Create the "Back to Main Menu" button with same color
        JButton backButton = new JButton("Back to Main Menu");
        backButton.setBackground(new Color(204, 153, 102));  // Golden brown button background
        backButton.setForeground(Color.WHITE);  // White text color for contrast
        backButton.setFont(new Font("SansSerif", Font.BOLD, 14)); // Set font style and size
        backButton.setFocusPainted(false);  // Remove button focus border

        // Add buttons to the panel
        inputPanel.add(Box.createHorizontalStrut(30));
        inputPanel.add(generateButton);
        inputPanel.add(Box.createHorizontalStrut(10));
        inputPanel.add(backButton);

        // Table Model
        tableModel = new DefaultTableModel(new String[]{"Food Name", "Times Ordered", "Total Quantity", "Total Amount"}, 0);
        resultTable = new JTable(tableModel);
        resultTable.setRowHeight(30);  // Set larger row height
        resultTable.setFont(new Font("SansSerif", Font.PLAIN, 16));  // Set larger font size
        resultTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 18));  // Set larger header font size

        // Set custom colors for table text
        resultTable.setForeground(new Color(101, 67, 33));  // Dark brown text color for the table

        // Set alternate row color to light beige for better readability
        resultTable.setFillsViewportHeight(true);
        resultTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (row % 2 == 0) {
                    comp.setBackground(new Color(255, 250, 210));  // Light golden beige for even rows
                } else {
                    comp.setBackground(new Color(255, 245, 204));  // Slightly lighter golden-beige for odd rows
                }
                return comp;
            }
        });

        JScrollPane scrollPane = new JScrollPane(resultTable);

        // Summary label customization
        summaryLabel = new JLabel(" ");
        summaryLabel.setFont(new Font("SansSerif", Font.BOLD, 22));  // Set larger font size for summary
        summaryLabel.setHorizontalAlignment(SwingConstants.CENTER);
        summaryLabel.setForeground(new Color(101, 67, 33));  // Dark brown text color for summary

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(summaryLabel, BorderLayout.SOUTH);

        generateButton.addActionListener(e -> fetchReport());
        backButton.addActionListener(e -> goBackToMainMenu());

        setVisible(true);
    }

    private void fetchReport() {
        int startMonth = startMonthBox.getSelectedIndex() + 1;
        int endMonth = endMonthBox.getSelectedIndex() + 1;
        int startYear = Integer.parseInt((String) startYearBox.getSelectedItem());
        int endYear = Integer.parseInt((String) endYearBox.getSelectedItem());

        // Convert to LocalDate
        LocalDate startDate = YearMonth.of(startYear, startMonth).atDay(1);
        LocalDate endDate = YearMonth.of(endYear, endMonth).atEndOfMonth();

        if (startDate.isAfter(endDate)) {
            JOptionPane.showMessageDialog(this, "Start month must be before or equal to end month.", "Date Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Connection conn = DriverManager.getConnection(
                "jdbc:oracle:thin:@Akshu006:1521:orcl", "system", "Jerry786");

            String query = """
                SELECT 
                    fm.FOOD_NAME,
                    COUNT(fo.FOOD_ORDER_ID) AS TIMES_ORDERED,
                    SUM(fo.QUANTITY) AS TOTAL_QUANTITY,
                    SUM(fo.TOTAL_AMOUNT) AS TOTAL_AMOUNT
                FROM food_menu fm
                LEFT JOIN food_order fo 
                    ON fm.MENU_ID = fo.MENU_ID
                    AND fo.ORDER_TIME BETWEEN TO_TIMESTAMP(?, 'YYYY-MM-DD') AND TO_TIMESTAMP(?, 'YYYY-MM-DD')
                GROUP BY fm.FOOD_NAME
                ORDER BY TIMES_ORDERED DESC
            """; 

            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, startDate.toString());
            ps.setString(2, endDate.toString());

            ResultSet rs = ps.executeQuery();

            tableModel.setRowCount(0);
            boolean hasData = false;
            while (rs.next()) {
                tableModel.addRow(new Object[] {
                        rs.getString("FOOD_NAME"),
                        rs.getInt("TIMES_ORDERED"),
                        rs.getInt("TOTAL_QUANTITY"),
                        rs.getDouble("TOTAL_AMOUNT")
                });
                hasData = true;
            }

            if (!hasData) {
                JOptionPane.showMessageDialog(this, "No food orders found for the selected date range.", "No Data", JOptionPane.INFORMATION_MESSAGE);
            }

            rs.close();
            ps.close();

            // Summary Query (Same Date Range)
            String summaryQuery = """
                SELECT 
                    COUNT(DISTINCT FOOD_ORDER_ID) AS TOTAL_ORDERS,
                    SUM(QUANTITY) AS TOTAL_QUANTITY,
                    SUM(TOTAL_AMOUNT) AS TOTAL_AMOUNT
                FROM food_order
                WHERE ORDER_TIME BETWEEN TO_TIMESTAMP(?, 'YYYY-MM-DD') AND TO_TIMESTAMP(?, 'YYYY-MM-DD')
            """; 

            PreparedStatement summaryPs = conn.prepareStatement(summaryQuery);
            summaryPs.setString(1, startDate.toString());
            summaryPs.setString(2, endDate.toString());
            ResultSet summaryRs = summaryPs.executeQuery();

            if (summaryRs.next()) {
                int totalOrders = summaryRs.getInt("TOTAL_ORDERS");
                int totalQuantity = summaryRs.getInt("TOTAL_QUANTITY");
                double totalAmount = summaryRs.getDouble("TOTAL_AMOUNT");

                summaryLabel.setText("Total Orders: " + totalOrders + "   |   Total Quantity: " + totalQuantity + "   |   Total Amount: ₹" + totalAmount);
            }

            summaryRs.close();
            summaryPs.close();
            conn.close();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void goBackToMainMenu() {
    	dispose();  // Close current window
        new MainMenu().setVisible(true);  // Show main menu
     }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(FoodReport::new);
    }
}
