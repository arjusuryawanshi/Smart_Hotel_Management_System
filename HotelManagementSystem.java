

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;

public class HotelManagementSystem extends JFrame {

    ArrayList<Room> rooms = new ArrayList<>();

    JTable table;
    DefaultTableModel model;

    JLabel totalLabel;
    JLabel availableLabel;
    JLabel bookedLabel;

    final int ROOM_PRICE = 1500;

    // Room class
    class Room {

        String roomNumber;
        String customerName;
        int days;

        Room(String roomNumber) {
            this.roomNumber = roomNumber;
            customerName = "";
            days = 0;
        }
    }

    // Constructor
    HotelManagementSystem() {

        setTitle("Smart Hotel Management System");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Create hotel rooms
        for (int i = 101; i <= 106; i++) {
            rooms.add(new Room(String.valueOf(i)));
        }

        for (int i = 201; i <= 206; i++) {
            rooms.add(new Room(String.valueOf(i)));
        }

        loadData();

        // Heading
        JLabel heading = new JLabel(
            "SMART HOTEL MANAGEMENT SYSTEM",
            JLabel.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(new Color(30, 50, 75));
        heading.setBorder(
            BorderFactory.createEmptyBorder(20, 10, 20, 10)
        );

        add(heading, BorderLayout.NORTH);

        // Dashboard
        JPanel dashboard = new JPanel(new GridLayout(1, 3, 15, 10));
        dashboard.setBorder(
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        );

        totalLabel = new JLabel("", JLabel.CENTER);
        availableLabel = new JLabel("", JLabel.CENTER);
        bookedLabel = new JLabel("", JLabel.CENTER);

        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        availableLabel.setFont(new Font("Arial", Font.BOLD, 16));
        bookedLabel.setFont(new Font("Arial", Font.BOLD, 16));

        dashboard.add(totalLabel);
        dashboard.add(availableLabel);
        dashboard.add(bookedLabel);

        // Table
        String[] columns = {
            "Room Number",
            "Customer Name",
            "Days",
            "Price Per Day",
            "Total Bill",
            "Room Status"
        };

        model = new DefaultTableModel(columns, 0) {

            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(table);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(dashboard, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Buttons
        JButton bookButton = new JButton("Book Room");
        JButton checkoutButton = new JButton("Check Out");
        JButton searchButton = new JButton("Search Customer");
        JButton showButton = new JButton("Show All Rooms");

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBorder(
            BorderFactory.createEmptyBorder(10, 10, 15, 10)
        );

        buttonPanel.add(bookButton);
        buttonPanel.add(checkoutButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(showButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Button actions
        bookButton.addActionListener(e -> bookRoom());

        checkoutButton.addActionListener(e -> checkoutRoom());

        searchButton.addActionListener(e -> searchCustomer());

        showButton.addActionListener(e -> updateTable(""));

        updateTable("");

        setVisible(true);
    }

    // Book room
    void bookRoom() {

        String number = JOptionPane.showInputDialog(
            this, "Enter Room Number:"
        );

        if (number == null) return;

        Room selectedRoom = findRoom(number.trim());

        if (selectedRoom == null) {
            JOptionPane.showMessageDialog(this, "Room not found!");
            return;
        }

        if (!selectedRoom.customerName.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Sorry! This room is already booked."
            );
            return;
        }

        String name = JOptionPane.showInputDialog(
            this, "Enter Customer Name:"
        );

        if (name == null || name.trim().isEmpty()) return;

        if (name.contains("|")) {
            JOptionPane.showMessageDialog(
                this, "Please enter a valid customer name."
            );
            return;
        }

        String input = JOptionPane.showInputDialog(
            this, "Enter Number of Days:"
        );

        if (input == null) return;

        try {

            int stayDays = Integer.parseInt(input.trim());

            if (stayDays <= 0) {
                JOptionPane.showMessageDialog(
                    this, "Days must be greater than zero."
                );
                return;
            }

            selectedRoom.customerName = name.trim();
            selectedRoom.days = stayDays;

            saveData();
            updateTable("");

            JOptionPane.showMessageDialog(
                this, "Room booked successfully!"
            );

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this, "Please enter a valid number of days."
            );
        }
    }

    // Checkout room
    void checkoutRoom() {

        String number = JOptionPane.showInputDialog(
            this, "Enter Room Number:"
        );

        if (number == null) return;

        Room selectedRoom = findRoom(number.trim());

        if (selectedRoom == null) {
            JOptionPane.showMessageDialog(this, "Room not found!");
            return;
        }

        if (selectedRoom.customerName.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "This room is not booked."
            );
            return;
        }

        int totalBill = selectedRoom.days * ROOM_PRICE;

        String bill =
            "HOTEL BILL\n\n" +
            "Customer: " + selectedRoom.customerName +
            "\nRoom Number: " + selectedRoom.roomNumber +
            "\nTotal Days: " + selectedRoom.days +
            "\nPrice Per Day: Rs. " + ROOM_PRICE +
            "\n------------------------" +
            "\nTotal Amount: Rs. " + totalBill;

        JOptionPane.showMessageDialog(this, bill);

        selectedRoom.customerName = "";
        selectedRoom.days = 0;

        saveData();
        updateTable("");
    }

    // Find room
    Room findRoom(String number) {

        for (Room room : rooms) {

            if (room.roomNumber.equals(number)) {
                return room;
            }
        }

        return null;
    }

    // Search customer
    void searchCustomer() {

        String search = JOptionPane.showInputDialog(
            this, "Enter Customer Name or Room Number:"
        );

        if (search == null) return;

        updateTable(search.trim());
    }

    // Update table and dashboard
    void updateTable(String search) {

        model.setRowCount(0);

        int available = 0;
        int booked = 0;

        for (Room room : rooms) {

            String status;

            if (room.customerName.isEmpty()) {
                status = "Available";
                available++;
            } else {
                status = "Booked";
                booked++;
            }

            int bill = room.days * ROOM_PRICE;

            boolean matches =
                room.roomNumber.contains(search) ||
                room.customerName.toLowerCase().contains(
                    search.toLowerCase()
                );

            if (search.isEmpty() || matches) {

                model.addRow(new Object[] {
                    room.roomNumber,
                    room.customerName.isEmpty()
                        ? "No Customer" : room.customerName,
                    room.days,
                    "Rs. " + ROOM_PRICE,
                    "Rs. " + bill,
                    status
                });
            }
        }

        totalLabel.setText("Total Rooms: " + rooms.size());
        availableLabel.setText("Available: " + available);
        bookedLabel.setText("Booked: " + booked);
    }

    // Save booking data
    void saveData() {

        try (PrintWriter writer = new PrintWriter(
            new FileWriter("hotel_data.txt")
        )) {

            for (Room room : rooms) {

                writer.println(
                    room.roomNumber + "|" +
                    room.customerName + "|" +
                    room.days
                );
            }

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                this, "Unable to save hotel data."
            );
        }
    }

    // Load saved data
    void loadData() {

        try (BufferedReader reader = new BufferedReader(
            new FileReader("hotel_data.txt")
        )) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length == 3) {

                    Room room = findRoom(data[0]);

                    if (room != null) {

                        room.customerName = data[1];
                        room.days = Integer.parseInt(data[2]);
                    }
                }
            }

        } catch (FileNotFoundException ex) {

            // First time running the project

        } catch (IOException | NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                null, "Unable to load saved hotel data."
            );
        }
    }

    // Main method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new HotelManagementSystem();
        });
    }
}
