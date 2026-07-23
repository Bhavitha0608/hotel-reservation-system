package com.hotel.service;

import com.hotel.exception.InvalidBookingDetailsException;
import com.hotel.exception.ReservationNotFoundException;
import com.hotel.exception.RoomNotAvailableException;
import com.hotel.model.Customer;
import com.hotel.model.Reservation;
import com.hotel.model.ReservationStatus;
import com.hotel.model.Room;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class ReservationService {
    private final Map<String, Reservation> reservationMap = new LinkedHashMap<>();
    private final RoomService roomService;
    private final CustomerService customerService;
    private final AtomicInteger reservationCounter = new AtomicInteger(1000);

    public ReservationService(RoomService roomService, CustomerService customerService) {
        this.roomService = roomService;
        this.customerService = customerService;
    }

    public Reservation createReservation(Customer customer, String roomNumber, LocalDate checkIn, LocalDate checkOut)
            throws RoomNotAvailableException, InvalidBookingDetailsException {

        validateDates(checkIn, checkOut);

        Room room = roomService.getRoom(roomNumber);
        if (room == null) {
            throw new RoomNotAvailableException(roomNumber, "Room does not exist.");
        }

        if (!isRoomAvailable(roomNumber, checkIn, checkOut)) {
            throw new RoomNotAvailableException(roomNumber, "Room is already booked for the selected dates (" + checkIn + " to " + checkOut + ").");
        }

        customerService.addCustomer(customer);

        String resId = "RES-" + reservationCounter.incrementAndGet();
        Reservation reservation = new Reservation(resId, customer, room, checkIn, checkOut);
        reservationMap.put(resId, reservation);

        return reservation;
    }

    public boolean isRoomAvailable(String roomNumber, LocalDate checkIn, LocalDate checkOut) {
        for (Reservation res : reservationMap.values()) {
            if (res.getRoom().getRoomNumber().equals(roomNumber) && res.getStatus() != ReservationStatus.CANCELLED) {
                if (res.overlapsWith(checkIn, checkOut)) {
                    return false;
                }
            }
        }
        return true;
    }

    public Reservation getReservation(String reservationId) throws ReservationNotFoundException {
        Reservation res = reservationMap.get(reservationId);
        if (res == null) {
            throw new ReservationNotFoundException(reservationId);
        }
        return res;
    }

    public Reservation updateReservationDates(String reservationId, LocalDate newCheckIn, LocalDate newCheckOut)
            throws ReservationNotFoundException, InvalidBookingDetailsException, RoomNotAvailableException {

        validateDates(newCheckIn, newCheckOut);

        Reservation reservation = getReservation(reservationId);
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new InvalidBookingDetailsException("Cannot update a cancelled reservation.");
        }

        String roomNumber = reservation.getRoom().getRoomNumber();

        // Check availability excluding current reservation
        for (Reservation res : reservationMap.values()) {
            if (!res.getReservationId().equals(reservationId) &&
                res.getRoom().getRoomNumber().equals(roomNumber) &&
                res.getStatus() != ReservationStatus.CANCELLED) {

                if (res.overlapsWith(newCheckIn, newCheckOut)) {
                    throw new RoomNotAvailableException(roomNumber, "Conflict with another booking for new dates.");
                }
            }
        }

        reservation.setCheckInDate(newCheckIn);
        reservation.setCheckOutDate(newCheckOut);
        return reservation;
    }

    public Reservation cancelReservation(String reservationId) throws ReservationNotFoundException, InvalidBookingDetailsException {
        Reservation reservation = getReservation(reservationId);
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new InvalidBookingDetailsException("Reservation #" + reservationId + " is already cancelled.");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        return reservation;
    }

    public List<Reservation> getAllReservations() {
        return new ArrayList<>(reservationMap.values());
    }

    public List<Reservation> getActiveReservations() {
        return reservationMap.values().stream()
                .filter(r -> r.getStatus() != ReservationStatus.CANCELLED)
                .collect(Collectors.toList());
    }

    public List<Reservation> getReservationsByCustomer(String customerIdOrEmail) {
        return reservationMap.values().stream()
                .filter(r -> r.getCustomer().getCustomerId().equalsIgnoreCase(customerIdOrEmail) ||
                             r.getCustomer().getEmail().equalsIgnoreCase(customerIdOrEmail))
                .collect(Collectors.toList());
    }

    private void validateDates(LocalDate checkIn, LocalDate checkOut) throws InvalidBookingDetailsException {
        if (checkIn == null || checkOut == null) {
            throw new InvalidBookingDetailsException("Check-in and Check-out dates cannot be null.");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new InvalidBookingDetailsException("Check-in date cannot be in the past (" + checkIn + ").");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidBookingDetailsException("Check-out date (" + checkOut + ") must be after check-in date (" + checkIn + ").");
        }
    }

    public void loadReservationDirectly(Reservation res) {
        reservationMap.put(res.getReservationId(), res);
        try {
            int numericPart = Integer.parseInt(res.getReservationId().replace("RES-", ""));
            if (numericPart >= reservationCounter.get()) {
                reservationCounter.set(numericPart);
            }
        } catch (NumberFormatException ignored) {}
    }

    public void clearAndLoad(List<Reservation> list) {
        reservationMap.clear();
        for (Reservation r : list) {
            loadReservationDirectly(r);
        }
    }
}
