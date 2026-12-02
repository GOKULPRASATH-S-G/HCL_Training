import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.time.temporal.ChronoUnit;

public class SubscriptionCalculator {

    static class SubscriptionNotFoundException extends RuntimeException {
        public SubscriptionNotFoundException(String message) {
            super(message);
        }
    }

    record Subscription(
            int id,
            String customerName,
            LocalDate startDate,
            int durationDays,
            int gracePeriodDays) {
    }

    static class SubscriptionRepository {

        private final Map<Integer, Subscription> subscriptions = new HashMap<>();

        public void addSubscription(Subscription subscription) {
            subscriptions.put(subscription.id(), subscription);
        }

        public Optional<Subscription> findById(int id) {
            return Optional.ofNullable(subscriptions.get(id));
        }
    }

    public static void main(String[] args) {

        System.out.println("========== SUBSCRIPTION CALCULATOR ==========");

        SubscriptionRepository repository = new SubscriptionRepository();

        repository.addSubscription(new Subscription(
                101, "Gokul",
                LocalDate.now(), 30, 5));

        repository.addSubscription(new Subscription(
                102, "Arun",
                LocalDate.now().minusDays(20), 30, 7));

        repository.addSubscription(new Subscription(
                103, "Priya",
                LocalDate.now().minusDays(40), 30, 5));

        Subscription subscription = repository.findById(101)
                .orElseThrow(() -> new SubscriptionNotFoundException(
                        "Subscription not found"));

        System.out.println("\n1. SUBSCRIPTION DETAILS");

        System.out.println("Customer: " + subscription.customerName());
        System.out.println("Subscription ID: " + subscription.id());

        System.out.println("\n2. EXPIRY DATE");

        LocalDate expiryDate = subscription.startDate()
                .plusDays(subscription.durationDays());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        System.out.println("Start Date: "
                + subscription.startDate().format(formatter));

        System.out.println("Expiry Date: "
                + expiryDate.format(formatter));

        System.out.println("\n3. DAYS REMAINING");

        long daysRemaining = ChronoUnit.DAYS.between(
                LocalDate.now(), expiryDate);

        System.out.println("Days Remaining: " + daysRemaining);

        System.out.println("\n4. GRACE PERIOD");

        LocalDate graceEndDate = expiryDate
                .plusDays(subscription.gracePeriodDays());

        System.out.println("Grace Period: "
                + subscription.gracePeriodDays() + " days");

        System.out.println("Grace Ends On: "
                + graceEndDate.format(formatter));

        System.out.println("\n5. SUBSCRIPTION PERIOD");

        Period period = Period.between(
                subscription.startDate(), expiryDate);

        System.out.println("Months: " + period.getMonths());
        System.out.println("Days: " + period.getDays());

        System.out.println("\n6. DATE AND TIME");

        LocalDateTime currentDateTime = LocalDateTime.now();

        System.out.println("Current Date and Time: "
                + currentDateTime);

        System.out.println("\n7. TIME ZONE CONVERSION");

        ZonedDateTime indiaTime = ZonedDateTime.now(
                ZoneId.of("Asia/Kolkata"));

        ZonedDateTime utcTime = indiaTime.withZoneSameInstant(
                ZoneId.of("UTC"));

        System.out.println("India Time: " + indiaTime);
        System.out.println("UTC Time: " + utcTime);

        System.out.println("\n8. DURATION");

        Duration duration = Duration.between(
                LocalTime.of(9, 0),
                LocalTime.of(17, 30));

        System.out.println("Working Hours: "
                + duration.toHours());

        System.out.println("\n9. OPTIONAL EXCEPTION HANDLING");

        try {
            repository.findById(999)
                    .orElseThrow(() -> new SubscriptionNotFoundException(
                            "Subscription ID 999 not found"));
        } catch (SubscriptionNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }

        System.out.println("\n10. DEFAULT VALUE");

        String customer = repository.findById(999)
                .map(Subscription::customerName)
                .orElse("Guest Customer");

        System.out.println("Customer: " + customer);

        System.out.println("\n11. SUBSCRIPTION STATUS");

        if (LocalDate.now().isBefore(expiryDate)) {
            System.out.println("Status: ACTIVE");
        } else if (!LocalDate.now().isAfter(graceEndDate)) {
            System.out.println("Status: GRACE PERIOD");
        } else {
            System.out.println("Status: EXPIRED");
        }

        System.out.println("\n========== CALCULATION COMPLETED ==========");
    }
}
