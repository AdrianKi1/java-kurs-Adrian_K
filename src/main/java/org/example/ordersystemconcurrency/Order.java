package org.example.ordersystemconcurrency;

import java.math.BigDecimal;

public record Order(String id, String customer, BigDecimal amount) {
}
