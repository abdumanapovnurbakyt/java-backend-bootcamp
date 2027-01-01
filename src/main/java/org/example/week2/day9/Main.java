package org.example.week2.day9;

import java.sql.SQLException;
import java.time.LocalDateTime;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Main {

    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext ctx =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {

            RoomScheduleService service = ctx.getBean(RoomScheduleService.class);
            JdbcBookingRepository repository = ctx.getBean(JdbcBookingRepository.class);

            System.out.println("=== 1. Alpha schedule ===");
            service.printSchedule("Alpha");

            System.out.println("=== 2. cancel(2) twice ===");
            System.out.println(repository.cancel(2));
            System.out.println(repository.cancel(2));

            System.out.println("=== 3. reschedule(3) with invalid range ===");
            try {
                repository.reschedule(
                        3,
                        LocalDateTime.of(2026, 3, 2, 18, 0),
                        LocalDateTime.of(2026, 3, 2, 17, 0)
                );
            } catch (RuntimeException e) {
                Throwable cause = e.getCause();
                System.out.println("Exception: " + e.getMessage());
                if (cause != null) {
                    System.out.println("Cause: " + cause.getClass().getName() + " - " + cause.getMessage());
                    if (cause instanceof SQLException sqlEx) {
                        System.out.println("SQLState: " + sqlEx.getSQLState());
                    }
                }
            }
            service.printSchedule("Alpha");

            System.out.println("=== 4. reschedule(3) to 2026-03-02 17:00-18:00 ===");
            long newId = repository.reschedule(
                    3,
                    LocalDateTime.of(2026, 3, 2, 17, 0),
                    LocalDateTime.of(2026, 3, 2, 18, 0)
            );
            System.out.println("New id: " + newId);

            System.out.println("=== 5. Duplicate reschedule(3) ===");
            try {
                repository.reschedule(
                        3,
                        LocalDateTime.of(2026, 3, 3, 10, 0),
                        LocalDateTime.of(2026, 3, 3, 11, 0)
                );
            } catch (IllegalStateException e) {
                System.out.println("Expected IllegalStateException: " + e.getMessage());
            }

            System.out.println("=== 6. Alpha schedule (final) ===");
            service.printSchedule("Alpha");
        }
    }
}