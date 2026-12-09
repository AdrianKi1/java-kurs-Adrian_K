package org.example.ordersystemconcurrency;

import java.math.BigDecimal;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class OrderQueue {

    private final BlockingQueue<Order> queue = new ArrayBlockingQueue<>(10);

    public void addOrder(Order order) throws InterruptedException {
        queue.put(order);
    }

    public Order takeOrder() throws InterruptedException {
        return queue.take();
    }

    public static final Order STOP_SIGNAL = new Order("STOP", "SYSTEM", BigDecimal.ZERO);

    public void addStopSignal() throws InterruptedException {
        queue.put(STOP_SIGNAL);
    }

    public boolean isStopSignal(Order order) {
        return "STOP".equals(order.id());
    }
}
