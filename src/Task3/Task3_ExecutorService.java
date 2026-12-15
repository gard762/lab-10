package Task3;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

record Order(int id, String shoeType, int quantity) {}

class ShoeWarehouse {
    public static final String[] SHOE_TYPES = {"Кроссовки", "Ботинки", "Туфли", "Сандалии", "Кеды"};

    private final Queue<Order> orders = new LinkedList<>();
    private final int capacity;
    private int orderCounter = 1;

    public ShoeWarehouse(int capacity) {
        this.capacity = capacity;
    }

    public synchronized void receiveOrder() {
        while (orders.size() >= capacity) {
            try {
                System.out.println("[Producer] Склад полон. Ждем...");
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        String type = SHOE_TYPES[(int) (Math.random() * SHOE_TYPES.length)];
        Order newOrder = new Order(orderCounter++, type, (int) (Math.random() * 5) + 1);
        orders.add(newOrder);

        System.out.println("[Producer] Добавил: " + newOrder + " | На складе: " + orders.size());
        notifyAll();
    }

    public synchronized void fulfillOrder() {
        while (orders.isEmpty()) {
            try {
                System.out.println("[" + Thread.currentThread().getName() + "] Склад пуст. Ждем...");
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        Order order = orders.poll();
        System.out.println("[" + Thread.currentThread().getName() + "] Обработал: " + order + " | На складе: " + orders.size());
        notifyAll();
    }
}

public class Task3_ExecutorService {
    public static void main(String[] args) throws InterruptedException {
        ShoeWarehouse warehouse = new ShoeWarehouse(3);
        int totalOrders = 10;
        int consumersCount = totalOrders / 5; // 2 потребителя

        ExecutorService producerExecutor = Executors.newSingleThreadExecutor();

        ExecutorService consumerExecutor = Executors.newFixedThreadPool(consumersCount);

        producerExecutor.submit(() -> {
            for (int i = 0; i < totalOrders; i++) {
                warehouse.receiveOrder();
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            System.out.println("=== Производитель завершил все задачи ===");
        });

        for (int i = 0; i < consumersCount; i++) {
            final int consumerId = i + 1;
            consumerExecutor.submit(() -> {
                for (int j = 0; j < 5; j++) {
                    warehouse.fulfillOrder();
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                System.out.println("=== Потребитель " + consumerId + " завершил работу ===");
            });
        }

        producerExecutor.shutdown();
        consumerExecutor.shutdown();

        if (!producerExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
            producerExecutor.shutdownNow();
        }
        if (!consumerExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
            consumerExecutor.shutdownNow();
        }

        System.out.println("Все пулы завершили работу. Программа завершена.");
    }
}