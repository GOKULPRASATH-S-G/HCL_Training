import java.util.List;
import java.util.Optional;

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

        long passedCount = students.stream()
                .filter(student -> student.marks() >= 50)
                .count();

        double highestMark = students.stream()
                .mapToDouble(Student::marks)
                .max()
                .orElse(0);

        double averageMark = students.stream()
                .mapToDouble(Student::marks)
                .average()
                .orElse(0);

        System.out.println("=== Student Marks Analysis ===");
        System.out.println("Total students: " + students.size());
        System.out.println("Passed students: " + passedCount);
        System.out.println("Highest mark: " + highestMark);
        System.out.printf("Average mark: %.2f%n", averageMark);

        int searchId = 115;

        Optional<Student> searchResult = students.stream()
                .filter(student -> student.id() == searchId)
                .findFirst();

        System.out.println("\n=== Student Search ===");

        searchResult.ifPresentOrElse(
                student -> System.out.println(
                        "Found: " + student.name()
                                + " (Marks: " + student.marks() + ")"),
                () -> System.out.println(
                        "Student not found for ID " + searchId));

        System.out.println("\n=== Student Grade Reports ===");

        students.forEach(student -> {

            String grade = switch ((int) student.marks() / 10) {
                case 10, 9 -> "A";
                case 8 -> "B";
                case 7 -> "C";
                case 6 -> "D";
                case 5 -> "E";
                default -> "F";
            };

            String report = """
                    Student ID : %d
                    Name       : %s
                    Marks      : %.1f
                    Grade      : %s
                    --------------------
                    """.formatted(
                    student.id(),
                    student.name(),
                    student.marks(),
                    grade);

            System.out.print(report);
        });
    }
}