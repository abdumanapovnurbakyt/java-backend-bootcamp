package org.example.week1.day5;

public class UnsafeCounter implements Counter {

    private int count;

    @Override
    public void increment() {
        count++;
    }

    @Override
    public int get() {
        return count;
    }
}
