package com.yule;

public class ThreadLocalTest {
    private static ThreadLocal<String> threadLocal = new ThreadLocal<>();

    public static void main(String[] args) {
        threadLocal.set("Main Message");

        new Thread(() -> {
                System.out.println(Thread.currentThread().getName() + ":" + threadLocal.get());
        }).start();

        System.out.println(Thread.currentThread().getName() + ":" + threadLocal.get());
        threadLocal.remove();
        System.out.println(Thread.currentThread().getName() + ":" + threadLocal.get());
    }
}
