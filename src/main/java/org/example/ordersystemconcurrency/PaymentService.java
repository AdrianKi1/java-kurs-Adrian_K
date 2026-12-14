package org.example.ordersystemconcurrency;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class PaymentService {

    private final AtomicInteger calls = new AtomicInteger();

    public boolean charge(Order order) throws InterruptedException {
        Thread.sleep(ThreadLocalRandom.current().nextInt(100, 501));

        if (calls.incrementAndGet() % 5 == 0) {
            throw  new RuntimeException("Błąd podczas płatności");
        }

        return true;
    }
}
