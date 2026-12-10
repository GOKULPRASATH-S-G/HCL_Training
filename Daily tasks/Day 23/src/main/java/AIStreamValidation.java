
import java.util.*;
import java.util.stream.*;

class Product {
    int id;
    String name;
    String category;
    double price;
    boolean inStock;

    Product(int id, String name, String category,
            double price, boolean inStock) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.inStock = inStock;
    }
}

public class AIStreamValidation {

    public static void main(String[] args) {

        List<Product> products = Arrays.asList(
                new Product(1, "Laptop", "Electronics", 55000, true),
                new Product(2, "Mouse", "Electronics", 800, true),
                new Product(3, "Chair", "Furniture", 4500, false),
                new Product(4, "Table", "Furniture", 7000, true),
                new Product(5, "Keyboard", "Electronics", 1500, true),
                new Product(6, "Monitor", "Electronics", 12000, false));

        // PRACTICAL 1: Filter and sort products

        System.out.println("=== Practical 1: Filter and Sort ===");

        List<Product> filteredProducts = products.stream()
                .filter(p -> "Electronics".equals(p.category))
                .filter(p -> p.inStock)
                .filter(p -> p.price > 1000)
                .sorted(Comparator.comparingDouble(p -> p.price))
                .collect(Collectors.toList());

        for (Product p : filteredProducts) {
            System.out.println(p.name + " - " + p.price);
        }

        // PRACTICAL 2: Group products and count

        System.out.println("\n=== Practical 2: Product Count by Category ===");

        Map<String, Long> categoryCount = products.stream()
                .collect(Collectors.groupingBy(
                        p -> p.category,
                        Collectors.counting()));

        for (Map.Entry<String, Long> entry : categoryCount.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }

        // PRACTICAL 3: Calculate average price by category

        System.out.println("\n=== Practical 3: Average Price by Category ===");

        Map<String, Double> averagePriceByCategory = products.stream()
                .collect(Collectors.groupingBy(
                        p -> p.category,
                        Collectors.averagingDouble(p -> p.price)));

        for (Map.Entry<String, Double> entry : averagePriceByCategory.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }
    }
}
