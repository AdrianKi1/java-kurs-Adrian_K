package org.example.ordersystemconcurrency;

import java.util.HashMap;
import java.util.Map;

public class BookingSystem {

    private static final int TOTAL_SEATS = 20;

    private final Map<Integer, String> reservations = new HashMap<>();

    public synchronized boolean reserve(int seatNumber, String customer) {
        if (seatNumber < 1 || seatNumber > TOTAL_SEATS) {
            return false;
        }

        // AtomicInteger nie wystarczy, ponieważ rezerwacja wymaga
        // jednoczesnego sprawdzenia dostępności miejsca i zapisania go w mapie.

        if (reservations.containsKey(seatNumber)) {
            return false;
        }

        reservations.put(seatNumber, customer);
        return  true;
    }

    public synchronized  int availableCount() {
        return  TOTAL_SEATS - reservations.size();
    }

    public synchronized Map<Integer, String> reservations() {
        return Map.copyOf(reservations);
    }

    public synchronized boolean reserveAdjacent(int first, int count) {
        if (count <= 0 || first < 1 || first + count - 1 > TOTAL_SEATS) {
            return false;
        }

        for (int i = first; i < first + count; i++) {
            if (reservations.containsKey(i)) {
                return false;
            }
        }
        for (int i = first; i < first + count; i++) {
            reservations.put(i, "Rezerwacja grupowa");
        }
        return true;
    }
}
