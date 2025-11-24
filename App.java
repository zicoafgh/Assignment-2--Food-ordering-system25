import java.util.ArrayList;
import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.Map;
import java.util.Scanner;

public class App {

    // ANSI codes for colours
    static final String RED   = "\033[31m";
    static final String GREEN = "\033[32m";
    static final String RESET = "\033[0m"; // reset colour

    static final Scanner scanner = new Scanner(System.in);

    static final String[] mainMenu = {
        "View dishes",
        "Place an order",
        "Print receipt & Pay"
    };

    static ArrayList<String> dishList = new ArrayList<>();
    static HashMap<Integer, Double> dishPrices = new HashMap<>();

    static HashMap<String, HashMap<Integer, Integer>> currentOrders = new HashMap<>();

    static final double TAX_RATE = 0.06; // 6% tax for Malaysia

    /*
     * ROADMAP:
     * 1. Configure messages (delimiters + text colours)
     * 2. Handle main menu
     * 3. Handle restaurant menu (dishes and prices)
     * 4. Handle placing orders
     * 5. Handle printing receipt and payment
     */
    public static void main(String[] args) throws Exception {
        System.out.println(RESET);

        System.out.println("###########################################################");
        System.out.println("########                                             ######");
        System.out.println("########    Welcome to Bon A petit Restaurant!       ######"); 
        System.out.println("########                                             ######");
        System.out.println("###########################################################");

        initializeDishes();
        initializePrices();
        displayMainMenu();
        readUserChoice();
    }

    public static void initializeDishes() {
        dishList.add("Quiche");
        dishList.add("Burger");
        dishList.add("Fries");
        dishList.add("Pizza");
        dishList.add("Tacos");
        dishList.add("Sushi");
        dishList.add("Lasagna");
        dishList.add("Cannelloni");
        dishList.add("Lemon tart");
    }

    public static void initializePrices() {
        dishPrices.put(0, 2.0);
        dishPrices.put(1, 3.0);
        dishPrices.put(2, 1.5);
        dishPrices.put(3, 4.5);
        dishPrices.put(4, 2.75);
        dishPrices.put(5, 3.25);
        dishPrices.put(6, 5.0);
        dishPrices.put(7, 3.75);
        dishPrices.put(8, 4.25);
    }

    public static void displayMainMenu() {
        printDelimiter("MAIN MENU");
        for (int i = 0; i < mainMenu.length; i++) {
            print(" " + (i + 1) + ". " + mainMenu[i]);
        }
    }

    public static void readUserChoice() {
        printDelimiter("USER CHOICE");
        print("Please enter the number of your choice:");

        try {
            int choice = scanner.nextInt();
            consumeRemainingLine();
            switch (choice) {
                case 1:
                    viewDishes();
                    break;
                case 2:
                    placeOrder();
                    break;
                case 3:
                    printReceiptAndPay();
                    break;
                default:
                    throw new Exception("Invalid Option");
            }
        } catch (Exception error) {
            printError("An error occurred.");
            printError("The chosen option appears to be invalid. Please try again.");

            if (!"Invalid Option".equals(error.getMessage())) {
                consumeRemainingLine();
            }
            readUserChoice();
        }
    }

    public static void consumeRemainingLine() {
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
    }

    public static void viewDishes() {
        printSuccess("You chose to view the dishes.");
        displayRestaurantMenu();
        returnToMainMenu();
    }

    public static void placeOrder() {
        printDelimiter("PLACE ORDER");
        printSuccess("You chose to place an order.");

        String name = getUserName();
        if (name == null) {
            return; // back to main menu
        }

        displayRestaurantMenu();
        HashMap<Integer, Integer> order = new HashMap<>();
        boolean stop = false;
        do {
            chooseDish(order);
            print("Would you like to order another dish? (Y/N)");
            String response = scanner.nextLine();
            stop = response.equalsIgnoreCase("N");
        } while (!stop);

        currentOrders.put(name, order);
        printSuccess("Your order has been recorded.");
        displayOrderDetails(name);
        returnToMainMenu();
    }

    public static void printReceiptAndPay() {
        printDelimiter("RECEIPT & PAYMENT");
        printSuccess("You chose to finalize and pay the bill.");
        String clientName = getUserName();
        if (clientName == null) {
            return;
        }

        if (!currentOrders.containsKey(clientName)) {
            printError(clientName + " is not recognized as a client who placed an order!");
            returnToMainMenu();
            return;
        }

        HashMap<Integer, Integer> order = currentOrders.get(clientName);
        double subtotal = 0.0;

        // Compute subtotal
        for (Map.Entry<Integer, Integer> entry : order.entrySet()) {
            int dishIndex = entry.getKey();
            int qty = entry.getValue();
            double unitPrice = dishPrices.get(dishIndex);
            subtotal += unitPrice * qty;
        }

        double taxAmount = subtotal * TAX_RATE;
        double total = subtotal + taxAmount;

        // Print the receipt
        printDelimiter("RECEIPT");
        print("Customer: " + clientName);
        print("Order details:");
        for (Map.Entry<Integer, Integer> entry : order.entrySet()) {
            int dishIndex = entry.getKey();
            int qty = entry.getValue();
            String dish = dishList.get(dishIndex);
            double unitPrice = dishPrices.get(dishIndex);
            double lineCost = unitPrice * qty;
            print(" - " + qty + " x " + dish +
                  " @ " + String.format("RM %.2f", unitPrice) +
                  " each = " + String.format("RM %.2f", lineCost));
        }
        print("Subtotal: " + String.format(GREEN + "RM %.2f" + RESET, subtotal));
        print("Tax (" + (int)(TAX_RATE * 100) + "%): " + String.format("RM %.2f", taxAmount));
        print("Total: " + String.format(GREEN + "RM %.2f" + RESET, total));

        // Payment
        print("\nPlease enter the amount you are paying (in RM): ");
        try {
            double amountPaid = scanner.nextDouble();
            consumeRemainingLine();
            if (amountPaid < total) {
                printError("The amount paid is less than the total amount due.");
                printReceiptAndPay();
                return;
            }
            double change = amountPaid - total;
            printSuccess("Payment accepted.");
            print("Change: " + String.format("RM %.2f", change));
            printSuccess("Thank you for your order. See you again!");

            // Clear the order
            currentOrders.remove(clientName);

        } catch (Exception e) {
            consumeRemainingLine();
            printError("An error occurred. Please try again.");
            printReceiptAndPay();
            return;
        }

        returnToMainMenu();
    }

    public static void displayOrderDetails(String clientName) {
        printDelimiter("ORDER DETAILS");
        HashMap<Integer, Integer> order = currentOrders.get(clientName);
        print("Client name: " + clientName);
       // print("Order contents:");//
        for (Map.Entry<Integer, Integer> entry : order.entrySet()) {
            print(dishList.get(entry.getKey()) + " : " + entry.getValue() + " units");
        }
    }

    public static void chooseDish(HashMap<Integer, Integer> order) {
        printDelimiter("DISH SELECTION");
        print("Enter the number of the dish, please:");

        try {
            int dishNumber = scanner.nextInt();
            consumeRemainingLine();
            String dishName = dishList.get(dishNumber - 1);
            if (dishName == null) {
                throw new Exception("Invalid Option");
            }
            printSuccess("You chose: " + dishName + ".");
            int quantity = readQuantity(dishName);
            order.put(dishNumber - 1, quantity);
        } catch (Exception error) {
            printError("An error occurred.");
            printError("The dish number seems invalid. Please try again.");
            if (!"Invalid Option".equals(error.getMessage())) {
                consumeRemainingLine();
            }
            chooseDish(order);
        }
    }

    static int readQuantity(String dishName) {
        print("Enter how many " + dishName + "(s) you want:");

        try {
            int quantity = scanner.nextInt();
            consumeRemainingLine();
            if (quantity <= 0) {
                throw new Exception("Invalid Quantity");
            }
            return quantity;
        } catch (InputMismatchException exception) {
            consumeRemainingLine();
            printError("Invalid quantity. Please try again.");
            return readQuantity(dishName);
        } catch (Exception exception) {
            if (!"Invalid Quantity".equals(exception.getMessage())) {
                consumeRemainingLine();
            }
            printError("Invalid quantity. Please try again.");
            return readQuantity(dishName);
        }
    }

    public static String getUserName() {
        print("Please enter your name, or press 'Enter' to return to the main menu:");
        String name = scanner.nextLine();
        if (name.trim().isEmpty()) {
            displayMainMenu();
            readUserChoice();
            return null;
        }
        return name;
    }

    public static void returnToMainMenu() {
        print("\nPress the 'Enter' key to return to the main menu.\n");
        consumeRemainingLine();
        displayMainMenu();
        readUserChoice();
    }

    public static void displayRestaurantMenu() {
        printDelimiter("RESTAURANT MENU");
        for (int i = 0; i < dishList.size(); i++) {
            print(" " + (i + 1) + ". " + dishList.get(i) +
                  " - " + String.format("RM %.2f", dishPrices.get(i)));
        }
    }

    public static void print(String message) {
        System.out.print(RESET);
        System.out.println(message);
    }

    public static void printError(String message) {
        System.out.print(RED);
        System.out.println(message);
        System.out.print(RESET);
    }

    public static void printSuccess(String message) {
        System.out.print(GREEN);
        System.out.println(message);
        System.out.print(RESET);
    }

    public static void printDelimiter(String title) {
        print("\n==================== " + title + " =======================\n");
    }
}
