import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class Main {

        public static void main(String[] args) {

                List<Student> students = List.of(
                                new Student(101, "Arun", 85),
                                new Student(102, "Bala", 45),
                                new Student(103, "Karthik", 92),
                                new Student(104, "David", 65),
                                new Student(105, "Kumar", 38),
                                new Student(106, "Raj", 78),
                                new Student(107, "Vijay", 55),
                                new Student(108, "Ajay", 95),
                                new Student(109, "Sanjay", 42),
                                new Student(110, "Hari", 70));

                System.out.println("=== Student Marks Analysis ===");

                Predicate<Student> passed = s -> s.marks() >= 50;

                System.out.println("\nPassed Students:");
                students.stream()
                                .filter(passed)
                                .forEach(System.out::println);

                Function<Student, String> studentDetails = s -> s.id() + " - " + s.name() + " - " + s.marks();

                Consumer<Student> displayStudent = s -> System.out.println(studentDetails.apply(s));

                System.out.println("\nStudent Details:");
                students.forEach(displayStudent);

                long passCount = students.stream()
                                .filter(passed)
                                .count();

                double highestMark = students.stream()
                                .mapToDouble(Student::marks)
                                .max()
                                .orElse(0);

                double averageMarks = students.stream()
                                .mapToDouble(Student::marks)
                                .average()
                                .orElse(0);

                System.out.println("\n=== Summary ===");
                System.out.println("Total Students: " + students.size());
                System.out.println("Passed Students: " + passCount);
                System.out.println("Highest Mark: " + highestMark);
                System.out.println("Average Marks: " + averageMarks);

                int searchId = 110;

                Optional<Student> result = students.stream()
                                .filter(s -> s.id() == searchId)
                                .findFirst();

                System.out.println("\n=== Student Search ===");

                result.ifPresentOrElse(
                                s -> System.out.println("Student Found: " + s),
                                () -> System.out.println("Student ID does not exist"));

                System.out.println("\n=== Student Reports ===");

                for (Student s : students) {

                        String grade = switch ((int) s.marks() / 10) {
                                case 10, 9 -> "A";
                                case 8 -> "B";
                                case 7 -> "C";
                                case 6 -> "D";
                                case 5 -> "E";
                                default -> "F";
                        };

                        String report = """
                                        -------------------------
                                        Student ID : %d
                                        Name       : %s
                                        Marks      : %.1f
                                        Grade      : %s
                                        Status     : %s
                                        -------------------------
                                        """.formatted(
                                        s.id(),
                                        s.name(),
                                        s.marks(),
                                        grade,
                                        passed.test(s) ? "Passed" : "Failed");

                        System.out.println(report);
                }
        }
}
