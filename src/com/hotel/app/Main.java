package com.hotel.app;

import com.hotel.model.Customer;
import com.hotel.model.Reservation;
import com.hotel.service.*;
import com.hotel.ui.ConsoleUI;
import com.hotel.ui.HotelGUI;

import javax.swing.*;
import java.io.File;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        String baseDir = new File(".").getAbsolutePath();

        System.out.println("Initializing Hotel Reservation System...");

        RoomService roomService = new RoomService();
        CustomerService customerService = new CustomerService();
        ReservationService reservationService = new ReservationService(roomService, customerService);
        FileStorageService fileStorageService = new FileStorageService(baseDir);

        // Load persisted data
        fileStorageService.loadData(roomService, customerService, reservationService);

        // Seed initial sample reservations if system is empty
        if (reservationService.getAllReservations().isEmpty()) {
            seedSampleReservations(customerService, reservationService);
            fileStorageService.saveData(roomService, customerService, reservationService);
        }

        // Check command line arguments for CLI mode
        boolean cliMode = false;
        for (String arg : args) {
            if ("--cli".equalsIgnoreCase(arg) || "-c".equalsIgnoreCase(arg)) {
                cliMode = true;
                break;
            }
        }

        if (cliMode) {
            ConsoleUI consoleUI = new ConsoleUI(roomService, customerService, reservationService, fileStorageService);
            consoleUI.startMenu();
        } else {
            SwingUtilities.invokeLater(() -> {
                HotelGUI gui = new HotelGUI(roomService, customerService, reservationService, fileStorageService);
                gui.setVisible(true);
            });
        }
    }

    private static void seedSampleReservations(CustomerService customerService, ReservationService reservationService) {
        try {
            Customer c1 = customerService.registerCustomer("Eleanor Vance", "eleanor@example.com", "+1-555-0192");
            Customer c2 = customerService.registerCustomer("Marcus Brody", "marcus@example.com", "+1-555-0143");

            LocalDate today = LocalDate.now();
            reservationService.createReservation(c1, "201", today.plusDays(1), today.plusDays(5));
            reservationService.createReservation(c2, "301", today.plusDays(2), today.plusDays(6));
        } catch (Exception e) {
            System.err.println("Note: Sample seeding skipped or handled: " + e.getMessage());
        }
    }
}
