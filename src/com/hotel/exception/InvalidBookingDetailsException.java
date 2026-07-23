package com.hotel.exception;

public class InvalidBookingDetailsException extends HotelSystemException {
    public InvalidBookingDetailsException(String message) {
        super(message);
    }
}
