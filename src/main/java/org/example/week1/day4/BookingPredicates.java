package org.example.week1.day4;

import org.example.week1.day1.Booking;

import java.time.Duration;
import java.util.Objects;
import java.util.function.Predicate;

public final class BookingPredicates {

    private BookingPredicates() {
    }

    public static Predicate<Booking> active() {
        return Booking::isActive;
    }

    public static Predicate<Booking> forRoom(long roomId) {
        return booking -> booking.room().id() == roomId;
    }

    public static Predicate<Booking> longerThan(Duration d) {
        Objects.requireNonNull(d, "d");
        return booking -> booking.duration().compareTo(d) > 0;
    }
}
