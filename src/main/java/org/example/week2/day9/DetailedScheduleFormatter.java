package org.example.week2.day9;

import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;

@Component
public class DetailedScheduleFormatter implements ScheduleFormatter {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override
    public String format(ScheduleRow row) {
        return """
                #%d | Room: %s | User: %s
                Time: %s - %s
                Status: %s
                """.formatted(
                row.id(),
                row.roomName(),
                row.userName(),
                row.startAt().format(FORMATTER),
                row.endAt().format(FORMATTER),
                row.status()
        ).stripTrailing();
    }
}