import java.util.List;
import java.util.Scanner;

public class ModernJavaLab {

    sealed interface Shape permits Circle, Rectangle, Triangle {
    }

    record Circle(double radius) implements Shape {
        Circle {
            if (radius <= 0) {
                throw new IllegalArgumentException(
                        "Radius must be positive");
            }
        }
    }

    record Rectangle(double length, double width)
            implements Shape {
        Rectangle {
            if (length <= 0 || width <= 0) {
                throw new IllegalArgumentException(
                        "Length and width must be positive");
            }
        }
    }

    record Triangle(double base, double height)
            implements Shape {
        Triangle {
            if (base <= 0 || height <= 0) {
                throw new IllegalArgumentException(
                        "Base and height must be positive");
            }
        }
    }

    record Invoice(String customerName, double amount) {
        Invoice {
            customerName = customerName.strip();

            if (customerName.isBlank()) {
                throw new IllegalArgumentException(
                        "Customer name cannot be blank");
            }

            if (amount < 0) {
                throw new IllegalArgumentException(
                        "Amount cannot be negative");
            }
        }
    }

    static double calculateArea(Shape shape) {
        return switch (shape) {
            case Circle circle ->
                Math.PI * circle.radius() * circle.radius();

            case Rectangle rectangle ->
                rectangle.length() * rectangle.width();

            case Triangle triangle ->
                0.5 * triangle.base() * triangle.height();
        };
    }

    public static void main(String[] args) {

        System.out.println("========== MODERN JAVA LAB ==========");

        System.out.println("\n1. SHAPE AREA");

        List<Shape> shapes = List.of(
                new Circle(5),
                new Rectangle(4, 6),
                new Triangle(8, 5));

        for (var shape : shapes) {
            System.out.printf(
                    "%s Area: %.2f%n",
                    shape.getClass().getSimpleName(),
                    calculateArea(shape));
        }

        System.out.println("\n2. INVOICE");

        Invoice invoice = new Invoice("Gokul", 1500);

        String invoiceEmail = """
                Dear %s,

                Your invoice has been generated.
                Amount: Rs. %.2f

                Thank you for using our service.
                """.formatted(
                invoice.customerName(),
                invoice.amount());

        System.out.println(invoiceEmail);

        System.out.println("\n3. IMMUTABLE COLLECTION");

        List<String> names = List.of(
                "Gokul", "Arun", "Kavi");

        System.out.println("Names: " + names);

        try {
            names.add("Ravi");
        } catch (UnsupportedOperationException e) {
            System.out.println(
                    "Cannot modify List.of() collection");
        }

        System.out.println("\n4. INPUT CLEANING");

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter customer name: ");
        String input = scanner.nextLine();

        String cleanedName = input.strip();

        if (cleanedName.isBlank()) {
            System.out.println(
                    "Customer name cannot be blank");
        } else {
            System.out.println(
                    "Cleaned name: " + cleanedName);
        }

        scanner.close();

        System.out.println("\n5. STRING METHODS");

        String message = """
                Java
                Modern
                Features
                """;

        System.out.println("Lines:");
        message.lines().forEach(System.out::println);

        System.out.println(
                "Repeated text: " + "Java ".repeat(3));

        System.out.println(
                "Blank check: " + "   ".isBlank());

        System.out.println("\n========== LAB COMPLETED ==========");
    }
}
