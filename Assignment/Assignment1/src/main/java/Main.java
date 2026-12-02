
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Function;
import java.util.function.Consumer;
import java.util.Optional;

public class Main {

    public static void main(String[] args) {

        List<Student> students = new ArrayList<>();

        students.add(new Student(101, "Arun", 85));
        students.add(new Student(102, "Bala", 45));
        students.add(new Student(103, "Karthik", 92));
        students.add(new Student(104, "David", 65));
        students.add(new Student(105, "Kumar", 38));
        students.add(new Student(106, "Raj", 78));
        students.add(new Student(107, "Vijay", 55));
        students.add(new Student(108, "Ajay", 95));
        students.add(new Student(109, "Sanjay", 42));
        students.add(new Student(110, "Hari", 70));

        System.out.println("Total Students: " + students.size());

        Predicate<Student> passed = s -> s.marks() >= 50;

        Function<Student, String> display = s -> s.id() + " - " + s.name() + " - " + s.marks();

        Consumer<String> print = System.out::println;

        System.out.println("\n=== PASSED STUDENTS ===");

        students.stream()
                .filter(passed)
                .map(display)
                .forEach(print);

        long passedCount = students.stream()
                .filter(s -> s.marks() >= 50)
                .count();

        double highestMark = students.stream()
                .mapToDouble(s -> s.marks())
                .max()
                .orElse(0);

        double averageMark = students.stream()
                .mapToDouble(s -> s.marks())
                .average()
                .orElse(0);

        System.out.println("\n=== STUDENT STATISTICS ===");
        System.out.println("Passed Students: " + passedCount);
        System.out.println("Highest Mark: " + highestMark);
        System.out.println("Average Mark: " + averageMark);
        Optional<Student> result = students.stream()
                .filter(s -> s.id() == 103)
                .findFirst();

        System.out.println("\n=== STUDENT SEARCH ===");

        if (result.isPresent()) {
            System.out.println("Student Found: " + result.get().name());
        } else {
            System.out.println("Student not found");
        }

        System.out.println("\n=== STUDENT REPORT ===");

        for (Student s : students) {

            String report = """
                    -----------------------------
                    Student ID : %d
                    Name       : %s
                    Marks      : %.1f
                    Grade      : %s
                    -----------------------------
                    """.formatted(
                    s.id(),
                    s.name(),
                    s.marks(),
                    getGrade(s.marks()));

            System.out.println(report);
        }

    }

    public static String getGrade(double marks) {

        return switch ((int) marks / 10) {
            case 10, 9 -> "A";
            case 8 -> "B";
            case 7 -> "C";
            case 6 -> "D";
            case 5 -> "E";
            default -> "F";
        };
    }

}
