package org.example.week1.day5;

import org.example.week1.day1.Booking;
import org.example.week1.day4.BookingPredicates;

import java.time.LocalDateTime;
import java.util.List;

final class BookingServiceSupport {

    private BookingServiceSupport() {
        throw new AssertionError("Utility class");
    }

    static void checkNoConflict(List<Booking> bookings, long roomId, LocalDateTime newStart, LocalDateTime newEnd) {
        boolean hasConflict = bookings.stream()
                .filter(BookingPredicates.forRoom(roomId).and(BookingPredicates.active()))
                .anyMatch(existing -> newStart.isBefore(existing.end()) && existing.start().isBefore(newEnd));

        if (hasConflict) {
            throw new SlotTakenException(roomId, newStart, newEnd);
        }
    }

    static void pause(long millis) {
        if (millis <= 0) {
            return;
        }
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted during booking latency", e);
        }
    }
}