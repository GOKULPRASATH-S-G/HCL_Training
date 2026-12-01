
import java.util.*;
import java.util.stream.*;

public class SalesAnalytics {

    record Order(
            int orderId,
            String customer,
            String category,
            String status,
            double amount,
            List<String> products) {
    }

    public static void main(String[] args) {

        System.out.println("========== SALES ANALYTICS ==========");

        List<Order> orders = generateOrders();

        System.out.println("\nTotal Orders: " + orders.size());

        System.out.println("\n1. REVENUE BY CATEGORY");

        Map<String, Double> revenueByCategory = orders.stream()
                .collect(Collectors.groupingBy(
                        Order::category,
                        Collectors.summingDouble(Order::amount)));

        revenueByCategory.forEach((category, revenue) -> System.out.printf("%s : Rs. %.2f%n", category, revenue));

        System.out.println("\n2. TOP 3 CUSTOMERS");

        Map<String, Double> customerRevenue = orders.stream()
                .collect(Collectors.groupingBy(
                        Order::customer,
                        Collectors.summingDouble(Order::amount)));

        customerRevenue.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue()
                        .reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(3)
                .forEach(entry -> System.out.printf("%s : Rs. %.2f%n",
                        entry.getKey(), entry.getValue()));

        System.out.println("\n3. ORDERS PARTITIONED BY STATUS");

        Map<Boolean, List<Order>> partitionedOrders = orders.stream()
                .collect(Collectors.partitioningBy(
                        order -> order.status().equals("COMPLETED")));

        System.out.println("Completed Orders: "
                + partitionedOrders.get(true).size());

        System.out.println("Non-Completed Orders: "
                + partitionedOrders.get(false).size());

        Map<String, List<Order>> ordersByStatus = orders.stream()
                .collect(Collectors.groupingBy(Order::status));

        ordersByStatus.forEach((status, orderList) -> System.out.println(status + " : " + orderList.size()));

        System.out.println("\n4. AVERAGE BASKET SIZE");

        double averageBasketSize = orders.stream()
                .mapToInt(order -> order.products().size())
                .average()
                .orElse(0.0);

        System.out.println("Average Products Per Order: "
                + averageBasketSize);

        System.out.println("\n5. UNIQUE PRODUCT LIST");

        String productList = orders.stream()
                .flatMap(order -> order.products().stream())
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));

        System.out.println(productList);

        System.out.println("\n6. ADDITIONAL STREAM OPERATIONS");

        long totalOrders = orders.stream().count();

        boolean hasHighValueOrder = orders.stream()
                .anyMatch(order -> order.amount() > 4000);

        double totalRevenue = orders.stream()
                .map(Order::amount)
                .reduce(0.0, Double::sum);

        System.out.println("Order Count: " + totalOrders);
        System.out.println("Has Order Above Rs. 4000: "
                + hasHighValueOrder);
        System.out.println("Total Revenue: Rs. " + totalRevenue);

        System.out.println("\n7. SEQUENTIAL VS PARALLEL STREAM");

        long sequentialStart = System.nanoTime();

        long sequentialResult = orders.stream()
                .mapToLong(SalesAnalytics::cpuHeavyCalculation)
                .sum();

        long sequentialEnd = System.nanoTime();

        long parallelStart = System.nanoTime();

        long parallelResult = orders.parallelStream()
                .mapToLong(SalesAnalytics::cpuHeavyCalculation)
                .sum();

        long parallelEnd = System.nanoTime();

        double sequentialTime = (sequentialEnd - sequentialStart) / 1_000_000.0;

        double parallelTime = (parallelEnd - parallelStart) / 1_000_000.0;

        System.out.printf("Sequential Time: %.2f ms%n", sequentialTime);
        System.out.printf("Parallel Time: %.2f ms%n", parallelTime);

        System.out.println("Sequential Result: " + sequentialResult);
        System.out.println("Parallel Result: " + parallelResult);

        System.out.println("\n========== ANALYSIS COMPLETED ==========");
    }

    private static List<Order> generateOrders() {

        String[] customers = {
                "Gokul", "Arun", "Kumar", "Priya", "Rahul",
                "Sneha", "Vijay", "Ajay", "Karthik", "Divya"
        };

        String[] categories = {
                "Electronics", "Clothing", "Books", "Grocery"
        };

        String[] statuses = {
                "COMPLETED", "PENDING", "CANCELLED"
        };

        return IntStream.rangeClosed(1, 1000)
                .mapToObj(id -> new Order(
                        id,
                        customers[id % customers.length],
                        categories[id % categories.length],
                        statuses[id % statuses.length],
                        500 + (id % 20) * 250,
                        List.of(
                                "Product-" + (id % 10),
                                "Product-" + (id % 5))))
                .collect(Collectors.toList());
    }

    private static long cpuHeavyCalculation(Order order) {

        long result = 0;

        for (int i = 1; i <= 3000; i++) {
            result += (long) Math.sqrt(
                    order.amount() * i + order.orderId());
        }

        return result;
    }
}
