package org.example.week1.day5;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class Concurrently {

    private Concurrently() {
        throw new AssertionError("Utility class");
    }

    public static <T> List<T> run(int threads, Callable<T> task)
            throws InterruptedException, ExecutionException {
        if (threads <= 0) {
            throw new IllegalArgumentException("threads must be positive, got: " + threads);
        }
        Objects.requireNonNull(task, "task");

        // Потоков должно быть столько же, сколько задач: иначе часть задач
        // останется в очереди и ready никогда не дойдёт до нуля
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);

        try {
            List<Future<T>> futures = new ArrayList<>(threads);
            for (int i = 0; i < threads; i++) {
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    start.await();
                    return task.call();
                }));
            }

            ready.await();
            start.countDown();

            List<T> results = new ArrayList<>(threads);
            for (Future<T> future : futures) {
                results.add(future.get());
            }
            return results;
        } finally {
            // Именно shutdownNow: прерывает потоки, которые могли остаться ждать start
            pool.shutdownNow();
        }
    }
}
