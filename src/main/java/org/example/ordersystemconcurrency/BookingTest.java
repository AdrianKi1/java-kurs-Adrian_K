package org.example.ordersystemconcurrency;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class BookingTest {

    public static void main(String[] args) throws  InterruptedException {

        for (int run = 1; run <= 10; run++) {

            BookingSystem bookingSystem = new BookingSystem();
            AtomicInteger succesfulReservations = new AtomicInteger(0);

            List<Thread> threads = new ArrayList<>();

            for (int i = 1; i <= 10 ; i++) {
                int customerNumber = i;

                Thread thread = new Thread(() -> {
                    for (int seat = 1; seat <= 5 ; seat++) {
                        if (bookingSystem.reserve(seat, "Klient " + customerNumber)) {
                            succesfulReservations.incrementAndGet();
                        }
                    }
                });

                threads.add(thread);
            }

            threads.forEach(Thread::start);

            for (Thread thread : threads) {
                thread.join();
            }

            System.out.println("Uruchomienie " + run);
            System.out.println("Udane rezerwacje: " + succesfulReservations.get());
            System.out.println("Zajęte miejsca: " + bookingSystem.reservations().size());
            System.out.println("Wolne miejsca: " + bookingSystem.availableCount());

            if (succesfulReservations.get() != 5) {
                throw new AssertionError("Błąd! Powinno być dokładnie 5 udanych rezerwacji.");
            }

            if (bookingSystem.reservations().size() != 5) {
                throw new AssertionError("Błąd! Powinno być dokładnie 5 zajętych miejsc.");
            }

            if (bookingSystem.reservations().values().stream()
                    .anyMatch(owner -> owner == null || owner.isBlank())) {
                throw new AssertionError("Błąd! Każde zajęte miejsce musi mieć właściciela.");

            }

            System.out.println("Wynik poprawny: wszystkie 5 miejsc ma właściciela.");
        }

        BookingSystem bookingSystem = new BookingSystem();

        Thread thread1 = new Thread(() -> System.out.println("Rezerwacja 1: " + bookingSystem.reserveAdjacent(1, 3)));

        Thread thread2 = new Thread(() -> System.out.println("Rezerwacja 2: " + bookingSystem.reserveAdjacent(3, 3)));

        thread1.start();
        thread2.start();

        thread1.join();
        thread2.join();

        System.out.println("Wszystkie rezerwacje: " + bookingSystem.reservations());
        System.out.println("Liczba zajętych miejsc: " + bookingSystem.reservations().size());

        System.out.println("\n===== TEST OBSŁUGI ZAMÓWIEŃ =====");

        OrderProcessor processor = new OrderProcessor();

        List<Order> orders = List.of(
                new Order("1", "Adam", new java.math.BigDecimal("100.00")),
                new Order("2", "Jan", new java.math.BigDecimal("250.00")),
                new Order("3", "Piotr", new java.math.BigDecimal("75.50")),
                new Order("4", "Tomasz", new java.math.BigDecimal("320.00")),
                new Order("5", "Marek", new java.math.BigDecimal("150.00")));

        List<OrderResult> results = processor.processAll(orders);

        for (OrderResult result : results) {
            System.out.println(result);
        }

        System.out.println("\n===== TEST PRZETWARZANIA ASC =====");

        Order asyncOrder = new Order("6", "Kamil", new java.math.BigDecimal("199.99"));

        OrderResult asyncResult = processor.processAsync(asyncOrder).join();

        System.out.println(asyncResult);

        System.out.println("\n===== TEST PODSUMOWANIA ZAMÓWIENIA =====");

        String summary = processor.buildSummary(asyncOrder).join();

        System.out.println(summary);

        System.out.println("\n===== TEST WIELU ZAMÓWIEŃ =====");

        List<OrderResult> asyncResults = processor.processAllAsync(orders);

        for (OrderResult result : asyncResults) {
            System.out.println(result);
        }

        processor.shutdown();

        System.out.println("\n===== TEST KOLEJKI ZAMÓWIEŃ =====");

        OrderQueueProcessor queueProcessor = new OrderQueueProcessor();

        queueProcessor.startsProcessing();

        System.out.println("Zamówienia przetworzone: " + queueProcessor.getProcessedCount());
        System.out.println("Zamówienia odrzucone: " + queueProcessor.getRejectedCount());

        System.out.println("Zamówienia według klientów: " + queueProcessor.getCustomerOrders());

        System.out.println("Suma zamówień klientów: " + queueProcessor.getTotalCustomerOrders());

        System.out.println("Łączna liczba zamówień: " + (queueProcessor.getProcessedCount() +
                queueProcessor.getRejectedCount()));
    }
}
