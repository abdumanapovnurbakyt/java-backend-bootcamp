package org.example.week1.day1;

import java.time.LocalDateTime;

public sealed interface BookingStatus
        permits Pending, Confirmed, Cancelled {

    String label();

    boolean isActive();

    BookingStatus confirm(LocalDateTime at);

    BookingStatus cancel(LocalDateTime at, String reason);
}