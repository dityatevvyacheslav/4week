package org.example;

public class ThreadTask2 {
    private volatile boolean thread1WantsLock1 = false;
    private volatile boolean thread2WantsLock2 = false;
    private int thread1Attempts = 0;
    private int thread2Attempts = 0;

    public void method1() {
        while (true) {
            thread1WantsLock1 = true;
            System.out.println(Thread.currentThread().getName() + " хочет lock1");

            if (thread2WantsLock2) {
                System.out.println(Thread.currentThread().getName() + ": уступаю thread 2");
                thread1WantsLock1 = false;
                thread1Attempts++;
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
                continue;
            }

            System.out.println(Thread.currentThread().getName() + " работает с lock1");
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            System.out.println(Thread.currentThread().getName() + " пытается получить lock2");
            thread1WantsLock1 = false;

            if (tryGetLock2()) {
                return;
            }
        }
    }

    public void method2() {
        while (true) {
            thread2WantsLock2 = true;
            System.out.println(Thread.currentThread().getName() + " хочет lock2");

            if (thread1WantsLock1) {
                System.out.println(Thread.currentThread().getName() + ": уступаю thread 1");
                thread2WantsLock2 = false;
                thread2Attempts++;
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
                continue;
            }

            System.out.println(Thread.currentThread().getName() + " работает с lock2");
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            System.out.println(Thread.currentThread().getName() + " пытается получить lock1");
            thread2WantsLock2 = false;

            if (tryGetLock1()) {
                return;
            }
        }
    }

    private boolean tryGetLock2() {
        System.out.println(Thread.currentThread().getName() + " проверяет возможность взять lock2");

        if (thread2WantsLock2) {
            System.out.println(Thread.currentThread().getName() + ": Thread-2 хочет lock2");
            return false;
        }

        System.out.println(Thread.currentThread().getName() + " УСПЕШНО захватил оба lock");
        System.out.println("=== Thread-1 попыток: " + thread1Attempts + " ===");
        return true;
    }

    private boolean tryGetLock1() {
        System.out.println(Thread.currentThread().getName() + " проверяет возможность взять lock1");

        if (thread1WantsLock1) {
            System.out.println(Thread.currentThread().getName() + ": Thread-1 хочет lock1");
            return false;
        }

        System.out.println(Thread.currentThread().getName() + " УСПЕШНО захватил оба lock");
        System.out.println("=== Thread-2 попыток: " + thread2Attempts + " ===");
        return true;
    }

    public static void main(String[] args) {
        ThreadTask2 example = new ThreadTask2();

        Thread thread1 = new Thread(() -> {
            example.method1();
        }, "Thread-1");

        Thread thread2 = new Thread(() -> {
            example.method2();
        }, "Thread-2");

        System.out.println("=== ЗАПУСК LIVELOCK ===");
        thread1.start();
        thread2.start();

        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("=== ПРЕРЫВАЕМ LIVELOCK ===");
        thread1.interrupt();
        thread2.interrupt();

        try {
            thread1.join(1000);
            thread2.join(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("=== ПРОГРАММА ЗАВЕРШЕНА ===");
        System.out.println("Thread-1 сделал " + example.thread1Attempts + " попыток");
        System.out.println("Thread-2 сделал " + example.thread2Attempts + " попыток");
    }
}