import java.util.concurrent.*;

public class PriceAggregator {

    public static int fetchPrice(String supplierName, int price) {
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Supplier interrupted");
        }

        System.out.println(supplierName + " returned price: Rs. " + price);
        return price;
    }

    public static int fetchFailedPrice() {
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Supplier interrupted");
        }

        throw new RuntimeException("Supplier C is unavailable");
    }

    public static void main(String[] args) throws Exception {

        System.out.println("========== PRICE AGGREGATOR ==========");

        System.out.println("\n1. SEQUENTIAL EXECUTION");

        long sequentialStart = System.currentTimeMillis();

        int priceA = fetchPrice("Supplier A", 500);
        int priceB = fetchPrice("Supplier B", 700);
        int priceC = fetchPrice("Supplier C", 600);

        int sequentialTotal = priceA + priceB + priceC;

        long sequentialEnd = System.currentTimeMillis();

        System.out.println("Total Price: Rs. " + sequentialTotal);
        System.out.println("Sequential Time: "
                + (sequentialEnd - sequentialStart) + " ms");

        System.out.println("\n2. EXECUTOR SERVICE + CALLABLE");

        ExecutorService executor = Executors.newFixedThreadPool(3);

        long executorStart = System.currentTimeMillis();

        Callable<Integer> taskA = () -> fetchPrice("Supplier A", 500);

        Callable<Integer> taskB = () -> fetchPrice("Supplier B", 700);

        Callable<Integer> taskC = () -> fetchPrice("Supplier C", 600);

        Future<Integer> futureA = executor.submit(taskA);
        Future<Integer> futureB = executor.submit(taskB);
        Future<Integer> futureC = executor.submit(taskC);

        int executorTotal = futureA.get() + futureB.get() + futureC.get();

        long executorEnd = System.currentTimeMillis();

        System.out.println("Total Price: Rs. " + executorTotal);
        System.out.println("Executor Time: "
                + (executorEnd - executorStart) + " ms");

        executor.shutdown();

        System.out.println("\n3. COMPLETABLE FUTURE");

        long futureStart = System.currentTimeMillis();

        CompletableFuture<Integer> supplierA = CompletableFuture.supplyAsync(
                () -> fetchPrice("Supplier A", 500));

        CompletableFuture<Integer> supplierB = CompletableFuture.supplyAsync(
                () -> fetchPrice("Supplier B", 700));

        CompletableFuture<Integer> supplierC = CompletableFuture.supplyAsync(
                () -> fetchFailedPrice())
                .exceptionally(error -> {
                    System.out.println(
                            "Supplier C failed: "
                                    + error.getMessage());

                    System.out.println(
                            "Using fallback price: Rs. 0");

                    return 0;
                });

        CompletableFuture<Void> allSuppliers = CompletableFuture.allOf(
                supplierA, supplierB, supplierC);

        allSuppliers.join();

        int asyncTotal = supplierA.join()
                + supplierB.join()
                + supplierC.join();

        long futureEnd = System.currentTimeMillis();

        System.out.println("Total Price: Rs. " + asyncTotal);
        System.out.println("CompletableFuture Time: "
                + (futureEnd - futureStart) + " ms");

        System.out.println("\n4. TIMING COMPARISON");

        System.out.println("Sequential: "
                + (sequentialEnd - sequentialStart) + " ms");

        System.out.println("ExecutorService: "
                + (executorEnd - executorStart) + " ms");

        System.out.println("CompletableFuture: "
                + (futureEnd - futureStart) + " ms");

        System.out.println("\n========== COMPLETED ==========");
    }
}
