package com.hotel.exception;

public class HotelSystemException extends Exception {
    public HotelSystemException(String message) {
        super(message);
    }

    public HotelSystemException(String message, Throwable cause) {
        super(message, cause);
    }
}
