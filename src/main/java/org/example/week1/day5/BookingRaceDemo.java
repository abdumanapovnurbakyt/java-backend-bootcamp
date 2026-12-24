package org.example.week1.day5;

import org.example.week1.day1.Room;
import org.example.week1.day1.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicLong;

public class BookingRaceDemo {

    private static final int THREADS = 8;
    private static final long LATENCY_MILLIS = 50;
    private static final User USER = new User(1, "Test User", "user@example.com");
    private static final LocalDateTime START = LocalDateTime.of(2026, 3, 2, 10, 0);
    private static final LocalDateTime END = START.plusHours(1);

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        System.out.println("8 threads, one slot:");
        oneSlot(new UnsafeBookingService(LATENCY_MILLIS));
        oneSlot(new GlobalLockBookingService(LATENCY_MILLIS));
        oneSlot(new PerRoomLockBookingService(LATENCY_MILLIS));

        System.out.println("8 threads, 8 different rooms:");
        differentRooms(new GlobalLockBookingService(LATENCY_MILLIS));
        differentRooms(new PerRoomLockBookingService(LATENCY_MILLIS));
    }

    private static void oneSlot(BookingService service) throws InterruptedException, ExecutionException {
        List<Boolean> results = Concurrently.run(THREADS, () -> tryBook(service, 1));
        System.out.println("  " + name(service) + ": successes=" + successes(results));
    }

    private static void differentRooms(BookingService service) throws InterruptedException, ExecutionException {
        AtomicLong roomIds = new AtomicLong();
        long startedAt = System.nanoTime();
        List<Boolean> results = Concurrently.run(THREADS, () -> tryBook(service, roomIds.incrementAndGet()));
        long elapsedMillis = (System.nanoTime() - startedAt) / 1_000_000;
        System.out.println("  " + name(service) + ": successes=" + successes(results)
                + ", " + elapsedMillis + " ms");
    }

    private static boolean tryBook(BookingService service, long roomId) {
        try {
            service.book(new Room(roomId, "Room " + roomId, 4), USER, START, END);
            return true;
        } catch (SlotTakenException e) {
            return false;
        }
    }

    private static long successes(List<Boolean> results) {
        return results.stream().filter(success -> success).count();
    }

    private static String name(BookingService service) {
        return service.getClass().getSimpleName();
    }
}
