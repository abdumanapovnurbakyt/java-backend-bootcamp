package org.example.week1.day4;

import org.example.week1.day1.Booking;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class BookingReports {

    private BookingReports() {
    }

    public static Map<Long, List<Long>> idsByRoom(List<Booking> all) {
        return all.stream()
                .collect(Collectors.groupingBy(booking -> booking.room().id(),
                        TreeMap::new,
                        Collectors.mapping(
                                Booking::id,
                                Collectors.toList())
                ));
    }

    public static Map<Long, Long> bookedMinutesByRoom(List<Booking> all) {
        return all.stream()
                .filter(BookingPredicates.active())
                .collect(Collectors.groupingBy(
                        booking -> booking.room().id(),
                        TreeMap::new,
                        Collectors.summingLong(booking -> booking.duration().toMinutes())
                ));
    }

    public static Map<Long, String> roomNamesById(List<Booking> all) {
        return all.stream()
                .collect(Collectors.toMap(
                        booking -> booking.room().id(),
                        booking -> booking.room().name(),
                        (existingName, newName) -> existingName,
                        TreeMap::new
                ));
    }

}
