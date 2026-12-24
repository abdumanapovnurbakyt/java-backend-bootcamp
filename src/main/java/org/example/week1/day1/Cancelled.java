package org.example.week1.day1;

import java.time.LocalDateTime;
import java.util.Objects;

public record Cancelled(
        LocalDateTime cancelledAt,
        String reason
) implements BookingStatus {

    public Cancelled {
        Objects.requireNonNull(cancelledAt, "cancelledAt");
    }

    @Override
    public String label() {
        return "Отменена";
    }

    @Override
    public boolean isActive() {
        return false;
    }

    @Override
    public BookingStatus confirm(LocalDateTime at) {
        throw new IllegalStateException(
                "Cannot confirm a cancelled booking"
        );
    }

    @Override
    public BookingStatus cancel(LocalDateTime at, String reason) {
        throw new IllegalStateException(
                "Booking is already cancelled"
        );
    }
}