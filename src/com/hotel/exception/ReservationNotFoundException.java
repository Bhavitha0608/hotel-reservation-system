package com.hotel.exception;

public class ReservationNotFoundException extends HotelSystemException {
    public ReservationNotFoundException(String reservationId) {
        super("Reservation ID '" + reservationId + "' was not found in the system.");
    }
}
