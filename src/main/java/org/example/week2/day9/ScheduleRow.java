package org.example.week2.day9;

import java.time.LocalDateTime;

public record ScheduleRow(
        long id,
        String roomName,
        String userName,
        LocalDateTime startAt,
        LocalDateTime endAt,
        String status) {
}
