package com.hotel.service;

import com.hotel.model.*;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class FileStorageService {
    private final Path dataDir;
    private final Path roomsFile;
    private final Path customersFile;
    private final Path reservationsFile;

    public FileStorageService(String baseDirPath) {
        this.dataDir = Paths.get(baseDirPath, "data");
        this.roomsFile = dataDir.resolve("rooms.txt");
        this.customersFile = dataDir.resolve("customers.txt");
        this.reservationsFile = dataDir.resolve("reservations.txt");
        ensureDirectoryExists();
    }

    private void ensureDirectoryExists() {
        try {
            if (!Files.exists(dataDir)) {
                Files.createDirectories(dataDir);
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not create data directory: " + e.getMessage());
        }
    }

    public void saveData(RoomService roomService, CustomerService customerService, ReservationService reservationService) {
        try {
            // 1. Save Rooms
            List<String> roomLines = new ArrayList<>();
            for (Room room : roomService.getAllRooms()) {
                roomLines.add(room.toCsv());
            }
            Files.write(roomsFile, roomLines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            // 2. Save Customers
            List<String> customerLines = new ArrayList<>();
            for (Customer c : customerService.getAllCustomers()) {
                customerLines.add(c.toCsv());
            }
            Files.write(customersFile, customerLines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            // 3. Save Reservations
            List<String> reservationLines = new ArrayList<>();
            for (Reservation r : reservationService.getAllReservations()) {
                reservationLines.add(r.toCsv());
            }
            Files.write(reservationsFile, reservationLines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            System.out.println("[FileStorageService] Data saved successfully to: " + dataDir.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("[FileStorageService] Error saving data: " + e.getMessage());
        }
    }

    public void loadData(RoomService roomService, CustomerService customerService, ReservationService reservationService) {
        try {
            // 1. Load Rooms
            if (Files.exists(roomsFile)) {
                List<String> lines = Files.readAllLines(roomsFile);
                List<Room> loadedRooms = new ArrayList<>();
                for (String line : lines) {
                    if (!line.trim().isEmpty()) {
                        Room r = Room.fromCsv(line);
                        if (r != null) loadedRooms.add(r);
                    }
                }
                if (!loadedRooms.isEmpty()) {
                    roomService.clearAndLoad(loadedRooms);
                }
            }

            // 2. Load Customers
            if (Files.exists(customersFile)) {
                List<String> lines = Files.readAllLines(customersFile);
                List<Customer> loadedCustomers = new ArrayList<>();
                for (String line : lines) {
                    if (!line.trim().isEmpty()) {
                        Customer c = Customer.fromCsv(line);
                        if (c != null) loadedCustomers.add(c);
                    }
                }
                if (!loadedCustomers.isEmpty()) {
                    customerService.clearAndLoad(loadedCustomers);
                }
            }

            // 3. Load Reservations
            if (Files.exists(reservationsFile)) {
                List<String> lines = Files.readAllLines(reservationsFile);
                for (String line : lines) {
                    if (line.trim().isEmpty()) continue;
                    String[] parts = line.split(",");
                    if (parts.length >= 10) {
                        String resId = parts[0].trim();
                        String custId = parts[1].trim();
                        String name = parts[2].trim();
                        String email = parts[3].trim();
                        String phone = parts[4].trim();
                        String roomNum = parts[5].trim();
                        LocalDate checkIn = LocalDate.parse(parts[6].trim(), Reservation.DATE_FORMATTER);
                        LocalDate checkOut = LocalDate.parse(parts[7].trim(), Reservation.DATE_FORMATTER);
                        double price = Double.parseDouble(parts[8].trim());
                        ReservationStatus status = ReservationStatus.valueOf(parts[9].trim());

                        Customer cust = customerService.getCustomer(custId);
                        if (cust == null) {
                            cust = new Customer(custId, name, email, phone);
                            customerService.addCustomer(cust);
                        }

                        Room room = roomService.getRoom(roomNum);
                        if (room != null) {
                            Reservation r = new Reservation(resId, cust, room, checkIn, checkOut, price, status);
                            reservationService.loadReservationDirectly(r);
                        }
                    }
                }
            }
            System.out.println("[FileStorageService] Loaded data from disk.");
        } catch (Exception e) {
            System.err.println("[FileStorageService] Error loading data: " + e.getMessage());
        }
    }
}
