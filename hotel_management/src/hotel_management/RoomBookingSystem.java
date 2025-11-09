package hotel_management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class RoomBookingSystem extends JFrame {

    Connection conn;
    JPanel roomPanel;
    JTextArea roomDetails;
    JButton bookButton, unreserveButton;
    String selectedRoomId = null;
    String selectedRoomStatus = null;
    Runnable onBack;

    // Define colors for the theme
    Color bgColor = new Color(250, 243, 224); // warm cream
    Color btnColor = new Color(222, 184, 135); // burlywood
    Color btnHover = new Color(210, 170, 120); // darker burlywood
    Color textColor = new Color(60, 30, 15); // dark brown

    public RoomBookingSystem(Runnable onBack) {
        this();
        this.onBack = onBack;
    }

    public RoomBookingSystem() {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            conn = DriverManager.getConnection(
                "jdbc:oracle:thin:@Akshu006:1521:orcl", "system", "Jerry786"
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Database Connection Failed:\n" + e);
            System.exit(1);
        }

        setTitle("Select a Room");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Set background panel with solid color instead of image
        JPanel backgroundPanel = new JPanel(new BorderLayout(10, 10));
        backgroundPanel.setBackground(bgColor);
        setContentPane(backgroundPanel);

        // Title heading
        JLabel heading = new JLabel("Select a Room", SwingConstants.CENTER);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 28));
        heading.setOpaque(true);
        heading.setBackground(btnColor);
        heading.setForeground(textColor);
        heading.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        backgroundPanel.add(heading, BorderLayout.NORTH);

        // Room buttons grid
        roomPanel = new JPanel(new GridLayout(0, 4, 10, 10));
        roomPanel.setOpaque(false);
        JScrollPane scrollPane = new JScrollPane(roomPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        backgroundPanel.add(scrollPane, BorderLayout.CENTER);

        // Info + buttons panel
        JPanel infoPanel = new JPanel(new BorderLayout(10, 10));
        infoPanel.setBackground(new Color(255, 255, 255, 230));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        roomDetails = new JTextArea(20, 30);
        roomDetails.setEditable(false);
        roomDetails.setFont(new Font("Monospaced", Font.PLAIN, 15));
        roomDetails.setBackground(new Color(255, 248, 220)); // Light wheat
        roomDetails.setForeground(textColor);
        roomDetails.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        JScrollPane detailScroll = new JScrollPane(roomDetails);
        infoPanel.add(detailScroll, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        bookButton = new JButton("Book Room");
        unreserveButton = new JButton("Unreserve");
        JButton backBtn = new JButton("Back");

        styleButton(bookButton);
        styleButton(unreserveButton);
        styleButton(backBtn);

        backBtn.addActionListener(e -> {
            dispose();
            if (onBack != null) onBack.run();
        });

        buttonPanel.add(bookButton);
        buttonPanel.add(unreserveButton);
        buttonPanel.add(backBtn);
        infoPanel.add(buttonPanel, BorderLayout.SOUTH);

        backgroundPanel.add(infoPanel, BorderLayout.EAST);

        // Load data and actions
        loadRoomButtons();
        setupBookAction();
        setupUnreserveAction();

        setVisible(true);
    }

    // Styling buttons with theme
    void styleButton(JButton button) {
        // Set the background color for the buttons
        button.setBackground(new Color(222, 184, 135)); // Burlywood color
        button.setForeground(new Color(60, 30, 15)); // Dark brown for text

        // Font styling for the button text
        button.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Bold, 14-point size for better readability

        // Remove focus and set cursor to hand pointer for interactivity
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Set padding for the button
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Apply hover effect for better UX
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(new Color(210, 170, 120)); // Darker burlywood on hover
            }

            public void mouseExited(MouseEvent evt) {
                button.setBackground(new Color(222, 184, 135)); // Default burlywood
            }
        });
    }

    void loadRoomButtons() {
        roomPanel.removeAll();
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT room_id, room_no FROM room ORDER BY room_no");
            while (rs.next()) {
                String roomId = rs.getString("room_id");
                int roomNo = rs.getInt("room_no");

                // Create room button
                JButton roomBtn = new JButton("Room " + roomNo);

                // Set custom background color for room buttons (Golden Brown)
                roomBtn.setBackground(new Color(196, 154, 108)); // Light Brown color (Golden Brown)
                roomBtn.setForeground(new Color(62, 39, 35)); // Dark Brown text for contrast

                // Customize font for the room button
                roomBtn.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Bold font with size 14

                // Add border for the room buttons
                roomBtn.setBorder(BorderFactory.createLineBorder(new Color(222, 184, 135), 2)); // Light border around button

                // Set cursor to hand pointer when hovered
                roomBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

                // Button action for showing room details
                roomBtn.addActionListener(e -> showRoomDetails(roomId));

                // Apply hover effect for better user experience
                roomBtn.addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent evt) {
                        roomBtn.setBackground(new Color(210, 138, 61)); // Darker Golden Brown on hover
                    }

                    public void mouseExited(MouseEvent evt) {
                        roomBtn.setBackground(new Color(196, 154, 108)); // Revert to Golden Brown
                    }
                });

                roomPanel.add(roomBtn);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading rooms:\n" + e);
        }
        roomPanel.revalidate();
        roomPanel.repaint();
    }


    void showRoomDetails(String roomId) {
        try {
            PreparedStatement pst = conn.prepareStatement("SELECT * FROM room WHERE room_id = ?");
            pst.setString(1, roomId);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                StringBuilder info = new StringBuilder();
                selectedRoomId = rs.getString("room_id");
                selectedRoomStatus = rs.getString("status");

                info.append("Room ID      : ").append(selectedRoomId).append("\n");
                info.append("Room No      : ").append(rs.getInt("room_no")).append("\n");
                info.append("Type         : ").append(rs.getString("type")).append("\n");
                info.append("AC           : ").append(rs.getString("ac_availability")).append("\n");
                info.append("Capacity     : ").append(rs.getInt("capacity")).append("\n");
                info.append("Price        : ₹").append(rs.getInt("price")).append("\n");
                info.append("Status       : ").append(selectedRoomStatus).append("\n");
                info.append("Floor        : ").append(rs.getInt("floor_no")).append("\n");
                info.append("Room Size    : ").append(rs.getInt("room_size")).append(" sq.ft\n");

                roomDetails.setText(info.toString());
                bookButton.setEnabled("available".equalsIgnoreCase(selectedRoomStatus));
                unreserveButton.setEnabled("reserved".equalsIgnoreCase(selectedRoomStatus));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading room details:\n" + e);
        }
    }

    void setupBookAction() {
        bookButton.addActionListener(e -> {
            if (selectedRoomId == null) return;
            JTextField customerIdField = new JTextField();
            JTextField checkinField = new JTextField("YYYY-MM-DD");
            JTextField checkoutField = new JTextField("YYYY-MM-DD");
            Object[] inputs = {
                "Customer ID:", customerIdField,
                "Check-in Date:", checkinField,
                "Check-out Date:", checkoutField
            };
            int result = JOptionPane.showConfirmDialog(null, inputs, "Enter Booking Details", JOptionPane.OK_CANCEL_OPTION);
            if (result != JOptionPane.OK_OPTION) return;

            String customerId = customerIdField.getText().trim();
            String checkin = checkinField.getText().trim();
            String checkout = checkoutField.getText().trim();

            try {
                PreparedStatement checkCustomer = conn.prepareStatement("SELECT * FROM customer WHERE customer_id = ?");
                checkCustomer.setString(1, customerId);
                ResultSet custResult = checkCustomer.executeQuery();

                if (!custResult.next()) {
                    JOptionPane.showMessageDialog(this, "Customer ID not found!");
                    return;
                }

                int confirm = JOptionPane.showConfirmDialog(this, "Customer Found:\nName: " +
                        custResult.getString("cus_name") + "\nEmail: " + custResult.getString("email") +
                        "\n\nProceed with booking?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) return;

                PreparedStatement roomCheck = conn.prepareStatement("SELECT status, price FROM room WHERE room_id = ?");
                roomCheck.setString(1, selectedRoomId);
                ResultSet roomStatus = roomCheck.executeQuery();

                if (!roomStatus.next() || !"available".equalsIgnoreCase(roomStatus.getString("status"))) {
                    JOptionPane.showMessageDialog(this, "Room is no longer available!");
                    return;
                }

                int price = roomStatus.getInt("price");
                LocalDate checkinDate = LocalDate.parse(checkin);
                LocalDate checkoutDate = LocalDate.parse(checkout);
                long days = ChronoUnit.DAYS.between(checkinDate, checkoutDate);

                if (days <= 0) {
                    JOptionPane.showMessageDialog(this, "Check-out must be after Check-in!");
                    return;
                }

                int amount = price * (int) days;
                PreparedStatement pst = conn.prepareStatement("INSERT INTO booking (customer_id, room_id, checkin_date, checkout_date, amount) VALUES (?, ?, TO_DATE(?, 'YYYY-MM-DD'), TO_DATE(?, 'YYYY-MM-DD'), ?)");
                pst.setString(1, customerId);
                pst.setString(2, selectedRoomId);
                pst.setString(3, checkin);
                pst.setString(4, checkout);
                pst.setInt(5, amount);
                pst.executeUpdate();

                PreparedStatement update = conn.prepareStatement("UPDATE room SET status = 'reserved' WHERE room_id = ?");
                update.setString(1, selectedRoomId);
                update.executeUpdate();

                JOptionPane.showMessageDialog(this, "Room booked successfully!\nTotal Amount: ₹" + amount);
                selectedRoomId = null;
                selectedRoomStatus = null;
                bookButton.setEnabled(false);
                roomDetails.setText("");
                loadRoomButtons();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error during booking:\n" + ex.getMessage());
            }
        });
    }

    void setupUnreserveAction() {
        unreserveButton.addActionListener(e -> {
            if (selectedRoomId == null) return;
            int confirm = JOptionPane.showConfirmDialog(this, "Mark this room as available?", "Unreserve Room", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            try {
                PreparedStatement pst = conn.prepareStatement("UPDATE room SET status = 'available' WHERE room_id = ?");
                pst.setString(1, selectedRoomId);
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "Room is now available.");
                selectedRoomId = null;
                selectedRoomStatus = null;
                bookButton.setEnabled(false);
                unreserveButton.setEnabled(false);
                roomDetails.setText("");
                loadRoomButtons();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error unreserving room:\n" + ex.getMessage());
            }
        });
    }

    public static void main(String[] args) {
        new RoomBookingSystem();
    }
}
