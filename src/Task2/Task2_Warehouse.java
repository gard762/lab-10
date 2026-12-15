package Task2;

import java.util.LinkedList;
import java.util.Queue;

record Order(int id, String shoeType, int quantity){}

class ShoeWarehouse {
    public static final String[] SHOE_TYPES = {"Кроссовки", "Ботинки", "Туфли", "Сандали", "Кеды"};
    private final Queue<Order> orders = new LinkedList<>();
    private final int capacity;
    private int orderCounter = 1;

    public ShoeWarehouse(int capacity) {
        this.capacity = capacity;
    }

    public synchronized void receiveOrder(){
        while (orders.size() >= capacity){
            try{
                System.out.println("Склад полон. Производитель ждет");
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        String type = SHOE_TYPES[(int) (Math.random() * SHOE_TYPES.length)];
        Order newOrder = new Order(orderCounter++, type, (int) (Math.random() * 5) + 1);
        orders.add(newOrder);

        System.out.println("Производитель добавил: " + newOrder);

        notifyAll();
    }

    public synchronized void fulfillOrder() {
        while(orders.isEmpty()){
            try {
                System.out.println("Склад пуст. Потребитель ждет");
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        Order order = orders.poll();
        System.out.println("Потребитель обработал: " + order);

        notifyAll();
    }
}

public class Task2_Warehouse {
    public static void main(String[] args){
        ShoeWarehouse warehouse = new ShoeWarehouse(3);

        int totalOrder = 10;
        int consumersCount = totalOrder / 5;

        Thread producer = new Thread(() -> {
            for(int i = 0; i < totalOrder; i++){
                warehouse.receiveOrder();
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            System.out.println("Производитель закончил работу");
        });

        Thread[] consumers = new Thread[consumersCount];
        for(int i = 0; i < consumersCount; i++){
            consumers[i] = new Thread(() -> {
                for(int j = 0; j < 5; j++){
                    warehouse.fulfillOrder();
                    try {
                        Thread.sleep(300);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            });
            consumers[i].setName("Cunsumer-" + (i + 1));
        }

        producer.start();
        for(Thread consumer : consumers){
            consumer.start();
        }

        try {
            producer.join();
            for(Thread consumer : consumers)
                consumer.join();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Все заказы обработаны. Программа заверешена");
    }
}