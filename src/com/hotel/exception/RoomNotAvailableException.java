package com.hotel.exception;

public class RoomNotAvailableException extends HotelSystemException {
    public RoomNotAvailableException(String roomNumber) {
        super("Room #" + roomNumber + " is not available for the selected dates.");
    }

    public RoomNotAvailableException(String roomNumber, String details) {
        super("Room #" + roomNumber + " is not available: " + details);
    }
}
