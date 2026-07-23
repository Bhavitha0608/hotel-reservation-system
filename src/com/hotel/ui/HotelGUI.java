package com.hotel.ui;

import com.hotel.exception.InvalidBookingDetailsException;
import com.hotel.exception.ReservationNotFoundException;
import com.hotel.exception.RoomNotAvailableException;
import com.hotel.model.*;
import com.hotel.service.*;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class HotelGUI extends JFrame {
    private final RoomService roomService;
    private final CustomerService customerService;
    private final ReservationService reservationService;
    private final FileStorageService fileStorageService;

    // Table Models
    private DefaultTableModel roomTableModel;
    private DefaultTableModel reservationTableModel;
    private DefaultTableModel customerTableModel;

    // Dashboard Stats Labels
    private JLabel totalRoomsLabel;
    private JLabel availableRoomsLabel;
    private JLabel totalBookingsLabel;
    private JLabel totalRevenueLabel;

    // UI Colors
    private static final Color PRIMARY_COLOR = new Color(24, 43, 73);      // Deep Navy Blue
    private static final Color ACCENT_COLOR = new Color(212, 160, 23);     // Warm Gold
    private static final Color BG_COLOR = new Color(245, 247, 250);        // Off-White/Light Gray
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_DARK = new Color(33, 37, 41);

    public HotelGUI(RoomService roomService, CustomerService customerService, ReservationService reservationService, FileStorageService fileStorageService) {
        this.roomService = roomService;
        this.customerService = customerService;
        this.reservationService = reservationService;
        this.fileStorageService = fileStorageService;

        setTitle("Grand Vista - Hotel Reservation & Management System");
        setSize(1150, 750);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
        refreshAllData();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_COLOR);

        // Top Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(18, 25, 18, 25));

        JLabel titleLabel = new JLabel("GRAND VISTA LUXURY HOTEL & RESORT");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Reservation Management Portal");
        subtitleLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        subtitleLabel.setForeground(ACCENT_COLOR);

        JPanel titleContainer = new JPanel(new GridLayout(2, 1));
        titleContainer.setOpaque(false);
        titleContainer.add(titleLabel);
        titleContainer.add(subtitleLabel);

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerActions.setOpaque(false);

        JButton saveBtn = createStyledButton("Save Data", new Color(40, 167, 69), Color.WHITE);
        saveBtn.addActionListener(e -> {
            fileStorageService.saveData(roomService, customerService, reservationService);
            JOptionPane.showMessageDialog(this, "All data saved to disk successfully!", "Data Persisted", JOptionPane.INFORMATION_MESSAGE);
        });

        JButton refreshBtn = createStyledButton("Refresh", new Color(212, 160, 23), Color.BLACK);
        refreshBtn.addActionListener(e -> refreshAllData());

        headerActions.add(saveBtn);
        headerActions.add(refreshBtn);

        headerPanel.add(titleContainer, BorderLayout.WEST);
        headerPanel.add(headerActions, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Center Tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(BG_COLOR);

        tabbedPane.addTab("Dashboard", createDashboardPanel());
        tabbedPane.addTab("Rooms Directory", createRoomsPanel());
        tabbedPane.addTab("Reservations", createReservationsPanel());
        tabbedPane.addTab("Customers", createCustomersPanel());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // Bottom Status Bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(230, 235, 240));
        statusBar.setBorder(new EmptyBorder(6, 15, 6, 15));
        JLabel statusText = new JLabel("System Ready | Hotel Reservation System v1.0");
        statusText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusBar.add(statusText, BorderLayout.WEST);

        mainPanel.add(statusBar, BorderLayout.SOUTH);

        add(mainPanel);
    }

    // --- DASHBOARD PANEL ---
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BG_COLOR);
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));

        // Stats Cards Row
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        statsPanel.setOpaque(false);

        totalRoomsLabel = new JLabel("0", SwingConstants.CENTER);
        availableRoomsLabel = new JLabel("0", SwingConstants.CENTER);
        totalBookingsLabel = new JLabel("0", SwingConstants.CENTER);
        totalRevenueLabel = new JLabel("$0.00", SwingConstants.CENTER);

        statsPanel.add(createCard("Total Rooms", totalRoomsLabel, new Color(52, 152, 219)));
        statsPanel.add(createCard("Available Rooms", availableRoomsLabel, new Color(46, 204, 113)));
        statsPanel.add(createCard("Total Reservations", totalBookingsLabel, new Color(155, 89, 182)));
        statsPanel.add(createCard("Total Revenue", totalRevenueLabel, new Color(241, 196, 15)));

        panel.add(statsPanel, BorderLayout.NORTH);

        // Dashboard Center Quick Actions & Welcome
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        centerPanel.setOpaque(false);

        // Quick Actions Box
        JPanel quickActions = new JPanel();
        quickActions.setBackground(CARD_BG);
        quickActions.setLayout(new BoxLayout(quickActions, BoxLayout.Y_AXIS));
        quickActions.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 230), 1),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel qaTitle = new JLabel("Quick Actions");
        qaTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        qaTitle.setForeground(PRIMARY_COLOR);
        qaTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        quickActions.add(qaTitle);
        quickActions.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton btnNewBooking = createLargeActionButton("+ Create New Booking", new Color(40, 167, 69), Color.WHITE);
        btnNewBooking.addActionListener(e -> showNewBookingDialog(null));

        JButton btnViewRooms = createLargeActionButton("Search Available Rooms", PRIMARY_COLOR, Color.WHITE);
        btnViewRooms.addActionListener(e -> showSearchRoomsDialog());

        JButton btnCancelRes = createLargeActionButton("Cancel / Modify Reservation", new Color(220, 53, 69), Color.WHITE);
        btnCancelRes.addActionListener(e -> showManageReservationDialog());

        quickActions.add(btnNewBooking);
        quickActions.add(Box.createRigidArea(new Dimension(0, 10)));
        quickActions.add(btnViewRooms);
        quickActions.add(Box.createRigidArea(new Dimension(0, 10)));
        quickActions.add(btnCancelRes);

        // Quick Overview Info Box
        JPanel infoBox = new JPanel(new BorderLayout());
        infoBox.setBackground(CARD_BG);
        infoBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 230), 1),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel infoTitle = new JLabel("System Overview & Instructions");
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        infoTitle.setForeground(PRIMARY_COLOR);

        JTextArea infoText = new JTextArea(
                "• Add, view, update, and cancel room reservations seamlessly.\n" +
                "• All bookings automatically compute duration and pricing.\n" +
                "• Room availability is checked dynamically for selected dates to prevent overbooking.\n" +
                "• Click 'Save Data' in the header to persist changes to disk.\n" +
                "• Supports Room Types: Standard, Deluxe, Executive Suite, Penthouse."
        );
        infoText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        infoText.setEditable(false);
        infoText.setLineWrap(true);
        infoText.setWrapStyleWord(true);
        infoText.setOpaque(false);
        infoText.setBorder(new EmptyBorder(15, 0, 0, 0));

        infoBox.add(infoTitle, BorderLayout.NORTH);
        infoBox.add(infoText, BorderLayout.CENTER);

        centerPanel.add(quickActions);
        centerPanel.add(infoBox);

        panel.add(centerPanel, BorderLayout.CENTER);

        return panel;
    }

    // --- ROOMS PANEL ---
    private JPanel createRoomsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_COLOR);
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        // Filter Bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        filterBar.setBackground(CARD_BG);
        filterBar.setBorder(BorderFactory.createLineBorder(new Color(220, 224, 230), 1));

        filterBar.add(new JLabel("Room Type:"));
        JComboBox<String> typeFilter = new JComboBox<>(new String[]{"ALL", "STANDARD", "DELUXE", "SUITE", "PENTHOUSE"});
        filterBar.add(typeFilter);

        filterBar.add(new JLabel("Max Price ($/night):"));
        JTextField priceFilter = new JTextField(8);
        filterBar.add(priceFilter);

        JButton filterBtn = createStyledButton("Apply Filter", PRIMARY_COLOR, Color.WHITE);
        JButton resetBtn = createStyledButton("Reset", Color.DARK_GRAY, Color.WHITE);

        filterBar.add(filterBtn);
        filterBar.add(resetBtn);

        JButton bookSelectedBtn = createStyledButton("Book Selected Room", new Color(40, 167, 69), Color.WHITE);
        filterBar.add(bookSelectedBtn);

        panel.add(filterBar, BorderLayout.NORTH);

        // Rooms Table
        String[] columns = {"Room #", "Type", "Price / Night", "Status", "Amenities"};
        roomTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable roomTable = new JTable(roomTableModel);
        styleTable(roomTable);

        JScrollPane scrollPane = new JScrollPane(roomTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Event listeners
        filterBtn.addActionListener(e -> {
            String selectedType = (String) typeFilter.getSelectedItem();
            RoomType rt = "ALL".equals(selectedType) ? null : RoomType.valueOf(selectedType);
            Double maxP = null;
            if (!priceFilter.getText().trim().isEmpty()) {
                try {
                    maxP = Double.parseDouble(priceFilter.getText().trim());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid price amount.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            populateRoomsTable(roomService.filterRooms(rt, maxP));
        });

        resetBtn.addActionListener(e -> {
            typeFilter.setSelectedIndex(0);
            priceFilter.setText("");
            populateRoomsTable(roomService.getAllRooms());
        });

        bookSelectedBtn.addActionListener(e -> {
            int selectedRow = roomTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a room from the table first.", "Select Room", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String roomNum = (String) roomTableModel.getValueAt(selectedRow, 0);
            showNewBookingDialog(roomNum);
        });

        return panel;
    }

    // --- RESERVATIONS PANEL ---
    private JPanel createReservationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_COLOR);
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        // Action Toolbar
        JPanel actionToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        actionToolbar.setBackground(CARD_BG);
        actionToolbar.setBorder(BorderFactory.createLineBorder(new Color(220, 224, 230), 1));

        JButton newResBtn = createStyledButton("+ New Reservation", new Color(40, 167, 69), Color.WHITE);
        JButton cancelResBtn = createStyledButton("Cancel Selected", new Color(220, 53, 69), Color.WHITE);
        JButton modifyResBtn = createStyledButton("Modify Dates", PRIMARY_COLOR, Color.WHITE);

        JTextField searchField = new JTextField(15);
        JButton searchBtn = createStyledButton("Search", PRIMARY_COLOR.brighter(), Color.WHITE);

        actionToolbar.add(newResBtn);
        actionToolbar.add(cancelResBtn);
        actionToolbar.add(modifyResBtn);
        actionToolbar.add(new JLabel(" Search ID / Email:"));
        actionToolbar.add(searchField);
        actionToolbar.add(searchBtn);

        panel.add(actionToolbar, BorderLayout.NORTH);

        // Reservations Table
        String[] columns = {"Reservation ID", "Customer Name", "Customer Email", "Phone", "Room #", "Check-In", "Check-Out", "Nights", "Total Price", "Status"};
        reservationTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable reservationTable = new JTable(reservationTableModel);
        styleTable(reservationTable);

        panel.add(new JScrollPane(reservationTable), BorderLayout.CENTER);

        // Handlers
        newResBtn.addActionListener(e -> showNewBookingDialog(null));

        cancelResBtn.addActionListener(e -> {
            int sel = reservationTable.getSelectedRow();
            if (sel == -1) {
                JOptionPane.showMessageDialog(this, "Please select a reservation to cancel.", "Select Reservation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String resId = (String) reservationTableModel.getValueAt(sel, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to cancel Reservation #" + resId + "?", "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    reservationService.cancelReservation(resId);
                    refreshAllData();
                    JOptionPane.showMessageDialog(this, "Reservation #" + resId + " has been cancelled.", "Success", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        modifyResBtn.addActionListener(e -> {
            int sel = reservationTable.getSelectedRow();
            if (sel == -1) {
                JOptionPane.showMessageDialog(this, "Please select a reservation to modify.", "Select Reservation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String resId = (String) reservationTableModel.getValueAt(sel, 0);
            showModifyDatesDialog(resId);
        });

        searchBtn.addActionListener(e -> {
            String query = searchField.getText().trim();
            if (query.isEmpty()) {
                populateReservationsTable(reservationService.getAllReservations());
            } else {
                List<Reservation> results = reservationService.getReservationsByCustomer(query);
                try {
                    Reservation r = reservationService.getReservation(query);
                    if (r != null && !results.contains(r)) results.add(r);
                } catch (ReservationNotFoundException ignored) {}
                populateReservationsTable(results);
            }
        });

        return panel;
    }

    // --- CUSTOMERS PANEL ---
    private JPanel createCustomersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_COLOR);
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        String[] columns = {"Customer ID", "Full Name", "Email Address", "Phone Number"};
        customerTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable customerTable = new JTable(customerTableModel);
        styleTable(customerTable);

        panel.add(new JScrollPane(customerTable), BorderLayout.CENTER);
        return panel;
    }

    // --- DIALOGS ---
    private void showNewBookingDialog(String preselectedRoomNumber) {
        JDialog dialog = new JDialog(this, "Book Hotel Room", true);
        dialog.setSize(480, 520);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(18);
        JTextField emailField = new JTextField(18);
        JTextField phoneField = new JTextField(18);

        JComboBox<String> roomCombo = new JComboBox<>();
        for (Room r : roomService.getAllRooms()) {
            roomCombo.addItem(r.getRoomNumber() + " - " + r.getType().getDisplayName() + " ($" + r.getPricePerNight() + "/night)");
        }

        if (preselectedRoomNumber != null) {
            for (int i = 0; i < roomCombo.getItemCount(); i++) {
                if (roomCombo.getItemAt(i).startsWith(preselectedRoomNumber + " ")) {
                    roomCombo.setSelectedIndex(i);
                    break;
                }
            }
        }

        LocalDate now = LocalDate.now();
        JTextField checkInField = new JTextField(now.format(Reservation.DATE_FORMATTER), 12);
        JTextField checkOutField = new JTextField(now.plusDays(2).format(Reservation.DATE_FORMATTER), 12);

        JLabel estPriceLabel = new JLabel("$0.00", SwingConstants.LEFT);
        estPriceLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        estPriceLabel.setForeground(ACCENT_COLOR.darker());

        Runnable calcPrice = () -> {
            try {
                LocalDate in = LocalDate.parse(checkInField.getText().trim(), Reservation.DATE_FORMATTER);
                LocalDate out = LocalDate.parse(checkOutField.getText().trim(), Reservation.DATE_FORMATTER);
                String roomSel = (String) roomCombo.getSelectedItem();
                if (roomSel != null && out.isAfter(in)) {
                    String rNum = roomSel.split(" - ")[0].trim();
                    Room room = roomService.getRoom(rNum);
                    if (room != null) {
                        long nights = java.time.temporal.ChronoUnit.DAYS.between(in, out);
                        double total = nights * room.getPricePerNight();
                        estPriceLabel.setText(String.format("$%.2f (%d nights)", total, nights));
                        return;
                    }
                }
            } catch (Exception ignored) {}
            estPriceLabel.setText("Invalid date range");
        };

        checkInField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent e) { calcPrice.run(); }
        });
        checkOutField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent e) { calcPrice.run(); }
        });
        roomCombo.addActionListener(e -> calcPrice.run());
        calcPrice.run();

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel("Customer Name:"), gbc);
        gbc.gridx = 1; panel.add(nameField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel("Customer Email:"), gbc);
        gbc.gridx = 1; panel.add(emailField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel("Phone Number:"), gbc);
        gbc.gridx = 1; panel.add(phoneField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel("Select Room:"), gbc);
        gbc.gridx = 1; panel.add(roomCombo, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel("Check-In Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; panel.add(checkInField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel("Check-Out Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; panel.add(checkOutField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel("Estimated Cost:"), gbc);
        gbc.gridx = 1; panel.add(estPriceLabel, gbc);

        row++;
        JPanel btnBox = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton confirmBtn = createStyledButton("Confirm Booking", new Color(40, 167, 69), Color.WHITE);
        JButton cancelBtn = createStyledButton("Cancel", Color.GRAY, Color.WHITE);

        btnBox.add(confirmBtn);
        btnBox.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        panel.add(btnBox, gbc);

        confirmBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String roomSel = (String) roomCombo.getSelectedItem();

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || roomSel == null) {
                JOptionPane.showMessageDialog(dialog, "Please fill in all customer and room details.", "Missing Data", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                LocalDate checkIn = LocalDate.parse(checkInField.getText().trim(), Reservation.DATE_FORMATTER);
                LocalDate checkOut = LocalDate.parse(checkOutField.getText().trim(), Reservation.DATE_FORMATTER);
                String roomNum = roomSel.split(" - ")[0].trim();

                Customer customer = customerService.findByEmail(email)
                        .orElseGet(() -> customerService.registerCustomer(name, email, phone));

                Reservation res = reservationService.createReservation(customer, roomNum, checkIn, checkOut);
                fileStorageService.saveData(roomService, customerService, reservationService);
                refreshAllData();

                JOptionPane.showMessageDialog(dialog,
                        "Booking Confirmed!\n\n" +
                        "Reservation ID: " + res.getReservationId() + "\n" +
                        "Customer: " + customer.getName() + "\n" +
                        "Room #: " + roomNum + "\n" +
                        "Total Amount: $" + String.format("%.2f", res.getTotalPrice()),
                        "Success", JOptionPane.INFORMATION_MESSAGE);

                dialog.dispose();
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid date format. Use YYYY-MM-DD (e.g. 2026-08-01).", "Date Error", JOptionPane.ERROR_MESSAGE);
            } catch (RoomNotAvailableException | InvalidBookingDetailsException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Booking Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showModifyDatesDialog(String resId) {
        try {
            Reservation res = reservationService.getReservation(resId);
            JDialog dialog = new JDialog(this, "Modify Booking Dates", true);
            dialog.setSize(400, 250);
            dialog.setLocationRelativeTo(this);

            JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
            panel.setBorder(new EmptyBorder(20, 20, 20, 20));

            JTextField checkInField = new JTextField(res.getCheckInDate().format(Reservation.DATE_FORMATTER));
            JTextField checkOutField = new JTextField(res.getCheckOutDate().format(Reservation.DATE_FORMATTER));

            panel.add(new JLabel("New Check-In (YYYY-MM-DD):"));
            panel.add(checkInField);
            panel.add(new JLabel("New Check-Out (YYYY-MM-DD):"));
            panel.add(checkOutField);

            JButton saveBtn = createStyledButton("Save Changes", PRIMARY_COLOR, Color.WHITE);
            JButton cancelBtn = createStyledButton("Cancel", Color.GRAY, Color.WHITE);

            panel.add(saveBtn);
            panel.add(cancelBtn);

            saveBtn.addActionListener(e -> {
                try {
                    LocalDate newIn = LocalDate.parse(checkInField.getText().trim(), Reservation.DATE_FORMATTER);
                    LocalDate newOut = LocalDate.parse(checkOutField.getText().trim(), Reservation.DATE_FORMATTER);

                    reservationService.updateReservationDates(resId, newIn, newOut);
                    fileStorageService.saveData(roomService, customerService, reservationService);
                    refreshAllData();

                    JOptionPane.showMessageDialog(dialog, "Reservation dates updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(dialog, "Invalid date format. Use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Modification Failed", JOptionPane.ERROR_MESSAGE);
                }
            });

            cancelBtn.addActionListener(e -> dialog.dispose());

            dialog.add(panel);
            dialog.setVisible(true);
        } catch (ReservationNotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showSearchRoomsDialog() {
        showNewBookingDialog(null);
    }

    private void showManageReservationDialog() {
        String resId = JOptionPane.showInputDialog(this, "Enter Reservation ID to Search / Modify (e.g. RES-1001):");
        if (resId != null && !resId.trim().isEmpty()) {
            showModifyDatesDialog(resId.trim());
        }
    }

    // --- REFRESH DATA & HELPERS ---
    public void refreshAllData() {
        // Refresh Rooms
        populateRoomsTable(roomService.getAllRooms());

        // Refresh Reservations
        populateReservationsTable(reservationService.getAllReservations());

        // Refresh Customers
        populateCustomersTable(customerService.getAllCustomers());

        // Refresh Stats
        int totalR = roomService.getAllRooms().size();
        int availR = roomService.getAvailableRooms().size();
        int totalB = reservationService.getAllReservations().size();
        double rev = reservationService.getActiveReservations().stream().mapToDouble(Reservation::getTotalPrice).sum();

        totalRoomsLabel.setText(String.valueOf(totalR));
        availableRoomsLabel.setText(String.valueOf(availR));
        totalBookingsLabel.setText(String.valueOf(totalB));
        totalRevenueLabel.setText(String.format("$%.2f", rev));
    }

    private void populateRoomsTable(List<Room> rooms) {
        roomTableModel.setRowCount(0);
        for (Room r : rooms) {
            roomTableModel.addRow(new Object[]{
                    r.getRoomNumber(),
                    r.getType().getDisplayName(),
                    String.format("$%.2f", r.getPricePerNight()),
                    r.isAvailable() ? "AVAILABLE" : "OCCUPIED",
                    r.getAmenities()
            });
        }
    }

    private void populateReservationsTable(List<Reservation> reservations) {
        reservationTableModel.setRowCount(0);
        for (Reservation r : reservations) {
            reservationTableModel.addRow(new Object[]{
                    r.getReservationId(),
                    r.getCustomer().getName(),
                    r.getCustomer().getEmail(),
                    r.getCustomer().getPhone(),
                    r.getRoom().getRoomNumber(),
                    r.getCheckInDate().format(Reservation.DATE_FORMATTER),
                    r.getCheckOutDate().format(Reservation.DATE_FORMATTER),
                    r.getNights(),
                    String.format("$%.2f", r.getTotalPrice()),
                    r.getStatus().name()
            });
        }
    }

    private void populateCustomersTable(List<Customer> customers) {
        customerTableModel.setRowCount(0);
        for (Customer c : customers) {
            customerTableModel.addRow(new Object[]{
                    c.getCustomerId(),
                    c.getName(),
                    c.getEmail(),
                    c.getPhone()
            });
        }
    }

    private JPanel createCard(String title, JLabel valueLabel, Color accentBorderColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accentBorderColor),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(220, 224, 230), 1),
                        new EmptyBorder(15, 15, 15, 15)
                )
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(new Color(100, 110, 120));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(TEXT_DARK);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setBorder(new CompoundBorder(
                new LineBorder(bg.darker(), 1),
                new EmptyBorder(8, 15, 8, 15)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createLargeActionButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btn.setPreferredSize(new Dimension(300, 48));
        btn.setBorder(new CompoundBorder(
                new LineBorder(bg.darker(), 1),
                new EmptyBorder(10, 15, 10, 15)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(PRIMARY_COLOR);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(220, 235, 252));
        table.setSelectionForeground(Color.BLACK);
        table.setShowGrid(true);
        table.setGridColor(new Color(230, 230, 230));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i != 1 && i != 4) {
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }
    }
}
