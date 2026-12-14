package org.example.ordersystemconcurrency;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.TimeUnit;

public class OrderProcessor {

    private final ExecutorService executor = Executors.newFixedThreadPool(5);

    // Własna pula zapobiega blokowaniu wspólnej puli CompletableFuture
    // przez operacje blokujące, takie jak płatności i wysyłanie e-maili.
    private final ExecutorService blockingExecutor = Executors.newFixedThreadPool(10);

    private final PaymentService paymentService = new PaymentService();
    private final InventoryService inventoryService = new InventoryService();
    private final EmailService emailService = new EmailService();

    public List<OrderResult> processAll(List<Order> orders) throws InterruptedException {

        List<Callable<OrderResult>> tasks = new ArrayList<>();

        for (Order order : orders) {
            tasks.add(() -> {
                try {
                    boolean paid = paymentService.charge(order);

                    if (!paid) {
                        return new OrderResult(order.id(), false, "Płatność odrzucona");
                    }

                    boolean reserved = inventoryService.reserve(order);

                    if (!reserved) {
                        return new OrderResult(order.id(), false, "Brak produktu w magazynie");
                    }

                    emailService.sendConfirmation(order);

                    return new OrderResult(order.id(), true, "Zamówienie zrealizowane");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return new OrderResult(order.id(), false, "Przerwano przetwarzanie zamówienia");
                } catch (Exception e) {
                    return new OrderResult(order.id(), false, e.getMessage());
                }
            });
        }

        List<Future<OrderResult>> futures = executor.invokeAll(tasks);

        List<OrderResult> results = new ArrayList<>();

        for (Future<OrderResult> future : futures) {
            try {
                results.add(future.get());
            } catch (ExecutionException e) {
                results.add(new OrderResult("unknown", false, e.getMessage()));
            }
        }

        return results;
    }

    public void shutdown() {
        executor.shutdown();
        blockingExecutor.shutdown();

        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }

            if (!blockingExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
                blockingExecutor.shutdownNow();
            }

        } catch (InterruptedException e) {
            executor.shutdownNow();
            blockingExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }


    public CompletableFuture<OrderResult> processAsync(Order order) {

        return CompletableFuture.<Boolean>supplyAsync(() -> {
                    try {
                        return paymentService.charge(order);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new CompletionException(e);
                    }
                }, blockingExecutor)

                .thenCompose(paid -> {
                    if (!paid) {
                        return CompletableFuture.<OrderResult>completedFuture(new OrderResult(order.id(), false,
                                "Płatność odrzucona"));
                    }

                    return CompletableFuture.<Boolean>supplyAsync(() -> {
                                try {
                                    return inventoryService.reserve(order);
                                } catch (InterruptedException e) {
                                    Thread.currentThread().interrupt();
                                    throw new CompletionException(e);
                                }
                            }, blockingExecutor)

                            .thenCompose(reserved -> {
                                if (!reserved) {
                                    return CompletableFuture.<OrderResult>completedFuture(new OrderResult(order.id(),
                                            false, "Brak produktu w magazynie"));
                                }

                                return CompletableFuture.runAsync(() -> {
                                    try {
                                        emailService.sendConfirmation(order);
                                    } catch (InterruptedException e) {
                                        Thread.currentThread().interrupt();
                                        throw new CompletionException(e);
                                    }
                                }, blockingExecutor).thenApply(unused -> new OrderResult(order.id(), true,
                                        "Zamówienie zrealizowane"));
                            });
                })

                .exceptionally(e -> {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;

                    return new OrderResult(
                            order.id(), false, "Błąd: " + cause.getMessage()
                    );
                });
    }

    public CompletableFuture<String> buildSummary(Order order) {

        CompletableFuture<String> customerData = CompletableFuture.supplyAsync(() -> { simulateFetch();
            return "Dane klienta: " + order.customer();
        }, blockingExecutor);

        CompletableFuture<String> orderHistory = CompletableFuture.supplyAsync(() -> { simulateFetch();
            return "Historia zamówień klienta: " + order.customer();
        }, blockingExecutor);

        CompletableFuture<String> stockStatus = CompletableFuture.supplyAsync(() -> { simulateFetch();
            return "Status magazynu: sprawdzono dostępność produktu";
        }, blockingExecutor);

        return customerData.thenCombine(orderHistory, (customer, history) -> customer + "\n" + history).
                thenCombine(stockStatus, (summary, stock) -> summary + "\n" + stock);
    }

    private void simulateFetch() {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(100, 501));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CompletionException(e);
        }
    }

    public List<OrderResult> processAllAsync(List<Order> orders) {

        List<CompletableFuture<OrderResult>> futures = new ArrayList<>();

        for (Order order : orders) {
            futures.add(processAsync(order));
        }

        CompletableFuture<Void> allTasks = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
        allTasks.join();

        List<OrderResult> results = new ArrayList<>();

        for (CompletableFuture<OrderResult> future : futures) {
            results.add(future.join());
        }

        return results;
    }
}