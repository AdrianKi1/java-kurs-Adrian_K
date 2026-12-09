package org.example.ordersystemconcurrency;

public record OrderResult(String orderId, boolean success, String message) {

}
