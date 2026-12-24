package org.example.week1.day4;

public record RoomLoad(long roomId, String roomName, long activeBookings, long bookedMinutes, double loadPercent) {

    public RoomLoad {

        if (roomName == null || roomName.isBlank()) {
            throw new IllegalArgumentException("roomName must not be null or blank, got: " + roomName);
        }

        if (roomId < 0) {
            throw new IllegalArgumentException("roomId must not be negative, got: " + roomId);
        }

        if (activeBookings < 0) {
            throw new IllegalArgumentException("activeBookings must not be negative, got: " + activeBookings);
        }

        if (bookedMinutes < 0) {
            throw new IllegalArgumentException("bookedMinutes must not be negative, got: " + bookedMinutes);
        }

        if (Double.isNaN(loadPercent) || loadPercent < 0) {
            throw new IllegalArgumentException("loadPercent must not be negative or NaN, got: " + loadPercent);
        }
    }
}
