package org.example.week1.day5;

public class StopFlagDemo {

    private static boolean running = true;

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            long n = 0;
            while (running) {
                n++;
            }
        });

        worker.setDaemon(true);
        worker.start();

        Thread.sleep(1000);
        running = false;

        worker.join(3000);
        System.out.println("alive = " + worker.isAlive());
    }
}
