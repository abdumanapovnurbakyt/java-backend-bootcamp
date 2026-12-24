package org.example.week1.day1;

import java.time.LocalDateTime;
import java.util.Objects;

public record Confirmed(LocalDateTime confirmedAt)
        implements BookingStatus {

    public Confirmed {
        Objects.requireNonNull(confirmedAt, "confirmedAt");
    }

    @Override
    public String label() {
        return "Подтверждена";
    }

    @Override
    public boolean isActive() {
        return true;
    }

    @Override
    public BookingStatus confirm(LocalDateTime at) {
        throw new IllegalStateException(
                "Booking is already confirmed"
        );
    }

    @Override
    public BookingStatus cancel(LocalDateTime at, String reason) {
        return new Cancelled(at, reason);
    }
}