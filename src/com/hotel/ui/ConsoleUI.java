package com.hotel.ui;

import com.hotel.exception.InvalidBookingDetailsException;
import com.hotel.exception.ReservationNotFoundException;
import com.hotel.exception.RoomNotAvailableException;
import com.hotel.model.*;
import com.hotel.service.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private final RoomService roomService;
    private final CustomerService customerService;
    private final ReservationService reservationService;
    private final FileStorageService fileStorageService;
    private final Scanner scanner;

    public ConsoleUI(RoomService roomService, CustomerService customerService, ReservationService reservationService, FileStorageService fileStorageService) {
        this.roomService = roomService;
        this.customerService = customerService;
        this.reservationService = reservationService;
        this.fileStorageService = fileStorageService;
        this.scanner = new Scanner(System.in);
    }

    public void startMenu() {
        System.out.println("=================================================");
        System.out.println("   WELCOME TO GRAND VISTA HOTEL RESERVATIONS     ");
        System.out.println("=================================================");

        boolean running = true;
        while (running) {
            System.out.println("\n---------------- MAIN MENU ----------------");
            System.out.println("1. View Available Rooms");
            System.out.println("2. Make a Room Reservation (Add)");
            System.out.println("3. View Reservation Details");
            System.out.println("4. Update Reservation Dates");
            System.out.println("5. Cancel Reservation");
            System.out.println("6. View Customer Directory");
            System.out.println("7. Save Data to Disk");
            System.out.println("8. Exit Application");
            System.out.print("Select an option (1-8): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    displayRooms();
                    break;
                case "2":
                    makeReservation();
                    break;
                case "3":
                    viewReservation();
                    break;
                case "4":
                    updateReservation();
                    break;
                case "5":
                    cancelReservation();
                    break;
                case "6":
                    displayCustomers();
                    break;
                case "7":
                    fileStorageService.saveData(roomService, customerService, reservationService);
                    System.out.println("✔ Data saved successfully.");
                    break;
                case "8":
                    fileStorageService.saveData(roomService, customerService, reservationService);
                    System.out.println("Thank you for using Grand Vista Hotel Reservation System. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("❌ Invalid option. Please select 1-8.");
            }
        }
    }

    private void displayRooms() {
        System.out.println("\n--- ROOM DIRECTORY ---");
        System.out.printf("%-10s %-20s %-15s %-12s %-30s%n", "Room #", "Type", "Price/Night", "Status", "Amenities");
        System.out.println("-----------------------------------------------------------------------------------------");
        for (Room r : roomService.getAllRooms()) {
            System.out.printf("%-10s %-20s $%-14.2f %-12s %-30s%n",
                    r.getRoomNumber(),
                    r.getType().getDisplayName(),
                    r.getPricePerNight(),
                    r.isAvailable() ? "AVAILABLE" : "OCCUPIED",
                    r.getAmenities());
        }
    }

    private void makeReservation() {
        System.out.println("\n--- NEW RESERVATION ---");
        System.out.print("Enter Customer Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter Customer Email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Enter Customer Phone: ");
        String phone = scanner.nextLine().trim();

        displayRooms();

        System.out.print("\nEnter Room Number to Book: ");
        String roomNum = scanner.nextLine().trim();

        System.out.print("Enter Check-In Date (YYYY-MM-DD): ");
        String checkInStr = scanner.nextLine().trim();

        System.out.print("Enter Check-Out Date (YYYY-MM-DD): ");
        String checkOutStr = scanner.nextLine().trim();

        try {
            LocalDate checkIn = LocalDate.parse(checkInStr, Reservation.DATE_FORMATTER);
            LocalDate checkOut = LocalDate.parse(checkOutStr, Reservation.DATE_FORMATTER);

            Customer cust = customerService.findByEmail(email)
                    .orElseGet(() -> customerService.registerCustomer(name, email, phone));

            Reservation res = reservationService.createReservation(cust, roomNum, checkIn, checkOut);
            fileStorageService.saveData(roomService, customerService, reservationService);

            System.out.println("\n✔ SUCCESS! Reservation created successfully.");
            System.out.println(res);
        } catch (DateTimeParseException e) {
            System.out.println("❌ Error: Invalid date format. Please use YYYY-MM-DD format.");
        } catch (RoomNotAvailableException | InvalidBookingDetailsException e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    private void viewReservation() {
        System.out.print("\nEnter Reservation ID (e.g. RES-1001) or Customer Email: ");
        String query = scanner.nextLine().trim();

        try {
            Reservation r = reservationService.getReservation(query);
            System.out.println("\n--- RESERVATION DETAILS ---");
            System.out.println(r);
            return;
        } catch (ReservationNotFoundException ignored) {}

        List<Reservation> list = reservationService.getReservationsByCustomer(query);
        if (list.isEmpty()) {
            System.out.println("❌ No reservations found for query: " + query);
        } else {
            System.out.println("\n--- MATCHING RESERVATIONS ---");
            for (Reservation r : list) {
                System.out.println(r);
            }
        }
    }

    private void updateReservation() {
        System.out.print("\nEnter Reservation ID to Update: ");
        String resId = scanner.nextLine().trim();

        System.out.print("Enter New Check-In Date (YYYY-MM-DD): ");
        String checkInStr = scanner.nextLine().trim();

        System.out.print("Enter New Check-Out Date (YYYY-MM-DD): ");
        String checkOutStr = scanner.nextLine().trim();

        try {
            LocalDate checkIn = LocalDate.parse(checkInStr, Reservation.DATE_FORMATTER);
            LocalDate checkOut = LocalDate.parse(checkOutStr, Reservation.DATE_FORMATTER);

            Reservation res = reservationService.updateReservationDates(resId, checkIn, checkOut);
            fileStorageService.saveData(roomService, customerService, reservationService);

            System.out.println("✔ SUCCESS! Reservation updated successfully.");
            System.out.println(res);
        } catch (DateTimeParseException e) {
            System.out.println("❌ Error: Invalid date format.");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    private void cancelReservation() {
        System.out.print("\nEnter Reservation ID to Cancel: ");
        String resId = scanner.nextLine().trim();

        try {
            Reservation res = reservationService.cancelReservation(resId);
            fileStorageService.saveData(roomService, customerService, reservationService);
            System.out.println("✔ Reservation #" + resId + " has been cancelled.");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    private void displayCustomers() {
        System.out.println("\n--- CUSTOMER DIRECTORY ---");
        System.out.printf("%-12s %-22s %-25s %-15s%n", "ID", "Name", "Email", "Phone");
        System.out.println("--------------------------------------------------------------------------------");
        for (Customer c : customerService.getAllCustomers()) {
            System.out.printf("%-12s %-22s %-25s %-15s%n", c.getCustomerId(), c.getName(), c.getEmail(), c.getPhone());
        }
    }
}
