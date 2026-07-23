package com.hotel.service;

import com.hotel.model.Room;
import com.hotel.model.RoomType;

import java.util.*;
import java.util.stream.Collectors;

public class RoomService {
    // Key: Room Number -> Value: Room object
    private final Map<String, Room> roomMap = new LinkedHashMap<>();

    public RoomService() {
        seedInitialRooms();
    }

    private void seedInitialRooms() {
        addRoom(new Room("101", RoomType.STANDARD, 100.0, true, "1 King Bed, Free WiFi, AC, TV"));
        addRoom(new Room("102", RoomType.STANDARD, 100.0, true, "1 King Bed, Free WiFi, AC, TV"));
        addRoom(new Room("103", RoomType.STANDARD, 105.0, true, "2 Twin Beds, Free WiFi, AC, TV"));
        addRoom(new Room("201", RoomType.DELUXE, 180.0, true, "Ocean View, Balcony, Mini Bar, WiFi, AC"));
        addRoom(new Room("202", RoomType.DELUXE, 180.0, true, "City View, Balcony, Mini Bar, WiFi, AC"));
        addRoom(new Room("301", RoomType.SUITE, 320.0, true, "Living Room, Jacuzzi, Ocean View, Mini Bar, Breakfast Included"));
        addRoom(new Room("302", RoomType.SUITE, 350.0, true, "Executive Lounge Access, Jacuzzi, Ocean View, King Bed"));
        addRoom(new Room("401", RoomType.PENTHOUSE, 600.0, true, "Private Pool, Rooftop View, Butler Service, Luxury Amenities"));
    }

    public void addRoom(Room room) {
        roomMap.put(room.getRoomNumber(), room);
    }

    public Room getRoom(String roomNumber) {
        return roomMap.get(roomNumber);
    }

    public List<Room> getAllRooms() {
        return new ArrayList<>(roomMap.values());
    }

    public List<Room> getAvailableRooms() {
        return roomMap.values().stream()
                .filter(Room::isAvailable)
                .collect(Collectors.toList());
    }

    public List<Room> filterRooms(RoomType type, Double maxPrice) {
        return roomMap.values().stream()
                .filter(r -> type == null || r.getType() == type)
                .filter(r -> maxPrice == null || r.getPricePerNight() <= maxPrice)
                .collect(Collectors.toList());
    }

    public boolean exists(String roomNumber) {
        return roomMap.containsKey(roomNumber);
    }

    public void clearAndLoad(List<Room> rooms) {
        roomMap.clear();
        for (Room room : rooms) {
            roomMap.put(room.getRoomNumber(), room);
        }
    }
}
