import java.util.*;
import java.io.*;

// Interface
interface Orderable {
    double calculateTotal();
}

// Menu item class
class MenuItem {
    private int id;
    private String name;
    private double price;

    public MenuItem(int id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public double getPrice() {
        return price;
    }

    public String toString() {
        return id + ". " + name + " - Rs." + price;
    }
}

// Abstract order class
abstract class FoodOrder implements Orderable {
    protected int orderId;
    protected Map<MenuItem, Integer> items; // item + quantity

    public FoodOrder(int orderId) {
        this.orderId = orderId;
        items = new HashMap<>();
    }

    public void addItem(MenuItem item, int qty) {
        items.put(item, qty);
    }

    public void displayOrder() {
        System.out.println("\nOrder ID: " + orderId);
        for (Map.Entry<MenuItem, Integer> entry : items.entrySet()) {
            System.out.println(entry.getKey() + " x " + entry.getValue());
        }
        System.out.println("Total Amount: Rs." + calculateTotal());
    }
}

// Dine-in order (table assigned by system)
class DineInOrder extends FoodOrder {
    private static int nextTable = 1;
    private int tableNumber;

    public DineInOrder(int orderId) {
        super(orderId);
        this.tableNumber = nextTable++;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    @Override
    public double calculateTotal() {
        double total = 0;
        for (Map.Entry<MenuItem, Integer> entry : items.entrySet()) {
            total += entry.getKey().getPrice() * entry.getValue();
        }
        return total;
    }
}

// Takeaway order
class TakeawayOrder extends FoodOrder {
    private double packingCharge = 20;

    public TakeawayOrder(int orderId) {
        super(orderId);
    }

    @Override
    public double calculateTotal() {
        double total = 0;
        for (Map.Entry<MenuItem, Integer> entry : items.entrySet()) {
            total += entry.getKey().getPrice() * entry.getValue();
        }
        return total + packingCharge;
    }
}

// File handling
class FileManager {
    public static void saveOrder(FoodOrder order) {
        try (FileWriter fw = new FileWriter("orders.txt", true)) {
            fw.write("Order ID: " + order.orderId +
                    " | Total: Rs." + order.calculateTotal() + "\n");
        } catch (IOException e) {
            System.out.println("File saving error.");
        }
    }
}

// Multithreading
class OrderProcessingThread extends Thread {
    private FoodOrder order;

    public OrderProcessingThread(FoodOrder order) {
        this.order = order;
    }

    public void run() {
        try {
            System.out.println("\nProcessing order...");
            Thread.sleep(2000);
            System.out.println("Order processed successfully!");
            order.displayOrder();
        } catch (InterruptedException e) {
            System.out.println("Processing interrupted.");
        }
    }
}

// MAIN CLASS
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Menu list
        ArrayList<MenuItem> menu = new ArrayList<>();
        menu.add(new MenuItem(1, "Momo", 150));
        menu.add(new MenuItem(2, "Pizza", 500));
        menu.add(new MenuItem(3, "Chowmein", 180));
        menu.add(new MenuItem(4, "Fried Rice", 200));

        try {
            System.out.println("===== Restaurant Order System =====");
            System.out.println("1. Dine In");
            System.out.println("2. Takeaway");
            System.out.print("Choose order type: ");
            int choice = sc.nextInt();

            FoodOrder order;
            if (choice == 1) {
                order = new DineInOrder(401);
                System.out.println("Table Number Assigned: " +
                        ((DineInOrder) order).getTableNumber());
            } else if (choice == 2) {
                order = new TakeawayOrder(402);
            } else {
                System.out.println("Invalid choice!");
                return;
            }

            // Show menu
            System.out.println("\n--- MENU ---");
            for (MenuItem item : menu) {
                System.out.println(item);
            }

            // Taking order
            while (true) {
                System.out.print("\nEnter food ID (0 to finish): ");
                int id = sc.nextInt();
                if (id == 0) break;

                MenuItem selectedItem = null;
                for (MenuItem item : menu) {
                    if (item.getId() == id) {
                        selectedItem = item;
                        break;
                    }
                }

                if (selectedItem == null) {
                    System.out.println("Invalid food ID!");
                    continue;
                }

                System.out.print("Enter quantity: ");
                int qty = sc.nextInt();

                order.addItem(selectedItem, qty);
            }

            // Save & process
            FileManager.saveOrder(order);
            OrderProcessingThread thread = new OrderProcessingThread(order);
            thread.start();

        } catch (InputMismatchException e) {
            System.out.println("Please enter valid numeric input.");
        } finally {
            sc.close();
        }
    }
}
