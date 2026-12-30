import java.util.List;

public class Main {

    public static void main(String[] args) {

        List<Student> students = List.of(
                new Student(101, "Arun", 85),
                new Student(102, "Bala", 45),
                new Student(103, "Karthik", 92),
                new Student(104, "David", 65),
                new Student(105, "Kumar", 38));

        System.out.println("=== Student Records ===");

        students.forEach(student -> System.out.println(
                student.id() + " | " +
                        student.name() + " | " +
                        student.marks()));
    }
}
