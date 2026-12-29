import java.util.List;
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

                Predicate<Student> passed = student -> student.marks() >= 50;

                Function<Student, String> displayDetails = student -> student.id() + " | " + student.name()
                                + " | Marks: " + student.marks();

                Consumer<Student> printStudent = student -> System.out.println(displayDetails.apply(student));

                System.out.println("Students who scored 50 or above:");
                students.stream()
                                .filter(passed)
                                .forEach(printStudent);
        }
}
