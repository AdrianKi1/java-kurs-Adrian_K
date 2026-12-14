package org.example.ordersystemconcurrency;

import java.math.BigDecimal;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class OrderQueueProcessor {

    private final OrderQueue orderQueue = new OrderQueue();

    private final AtomicInteger processedCount = new AtomicInteger(0);
    private final AtomicInteger rejectedCount = new AtomicInteger(0);

    private final ConcurrentHashMap<String, Integer> customerOrders = new ConcurrentHashMap<>();

    public void produceOrders() throws InterruptedException {

        for (int i = 1; i <= 30; i++) {
            String customer = "Klient " + (i % 5 + 1);
            BigDecimal amount;

            if (i % 6 == 0) {
                amount = BigDecimal.ZERO;
            } else {
                amount = new BigDecimal("100.00");
            }

            Order order = new Order(String.valueOf(i), customer, amount);
            orderQueue.addOrder(order);
        }

        for (int i = 0; i < 3; i++) {
            orderQueue.addStopSignal();
        }
    }

    public void consumerOrders() throws InterruptedException {

        while (true) {

            Order order = orderQueue.takeOrder();

            if (orderQueue.isStopSignal(order)) {
                break;
            }

            customerOrders.merge(order.customer(), 1, Integer::sum);

            if (order.amount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                rejectedCount.incrementAndGet();
            } else {
                processedCount.incrementAndGet();
            }
        }
    }

    public void startsProcessing() throws InterruptedException {

        Thread consumer1 = new Thread(() -> {
            try {
                consumerOrders();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread consumer2 = new Thread(() -> {
            try {
                consumerOrders();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread consumer3 = new Thread(() -> {
            try {
                consumerOrders();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread producer = new Thread(() -> {
            try {
                produceOrders();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        consumer1.start();
        consumer2.start();
        consumer3.start();

        producer.start();
        producer.join();

        consumer1.join();
        consumer2.join();
        consumer3.join();
    }

    public int getProcessedCount() {
        return processedCount.get();
    }

    public int getRejectedCount() {
        return rejectedCount.get();
    }

    public ConcurrentHashMap<String, Integer> getCustomerOrders() {
        return new ConcurrentHashMap<>(customerOrders);
    }

    public int getTotalCustomerOrders() {
        return customerOrders.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }
}
