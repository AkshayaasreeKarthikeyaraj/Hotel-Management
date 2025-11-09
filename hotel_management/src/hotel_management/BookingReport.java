package hotel_management;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;

public class BookingReport extends JFrame {
    private JComboBox<String> startMonthBox, startYearBox, endMonthBox, endYearBox;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private JLabel summaryLabel;

    public BookingReport() {
        setTitle("Monthly Booking Report");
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

        // Panel for the dropdowns and buttons above the table
        JPanel inputPanel = new JPanel();
        inputPanel.setBackground(new Color(255, 239, 185));  // Golden beige background
        inputPanel.setBorder(BorderFactory.createTitledBorder("Select Month Range"));

        inputPanel.add(new JLabel("Start:"));
        inputPanel.add(startMonthBox);
        inputPanel.add(startYearBox);
        inputPanel.add(Box.createHorizontalStrut(30));
        inputPanel.add(new JLabel("End:"));
        inputPanel.add(endMonthBox);
        inputPanel.add(endYearBox);

        // Generate Report Button
        JButton generateButton = new JButton("Generate Report");
        generateButton.setBackground(new Color(204, 153, 102));  // Golden brown
        generateButton.setForeground(Color.WHITE);
        generateButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        generateButton.setFocusPainted(false);

        // Back to Main Menu Button
        JButton backButton = new JButton("Back to Main Menu");
        backButton.setBackground(new Color(204, 153, 102));
        backButton.setForeground(Color.WHITE);
        backButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        backButton.setFocusPainted(false);

        backButton.addActionListener(e -> {
            dispose();  // Close current window
            new MainMenu().setVisible(true);  // Show main menu
        });


        inputPanel.add(Box.createHorizontalStrut(30));
        inputPanel.add(generateButton);
        inputPanel.add(Box.createHorizontalStrut(20));
        inputPanel.add(backButton);

        // Table Model
        tableModel = new DefaultTableModel(new String[]{"Room ID", "Room No", "Times Booked", "Total Amount"}, 0);
        resultTable = new JTable(tableModel);
        resultTable.setRowHeight(30);
        resultTable.setFont(new Font("SansSerif", Font.PLAIN, 16));
        resultTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 18));
        resultTable.setForeground(new Color(101, 67, 33));  // Dark brown

        // Alternate row coloring
        resultTable.setFillsViewportHeight(true);
        resultTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (row % 2 == 0) {
                    comp.setBackground(new Color(255, 250, 210));
                } else {
                    comp.setBackground(new Color(255, 245, 204));
                }
                return comp;
            }
        });

        JScrollPane scrollPane = new JScrollPane(resultTable);

        // Summary label
        summaryLabel = new JLabel(" ");
        summaryLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        summaryLabel.setHorizontalAlignment(SwingConstants.CENTER);
        summaryLabel.setForeground(new Color(101, 67, 33));  // Dark brown

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(summaryLabel, BorderLayout.SOUTH);

        generateButton.addActionListener(e -> fetchReport());

        setVisible(true);
    }

    private void fetchReport() {
        int startMonth = startMonthBox.getSelectedIndex() + 1;
        int endMonth = endMonthBox.getSelectedIndex() + 1;
        int startYear = Integer.parseInt((String) startYearBox.getSelectedItem());
        int endYear = Integer.parseInt((String) endYearBox.getSelectedItem());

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
                    r.ROOM_ID,
                    r.ROOM_NO,
                    COUNT(b.ROOM_ID) AS TIMES_BOOKED,
                    SUM(b.AMOUNT) AS TOTAL_AMOUNT
                FROM room r
                LEFT JOIN booking b 
                    ON r.ROOM_ID = b.ROOM_ID
                    AND b.CHECKIN_DATE BETWEEN TO_DATE(?, 'YYYY-MM-DD') AND TO_DATE(?, 'YYYY-MM-DD')
                GROUP BY r.ROOM_ID, r.ROOM_NO
                ORDER BY TIMES_BOOKED DESC NULLS LAST
            """;

            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, startDate.toString());
            ps.setString(2, endDate.toString());

            ResultSet rs = ps.executeQuery();

            tableModel.setRowCount(0);
            boolean hasData = false;
            while (rs.next()) {
                tableModel.addRow(new Object[] {
                        rs.getString("ROOM_ID"),
                        rs.getInt("ROOM_NO"),
                        rs.getInt("TIMES_BOOKED"),
                        rs.getDouble("TOTAL_AMOUNT")
                });
                hasData = true;
            }

            if (!hasData) {
                JOptionPane.showMessageDialog(this, "No bookings found for the selected date range.", "No Data", JOptionPane.INFORMATION_MESSAGE);
            }

            rs.close();
            ps.close();

            // Summary Query
            String summaryQuery = """
                SELECT 
                    COUNT(DISTINCT ROOM_ID) AS ROOMS_BOOKED,
                    SUM(AMOUNT) AS TOTAL_AMOUNT
                FROM booking
                WHERE CHECKIN_DATE BETWEEN TO_DATE(?, 'YYYY-MM-DD') AND TO_DATE(?, 'YYYY-MM-DD')
            """;

            PreparedStatement summaryPs = conn.prepareStatement(summaryQuery);
            summaryPs.setString(1, startDate.toString());
            summaryPs.setString(2, endDate.toString());
            ResultSet summaryRs = summaryPs.executeQuery();

            if (summaryRs.next()) {
                int roomsBooked = summaryRs.getInt("ROOMS_BOOKED");
                double totalAmount = summaryRs.getDouble("TOTAL_AMOUNT");

                summaryLabel.setText("Rooms Booked: " + roomsBooked + "   |   Total Amount: ₹" + totalAmount);
            }

            summaryRs.close();
            summaryPs.close();
            conn.close();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(BookingReport::new);
    }
}
