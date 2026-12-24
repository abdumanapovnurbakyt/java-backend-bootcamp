package org.example.week1.day4;

import org.example.week1.day1.Booking;
import org.example.week1.day2.BookingStore;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class BookingQueries {

    private BookingQueries() {
    }

    public static List<Long> activeIdsInRoom(List<Booking> all, long roomId) {
        return all.stream()
                .filter(BookingPredicates.active().and(BookingPredicates.forRoom(roomId)))
                .sorted(BookingStore.BY_TIME)
                .map(Booking::id)
                .toList();
    }

    public static List<String> activeRoomNames(List<Booking> all) {
        return all.stream()
                .filter(BookingPredicates.active())
                .map(booking -> booking.room().name())
                .distinct()
                .sorted()
                .toList();
    }

    public static long bookedMinutes(List<Booking> all, long roomId) {
        return all.stream()
                .filter(BookingPredicates.active().and(BookingPredicates.forRoom(roomId)))
                .mapToLong(booking -> booking.duration().toMinutes())
                .sum();
    }

    public static Optional<Booking> longestActive(List<Booking> all) {
        return all.stream()
                .filter(BookingPredicates.active())
                .max(Comparator.comparing(Booking::duration));
    }
}
