package com.hotel.model;

public enum RoomType {
    STANDARD("Standard Room", 100.0, 2),
    DELUXE("Deluxe Room", 180.0, 3),
    SUITE("Executive Suite", 320.0, 4),
    PENTHOUSE("Penthouse Suite", 600.0, 6);

    private final String displayName;
    private final double basePricePerNight;
    private final int maxCapacity;

    RoomType(String displayName, double basePricePerNight, int maxCapacity) {
        this.displayName = displayName;
        this.basePricePerNight = basePricePerNight;
        this.maxCapacity = maxCapacity;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getBasePricePerNight() {
        return basePricePerNight;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
