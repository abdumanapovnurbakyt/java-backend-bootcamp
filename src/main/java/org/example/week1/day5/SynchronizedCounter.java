package org.example.week1.day5;

public class SynchronizedCounter implements Counter {

    private int count;

    @Override
    public synchronized void increment() {
        count++;
    }

    @Override
    public synchronized int get() {
        return count;
    }
}
