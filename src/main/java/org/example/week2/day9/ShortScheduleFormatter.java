package org.example.week2.day9;

import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;

@Component
public class ShortScheduleFormatter implements ScheduleFormatter {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public String format(ScheduleRow row) {
        return "[%s - %s] %s - %s".formatted(
                row.startAt().format(FORMATTER),
                row.endAt().format(FORMATTER),
                row.roomName(),
                row.status()
        );
    }
}