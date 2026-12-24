package org.example.week1.day1;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

public record Booking(
        long id,
        Room room,
        User user,
        LocalDateTime start,
        LocalDateTime end,
        BookingStatus status
) {

    public Booking {
        Objects.requireNonNull(room, "room");
        Objects.requireNonNull(user, "user");
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(end, "end");
        Objects.requireNonNull(status, "status");

        if (!end.isAfter(start)) {
            throw new IllegalArgumentException(
                    "Booking end time must be after start time"
            );
        }
    }

    public static Booking request(
            long id,
            Room room,
            User user,
            LocalDateTime start,
            LocalDateTime end,
            LocalDateTime now
    ) {
        return new Booking(
                id,
                room,
                user,
                start,
                end,
                new Pending(now)
        );
    }

    public Booking confirm(LocalDateTime at) {
        return new Booking(
                id,
                room,
                user,
                start,
                end,
                status.confirm(at)
        );
    }

    public Booking cancel(LocalDateTime at, String reason) {
        return new Booking(
                id,
                room,
                user,
                start,
                end,
                status.cancel(at, reason)
        );
    }

    public Duration duration() {
        return Duration.between(start, end);
    }

    public boolean isActive() {
        return status.isActive();
    }
}