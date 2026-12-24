package org.example.week1.day4;

import org.example.week1.day1.Booking;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

public final class RoomLoadReport {

    private RoomLoadReport() {
    }

    public static List<RoomLoad> roomLoads(List<Booking> all, Duration workDay) {

        Objects.requireNonNull(workDay, "workDay");

        long workDayMinutes = workDay.toMinutes();

        if (workDayMinutes <= 0) {
            throw new IllegalArgumentException("workDay must be positive, got: " + workDay);
        }

        Map<Long, LongSummaryStatistics> activeStats = all.stream()
                .filter(BookingPredicates.active())
                .collect(Collectors.groupingBy(
                        booking -> booking.room().id(),
                        Collectors.summarizingLong(booking -> booking.duration().toMinutes())
                ));

        return BookingReports.roomNamesById(all).entrySet().stream()
                .map(entry -> toRoomLoad(
                        entry.getKey(),
                        entry.getValue(),
                        activeStats.getOrDefault(entry.getKey(), new LongSummaryStatistics()),
                        workDayMinutes
                ))
                .toList();
    }

    private static RoomLoad toRoomLoad(
            long roomId,
            String roomName,
            LongSummaryStatistics stats,
            long workDayMinutes
    ) {
        long activeBookings = stats.getCount();
        long bookedMinutes = stats.getSum();
        double loadPercent = (bookedMinutes * 100.0) / workDayMinutes;

        return new RoomLoad(roomId, roomName, activeBookings, bookedMinutes, loadPercent);
    }

    public static List<RoomLoad> topRooms(List<Booking> all, Duration workDay, int n) {

        if (n < 0) {
            throw new IllegalArgumentException("n must not be negative, got: " + n);
        }

        Comparator<RoomLoad> byDemand = Comparator
                .comparingLong(RoomLoad::bookedMinutes).reversed()
                .thenComparing(Comparator.comparingLong(RoomLoad::activeBookings).reversed())
                .thenComparingLong(RoomLoad::roomId);

        return roomLoads(all, workDay).stream()
                .sorted(byDemand)
                .limit(n)
                .toList();
    }
}

