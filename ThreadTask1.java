package org.example;

public class ThreadTask1 {
    private final Object lock1 = new Object();
    private final Object lock2 = new Object();

    public void method1() {
        synchronized (lock1) {
            System.out.println(Thread.currentThread().getName() + " захватил lock1");

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }


            System.out.println(Thread.currentThread().getName() + " пытается захватить lock2");
            synchronized (lock2) {
                System.out.println(Thread.currentThread().getName() + " захватил lock2");
            }
        }
    }

    public void method2() {
        synchronized (lock2) {
            System.out.println(Thread.currentThread().getName() + " захватил lock2");

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            System.out.println(Thread.currentThread().getName() + " пытается захватить lock1");
            synchronized (lock1) {
                System.out.println(Thread.currentThread().getName() + " захватил lock1");
            }
        }
    }

    public static void main(String[] args) {
        ThreadTask1 example = new ThreadTask1();

        Thread thread1 = new Thread(() -> {
            while (true) {
                example.method1();
            }
        }, "Thread-1");

        Thread thread2 = new Thread(() -> {
            while (true) {
                example.method2();
            }
        }, "Thread-2");

        thread1.start();
        thread2.start();

        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Программа завершена");
    }
}