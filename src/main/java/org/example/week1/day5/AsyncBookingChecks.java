package org.example.week1.day5;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

public final class AsyncBookingChecks {

    private AsyncBookingChecks() {
        throw new AssertionError("Utility class");
    }

    public static CompletableFuture<Boolean> userExists(long userId, Executor executor) {
        return CompletableFuture.supplyAsync(() -> {
            BookingServiceSupport.pause(300);
            return userId > 0;
        }, executor);
    }

    public static CompletableFuture<Boolean> roomAvailable(long roomId, Executor executor) {
        return CompletableFuture.supplyAsync(() -> {
            // 98 имитирует зависший сервис, 99 упавший
            BookingServiceSupport.pause(roomId == 98 ? 3000 : 300);
            if (roomId == 99) {
                throw new IllegalStateException("room service down");
            }
            return roomId <= 10;
        }, executor);
    }

    public static CompletableFuture<String> confirm(long userId, long roomId, Executor executor) {
        CompletableFuture<Boolean> userFuture = userExists(userId, executor);
        CompletableFuture<Boolean> roomFuture = roomAvailable(roomId, executor);

        return userFuture
                .thenCombine(roomFuture, (exists, available) ->
                        exists && available ? "CONFIRMED" : "REJECTED")
                .orTimeout(1, TimeUnit.SECONDS)
                .exceptionally(ex -> {
                    System.err.println("Booking check failed: " + ex);
                    return "UNKNOWN";
                });
    }
}
