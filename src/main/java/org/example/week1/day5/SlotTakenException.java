package org.example.week1.day5;

import java.time.LocalDateTime;

public class SlotTakenException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public SlotTakenException(long roomId, LocalDateTime start, LocalDateTime end) {
        super(String.format("Room %d is already booked for interval [%s - %s]", roomId, start, end));
    }
}