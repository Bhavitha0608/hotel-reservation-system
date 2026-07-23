package com.hotel.model;

import java.io.Serializable;
import java.util.Objects;

public class Room implements Serializable {
    private static final long serialVersionUID = 1L;

    private String roomNumber;
    private RoomType type;
    private double pricePerNight;
    private boolean isAvailable;
    private String amenities;

    public Room(String roomNumber, RoomType type, double pricePerNight, boolean isAvailable, String amenities) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.pricePerNight = pricePerNight;
        this.isAvailable = isAvailable;
        this.amenities = amenities;
    }

    public Room(String roomNumber, RoomType type, double pricePerNight) {
        this(roomNumber, type, pricePerNight, true, "WiFi, TV, AC");
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public RoomType getType() {
        return type;
    }

    public void setType(RoomType type) {
        this.type = type;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(double pricePerNight) {
        this.pricePerNight = pricePerNight;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public String getAmenities() {
        return amenities;
    }

    public void setAmenities(String amenities) {
        this.amenities = amenities;
    }

    public String toCsv() {
        return String.join(",", roomNumber, type.name(), String.valueOf(pricePerNight), String.valueOf(isAvailable), "\"" + amenities + "\"");
    }

    public static Room fromCsv(String csvLine) {
        String[] parts = csvLine.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
        if (parts.length < 5) return null;
        String number = parts[0].trim();
        RoomType type = RoomType.valueOf(parts[1].trim());
        double price = Double.parseDouble(parts[2].trim());
        boolean available = Boolean.parseBoolean(parts[3].trim());
        String amenities = parts[4].replace("\"", "").trim();
        return new Room(number, type, price, available, amenities);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Room room = (Room) o;
        return Objects.equals(roomNumber, room.roomNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(roomNumber);
    }

    @Override
    public String toString() {
        return "Room #" + roomNumber + " [" + type.getDisplayName() + "] - $" + pricePerNight + "/night - " + (isAvailable ? "Available" : "Occupied");
    }
}
