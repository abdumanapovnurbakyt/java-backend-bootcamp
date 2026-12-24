package org.example.week1.day5;

import org.example.week1.day1.Booking;
import org.example.week1.day1.Room;
import org.example.week1.day1.User;
import org.example.week1.day4.BookingPredicates;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class GlobalLockBookingService implements BookingService {

    private final List<Booking> bookings = new ArrayList<>();

    private final AtomicLong idGenerator = new AtomicLong(0);

    private final long simulatedLatencyMillis;

    public GlobalLockBookingService(long simulatedLatencyMillis) {
        this.simulatedLatencyMillis = simulatedLatencyMillis;
    }

    @Override
    public synchronized Booking book(Room room, User user, LocalDateTime start, LocalDateTime end) {
        BookingServiceSupport.checkNoConflict(bookings, room.id(), start, end);
        BookingServiceSupport.pause(simulatedLatencyMillis);

        Booking booking = Booking.request(
                idGenerator.incrementAndGet(),
                room,
                user,
                start,
                end,
                LocalDateTime.now()
        );
        bookings.add(booking);
        return booking;
    }

    @Override
    public synchronized long countActive(long roomId) {
        return bookings.stream()
                .filter(BookingPredicates.forRoom(roomId).and(BookingPredicates.active()))
                .count();
    }
}