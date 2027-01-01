package org.example.week2.day9;

import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class RoomScheduleService {

    private final JdbcBookingRepository repository;
    private final ScheduleFormatter formatter;

    public RoomScheduleService(
            JdbcBookingRepository repository,
            @Qualifier("shortScheduleFormatter") ScheduleFormatter formatter
    ) {
        this.repository = repository;
        this.formatter = formatter;
    }

    public void printSchedule(String roomName) {
        List<ScheduleRow> rows = repository.findByRoom(roomName);
        if (rows.isEmpty()) {
            System.out.println("No bookings found for room: " + roomName);
            return;
        }
        for (ScheduleRow row : rows) {
            System.out.println(formatter.format(row));
        }
    }
}