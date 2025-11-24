import java.util.Scanner;
import java.text.DecimalFormat;
import java.util.HashMap;

public class RestaurantOrderingSystem_beta {

    // List of food items
    private static String[] menuItems = {"Pizza", "Burger", "Sushi", "Pasta", "Steak"};

    // Prices for each food item
    private static double[] prices = {12.50, 10.00, 15.00, 11.50, 20.00};

    // Tax rate 6%
    private static final double TAX_RATE = 0.06;

    // Format numbers to 2 decimal places
    private static DecimalFormat df = new DecimalFormat("0.00");

    // Store items and quantity ordered
    private static HashMap<String, Integer> cart = new HashMap<>();

    // Scanner to read user input
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // Welcome message
        System.out.println("## Welcome to our food ordering application ##");

        boolean ordering = true; // keep asking user to order

        // Main loop for ordering
        while (ordering) {
            showMenu(); // show menu

            int itemChoice = getValidInput("Enter item number (1-" + menuItems.length + "): ", 1, menuItems.length);

            // --- SWITCH STATEMENT ADDED HERE ---
            switch (itemChoice) {
                case 1:
                    System.out.println("You selected Pizza.");
                    break;
                case 2:
                    System.out.println("You selected Burger.");
                    break;
                case 3:
                    System.out.println("You selected Sushi.");
                    break;
                case 4:
                    System.out.println("You selected Pasta.");
                    break;
                case 5:
                    System.out.println("You selected Steak.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
            // --- END OF SWITCH ---

            int quantity = getValidInput("Enter quantity: ", 1, 20);

            addToCart(itemChoice - 1, quantity); // add item to cart

            // Ask if user wants to order more
            System.out.print("Do you want to order more? (y/n): ");
            String cont = scanner.next();
            scanner.nextLine(); // remove leftover newline
            if (!cont.equalsIgnoreCase("y")) { // if not 'y', stop ordering
                ordering = false;
            }
        }

        // Show receipt
        printReceipt();
        System.out.println("Thank you for ordering!");
    }

    // Show menu items
    private static void showMenu() {
        System.out.println("\n------ Menu ------");
        for (int i = 0; i < menuItems.length; i++) {
            System.out.println((i + 1) + ". " + menuItems[i] + " - RM " + df.format(prices[i]));
        }
    }

    // Get valid number input from user
    private static int getValidInput(String prompt, int min, int max) {
        int input;
        do {
            System.out.print(prompt);
            while (!scanner.hasNextInt()) { // check input is number
                System.out.print("Invalid input. " + prompt);
                scanner.next(); // remove invalid input
            }
            input = scanner.nextInt();
            if (input < min || input > max) { // check number in range
                System.out.println("Input out of range. Try again.");
            }
        } while (input < min || input > max); // repeat until correct
        return input;
    }

    // Add item to cart
    private static void addToCart(int index, int quantity) {
        String item = menuItems[index]; // get item name
        cart.put(item, cart.getOrDefault(item, 0) + quantity); // add quantity
        System.out.println(quantity + " x " + item + " added to cart.");
    }

    // Show receipt
    private static void printReceipt() {
        System.out.println("\n------ Receipt ------");
        double subtotal = 0;

        // Show each item in cart
        for (String item : cart.keySet()) {
            int qty = cart.get(item);
            double price = findPrice(item);
            double total = price * qty;
            subtotal += total;
            System.out.println(item + " x " + qty + " = RM " + df.format(total));
        }

        double tax = subtotal * TAX_RATE; // calculate tax
        double total = subtotal + tax; // total with tax

        System.out.println("Subtotal: RM " + df.format(subtotal));
        System.out.println("Tax (6%): RM " + df.format(tax));
        System.out.println("Total: RM " + df.format(total));
    }

    // Find price of item
    private static double findPrice(String item) {
        for (int i = 0; i < menuItems.length; i++) {
            if (menuItems[i].equals(item)) return prices[i];
        }
        return 0; // return 0 nothing is found
    }
}
