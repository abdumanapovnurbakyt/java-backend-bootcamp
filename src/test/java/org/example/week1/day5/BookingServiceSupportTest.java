package org.example.week1.day5;

import org.example.week1.day1.Booking;
import org.example.week1.day1.Room;
import org.example.week1.day1.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookingServiceSupportTest {

    private static final Room ROOM = new Room(1, "Alpha", 8);
    private static final User USER = new User(1, "Test User", "user@example.com");

    private final List<Booking> existing = List.of(
            Booking.request(1, ROOM, USER, at(10, 0), at(11, 0), at(9, 0))
    );

    @Test
    void overlappingIntervalThrows() {
        assertThrows(SlotTakenException.class, () ->
                BookingServiceSupport.checkNoConflict(existing, ROOM.id(), at(10, 30), at(11, 30)));
    }

    @Test
    void adjacentIntervalIsAllowed() {
        assertDoesNotThrow(() ->
                BookingServiceSupport.checkNoConflict(existing, ROOM.id(), at(11, 0), at(12, 0)));
    }

    @Test
    void cancelledBookingDoesNotOccupySlot() {
        List<Booking> cancelled = List.of(existing.get(0).cancel(at(9, 30), "Встреча отменена"));

        assertDoesNotThrow(() ->
                BookingServiceSupport.checkNoConflict(cancelled, ROOM.id(), at(10, 0), at(11, 0)));
    }

    private static LocalDateTime at(int hour, int minute) {
        return LocalDateTime.of(2026, 3, 2, hour, minute);
    }
}