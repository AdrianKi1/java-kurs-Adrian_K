package org.example.ordersystemconcurrency;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class EmailService {

    private final AtomicInteger calls = new AtomicInteger();

    public void sendConfirmation(Order order) throws InterruptedException {
        Thread.sleep(ThreadLocalRandom.current().nextInt(100, 501));

        if (calls.incrementAndGet() % 5 == 0) {
            throw new RuntimeException("Błąd podczas wysyłania e-maila");
        }
    }
}
