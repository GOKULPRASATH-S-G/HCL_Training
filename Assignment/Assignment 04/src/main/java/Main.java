public class Main {
    public static void main(String[] args) {

        int price = 1000;
        int quantity = 5;

        int total = calculateTotal(price, quantity);

        System.out.println("Product Price: " + price);
        System.out.println("Quantity: " + quantity);
        System.out.println("Total Amount: " + total);

    }

    public static int calculateTotal(int price, int quantity) {
        return price * quantity;
    }
}