package org.example.week1.day5;

import java.util.List;
import java.util.function.Supplier;

public class RaceDemo {

    private static final int ITERATIONS = 5_000_000;
    private static final int RUNS = 3;

    public static void main(String[] args) throws InterruptedException {
        List<Supplier<Counter>> counters = List.of(
                UnsafeCounter::new,
                VolatileCounter::new,
                SynchronizedCounter::new,
                AtomicCounter::new
        );

        for (Supplier<Counter> factory : counters) {
            for (int run = 1; run <= RUNS; run++) {
                Counter counter = factory.get();
                int actual = race(counter);
                System.out.println(counter.getClass().getSimpleName()
                        + ": expected=" + 2 * ITERATIONS + " actual=" + actual);
            }
        }
    }

    private static int race(Counter counter) throws InterruptedException {
        Runnable task = () -> {
            for (int i = 0; i < ITERATIONS; i++) {
                counter.increment();
            }
        };

        Thread first = new Thread(task);
        Thread second = new Thread(task);
        first.start();
        second.start();
        first.join();
        second.join();

        return counter.get();
    }
}
