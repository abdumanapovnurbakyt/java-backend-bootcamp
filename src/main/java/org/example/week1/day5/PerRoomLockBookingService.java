package org.example.week1.day5;

import org.example.week1.day1.Booking;
import org.example.week1.day1.Room;
import org.example.week1.day1.User;
import org.example.week1.day4.BookingPredicates;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;


public class PerRoomLockBookingService implements BookingService {

    private final ConcurrentHashMap<Long, List<Booking>> bookingsByRoom = new ConcurrentHashMap<>();

    private final AtomicLong idGenerator = new AtomicLong(0);

    private final long simulatedLatencyMillis;

    public PerRoomLockBookingService(long simulatedLatencyMillis) {
        this.simulatedLatencyMillis = simulatedLatencyMillis;
    }

    @Override
    public Booking book(Room room, User user, LocalDateTime start, LocalDateTime end) {
        List<Booking> roomBookings = bookingsByRoom.computeIfAbsent(room.id(), id -> new ArrayList<>());

        synchronized (roomBookings) {
            BookingServiceSupport.checkNoConflict(roomBookings, room.id(), start, end);
            BookingServiceSupport.pause(simulatedLatencyMillis);

            Booking booking = Booking.request(
                    idGenerator.incrementAndGet(),
                    room,
                    user,
                    start,
                    end,
                    LocalDateTime.now()
            );
            roomBookings.add(booking);
            return booking;
        }
    }

    @Override
    public long countActive(long roomId) {
        List<Booking> roomBookings = bookingsByRoom.get(roomId);
        if (roomBookings == null) {
            return 0;
        }
        synchronized (roomBookings) {
            return roomBookings.stream()
                    .filter(BookingPredicates.forRoom(roomId).and(BookingPredicates.active()))
                    .count();
        }
    }
}