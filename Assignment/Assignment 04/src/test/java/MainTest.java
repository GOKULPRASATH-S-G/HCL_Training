import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class MainTest {

    @Test
    public void testCalculateTotal() {

        int result = Main.calculateTotal(1000, 5);

        assertEquals(5000, result);
    }
}