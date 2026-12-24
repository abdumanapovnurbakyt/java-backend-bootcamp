package org.example.week1.day2;

import org.example.week1.day1.Booking;
import org.example.week1.day1.Room;
import org.example.week1.day1.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BookingStoreTest {

    private static final User USER = new User(1, "Test User", "user@example.com");

    @Test
    void byRoomKeepsRoomsThatDifferOnlyInCapacity() {
        Room small = new Room(10, "Alpha", 8);
        Room large = new Room(10, "Alpha", 20);
        Booking inSmall = Booking.request(1, small, USER, at(10), at(11), at(9));
        Booking inLarge = Booking.request(2, large, USER, at(12), at(13), at(9));

        BookingStore store = new BookingStore();
        store.add(inSmall);
        store.add(inLarge);

        assertEquals(
                Map.of(small, List.of(inSmall), large, List.of(inLarge)),
                store.byRoom()
        );
    }

    private static LocalDateTime at(int hour) {
        return LocalDateTime.of(2026, 3, 2, hour, 0);
    }
}
