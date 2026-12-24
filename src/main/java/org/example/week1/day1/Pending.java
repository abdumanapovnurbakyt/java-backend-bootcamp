package org.example.week1.day1;

import java.time.LocalDateTime;
import java.util.Objects;

public record Pending(LocalDateTime requestedAt)
        implements BookingStatus {

    public Pending {
        Objects.requireNonNull(requestedAt, "requestedAt");
    }

    @Override
    public String label() {
        return "Ожидает подтверждения";
    }

    @Override
    public boolean isActive() {
        return true;
    }

    @Override
    public BookingStatus confirm(LocalDateTime at) {
        return new Confirmed(at);
    }

    @Override
    public BookingStatus cancel(LocalDateTime at, String reason) {
        return new Cancelled(at, reason);
    }
}