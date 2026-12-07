import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Main controller and console entry point for the Cafe POS & Loyalty System.
 * Aggregates menu items, registered customers, and orders, and coordinates
 * the interactive point-of-sale workflow and exception handling.
 */
public class CafeSystem {

    private ArrayList<MenuItem> menu;
    private ArrayList<Customer> customers;
    private ArrayList<Order> orders;
    private Scanner scanner;

    /**
     * Constructs a CafeSystem controller and initializes sample menu and customer data.
     */
    public CafeSystem() {
        this.menu = new ArrayList<>();
        this.customers = new ArrayList<>();
        this.orders = new ArrayList<>();
        this.scanner = new Scanner(System.in);
        initializeData();
    }

    // ==================== Getters ====================

    public ArrayList<MenuItem> getMenu() {
        return new ArrayList<>(menu);
    }

    public ArrayList<Customer> getCustomers() {
        return new ArrayList<>(customers);
    }

    public ArrayList<Order> getOrders() {
        return new ArrayList<>(orders);
    }

    // ==================== Business Methods ====================

    /**
     * Populates initial sample beverages, pastries, regular customers, and VIP members.
     */
    public void initializeData() {
        menu.clear();
        customers.clear();

        // Beverages
        menu.add(new Beverage("B001", "Americano", 8.00, 20, "M", "Normal Ice"));
        menu.add(new Beverage("B002", "Caramel Latte", 11.50, 15, "M", "Normal Ice"));
        menu.add(new Beverage("B003", "Matcha Green Tea", 12.00, 10, "M", "Less Ice"));
        menu.add(new Beverage("B004", "Chocolate Mocha", 12.50, 12, "M", "Hot"));

        // Pastries
        menu.add(new Pastry("P001", "Butter Croissant", 7.50, 10, true, false));
        menu.add(new Pastry("P002", "Blueberry Muffin", 8.50, 8, false, false));
        menu.add(new Pastry("P003", "Almond Tart", 10.00, 5, false, true));
        menu.add(new Pastry("P004", "Burnt Cheesecake", 14.00, 6, false, true));

        // Sample Customers (Regular & VIP)
        customers.add(new Customer("C001", "Alice Tan", "0123456789"));
        customers.add(new Customer("C002", "Bob Lim", "0198765432"));
        customers.add(new VIPCustomer("V001", "Chloe Wong", "0112233445", "Gold", 0.15));
        customers.add(new VIPCustomer("V002", "Daniel Lee", "0187654321", "Platinum", 0.20));
    }

    /**
     * Displays all menu items grouped into Beverages and Pastries along with pricing notes.
     */
    public void displayMenu() {
        System.out.println("\n============================================================================");
        System.out.println("                         SUNWAY BREW CAFE - MENU                            ");
        System.out.println("============================================================================");

        System.out.println("--- BEVERAGES (Size: S +RM0 | M +RM2.00 | L +RM4.00 | Add-on +RM1.50 each) ---");
        System.out.printf("%-6s %-22s %12s %8s%n", "ID", "Name", "Base(RM)", "Stock");
        for (MenuItem item : menu) {
            if (item instanceof Beverage) {
                System.out.printf("%-6s %-22s %12.2f %8d%n",
                    item.getItemId(), item.getName(), item.getBasePrice(), item.getStock());
            }
        }

        System.out.println("\n--- PASTRIES (Heated +RM1.00 | Gluten-Free +RM2.00) -----------------------");
        System.out.printf("%-6s %-22s %12s %8s%n", "ID", "Name", "Base(RM)", "Stock");
        for (MenuItem item : menu) {
            if (item instanceof Pastry) {
                System.out.printf("%-6s %-22s %12.2f %8d%n",
                    item.getItemId(), item.getName(), item.getBasePrice(), item.getStock());
            }
        }
        System.out.println("============================================================================");
    }

    /**
     * Creates a new Order for the given customer and registers it in the system order list.
     *
     * @param customer Customer placing the order
     * @return Newly created Order object
     */
    public Order createOrder(Customer customer) {
        String orderId = String.format("ORD%03d", orders.size() + 1);
        Order order = new Order(orderId, customer);
        orders.add(order);
        return order;
    }

    /**
     * Searches registered customers by phone number.
     *
     * @param phone Customer phone number
     * @return Matching Customer object, or null if not found
     */
    public Customer findCustomerByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        String target = phone.trim();
        for (Customer customer : customers) {
            if (customer.getPhone().equals(target)) {
                return customer;
            }
        }
        return null;
    }

    /**
     * Displays total sales revenue, discount summary, and all completed orders.
     */
    public void viewSalesReport() {
        System.out.println("\n============================================================================");
        System.out.println("                         DAILY SALES REPORT                                 ");
        System.out.println("============================================================================");

        int paidOrderCount = 0;
        int totalItemsSold = 0;
        double totalRevenue = 0.0;
        double totalDiscounts = 0.0;

        for (Order order : orders) {
            if ("Paid".equalsIgnoreCase(order.getStatus())) {
                paidOrderCount++;
                double subtotal = order.calculateSubtotal();
                double finalTotal = order.calculateFinalTotal();
                totalRevenue += finalTotal;
                totalDiscounts += (subtotal - finalTotal);
                for (OrderItem oi : order.getItems()) {
                    totalItemsSold += oi.getQuantity();
                }
                System.out.println(order);
            }
        }

        if (paidOrderCount == 0) {
            System.out.println("No completed orders recorded yet.");
        }

        System.out.println("----------------------------------------------------------------------------");
        System.out.printf("Completed Orders : %d%n", paidOrderCount);
        System.out.printf("Total Items Sold : %d%n", totalItemsSold);
        System.out.printf("Total Discounts  : RM %.2f%n", Math.round(totalDiscounts * 100.0) / 100.0);
        System.out.printf("Total Revenue    : RM %.2f%n", Math.round(totalRevenue * 100.0) / 100.0);
        System.out.println("============================================================================");
    }

    // ==================== Console Interactive Helpers ====================

    /**
     * Runs the main interactive POS console loop.
     */
    public void start() {
        boolean running = true;
        System.out.println("============================================");
        System.out.println("   Welcome to Sunway Brew POS & Loyalty     ");
        System.out.println("============================================");

        while (running) {
            printMainMenu();
            int choice = readInt("Select an option (1-4): ");
            switch (choice) {
                case 1:
                    displayMenu();
                    break;
                case 2:
                    handleNewOrder();
                    break;
                case 3:
                    handleAdminMode();
                    break;
                case 4:
                    System.out.println("Thank you for using Sunway Brew POS. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("[Warning] Invalid choice. Please enter a number between 1 and 4.");
            }
        }
    }

    private void printMainMenu() {
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1. Display Menu");
        System.out.println("2. Create New Order");
        System.out.println("3. Admin Mode (Restock / Sales Report / Customers)");
        System.out.println("4. Exit");
    }

    private void handleNewOrder() {
        System.out.println("\n--- NEW ORDER ---");
        Customer customer = identifyOrRegisterCustomer();
        Order order = createOrder(customer);

        boolean ordering = true;
        while (ordering) {
            displayMenu();
            System.out.print("Enter Item ID to add (or type DONE / REMOVE / CANCEL): ");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("DONE")) {
                if (order.getItems().isEmpty()) {
                    System.out.println("[Info] Cart is empty. Order cancelled.");
                    order.setStatus("Cancelled");
                    return;
                }
                ordering = reviewCartBeforeCheckout(order);
            } else if (input.equalsIgnoreCase("CANCEL")) {
                cancelAndRestoreOrder(order);
                return;
            } else if (input.equalsIgnoreCase("REMOVE")) {
                handleRemoveItem(order);
            } else {
                MenuItem catalogItem = findMenuItemById(input);
                if (catalogItem == null) {
                    System.out.println("[Error] Menu item ID '" + input + "' not found. Please try again.");
                    continue;
                }
                addCustomizedItemToOrder(order, catalogItem);
            }
        }

        if (!"Cancelled".equalsIgnoreCase(order.getStatus())) {
            processCheckout(order);
        }
    }

    private Customer identifyOrRegisterCustomer() {
        String phone;
        while (true) {
            System.out.print("Enter customer phone number: ");
            phone = scanner.nextLine().trim();
            if (!phone.isEmpty()) {
                break;
            }
            System.out.println("[Warning] Phone number cannot be empty.");
        }

        Customer customer = findCustomerByPhone(phone);
        if (customer != null) {
            if (customer instanceof VIPCustomer) {
                VIPCustomer vip = (VIPCustomer) customer;
                System.out.printf("Welcome back, %s! [VIP %s - %.0f%% Discount | Points: %d]%n",
                    vip.getName(), vip.getMembershipTier(), vip.getDiscountRate() * 100, vip.getPoints());
            } else {
                System.out.printf("Welcome back, %s! [Regular Customer | Points: %d]%n",
                    customer.getName(), customer.getPoints());
            }
            return customer;
        }

        System.out.println("Customer not found. Registering new customer...");
        String name;
        while (true) {
            System.out.print("Enter customer name: ");
            name = scanner.nextLine().trim();
            if (!name.isEmpty()) {
                break;
            }
            System.out.println("[Warning] Name cannot be empty.");
        }

        System.out.println("Select Membership Type:");
        System.out.println("1. Regular Customer (Free, 1 pt/RM)");
        System.out.println("2. VIP Silver (10% off, 2x pts)");
        System.out.println("3. VIP Gold (15% off, 2x pts)");
        System.out.println("4. VIP Platinum (20% off, 2x pts)");

        int type = readInt("Choose membership (1-4): ");
        Customer newCustomer;
        switch (type) {
            case 2:
                newCustomer = new VIPCustomer(generateCustomerId("V"), name, phone, "Silver", 0.10);
                break;
            case 3:
                newCustomer = new VIPCustomer(generateCustomerId("V"), name, phone, "Gold", 0.15);
                break;
            case 4:
                newCustomer = new VIPCustomer(generateCustomerId("V"), name, phone, "Platinum", 0.20);
                break;
            default:
                newCustomer = new Customer(generateCustomerId("C"), name, phone);
                break;
        }
        customers.add(newCustomer);
        System.out.println("Registered successfully: " + newCustomer);
        return newCustomer;
    }

    private void addCustomizedItemToOrder(Order order, MenuItem catalogItem) {
        int qty = readPositiveInt("Enter quantity for " + catalogItem.getName() + ": ");
        MenuItem customizedItem;

        if (catalogItem instanceof Beverage) {
            customizedItem = customizeBeverage((Beverage) catalogItem);
        } else if (catalogItem instanceof Pastry) {
            customizedItem = customizePastry((Pastry) catalogItem);
        } else {
            customizedItem = catalogItem;
        }

        try {
            order.addItem(customizedItem, qty);
            // Sync remaining catalog stock after successful deduction
            if (customizedItem != catalogItem) {
                catalogItem.setStock(customizedItem.getStock());
            }
            System.out.printf(
                "[Added] %dx %s (RM %.2f each) | Current Subtotal: RM %.2f%n",
                qty, customizedItem.getName(), customizedItem.calculatePrice(), order.calculateSubtotal()
            );
        } catch (OutOfStockException e) {
            System.out.println("[Out of Stock] " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    private Beverage customizeBeverage(Beverage template) {
        System.out.println("Select Cup Size: 1. Small (S, +RM0) | 2. Medium (M, +RM2.00) | 3. Large (L, +RM4.00)");
        int sizeChoice = readInt("Choice (1-3): ");
        String size = "M";
        if (sizeChoice == 1) {
            size = "S";
        } else if (sizeChoice == 3) {
            size = "L";
        }

        System.out.println("Select Ice Level: 1. Hot | 2. No Ice | 3. Less Ice | 4. Normal Ice");
        int iceChoice = readInt("Choice (1-4): ");
        String iceLevel;
        switch (iceChoice) {
            case 1:
                iceLevel = "Hot";
                break;
            case 2:
                iceLevel = "No Ice";
                break;
            case 3:
                iceLevel = "Less Ice";
                break;
            default:
                iceLevel = "Normal Ice";
                break;
        }

        Beverage customized = new Beverage(
            template.getItemId(),
            template.getName(),
            template.getBasePrice(),
            template.getStock(),
            size,
            iceLevel
        );

        boolean addingToppings = true;
        while (addingToppings) {
            System.out.println("Add-ons (+RM1.50 each): 1. Espresso Shot | 2. Oat Milk | 3. Caramel Drizzle | 4. Boba Pearls | 0. Done");
            int addOnChoice = readInt("Select add-on (0-4): ");
            switch (addOnChoice) {
                case 1:
                    customized.addAddOn("Espresso Shot");
                    break;
                case 2:
                    customized.addAddOn("Oat Milk");
                    break;
                case 3:
                    customized.addAddOn("Caramel Drizzle");
                    break;
                case 4:
                    customized.addAddOn("Boba Pearls");
                    break;
                case 0:
                    addingToppings = false;
                    break;
                default:
                    System.out.println("[Warning] Invalid add-on choice.");
            }
        }
        return customized;
    }

    private Pastry customizePastry(Pastry template) {
        boolean heated = readYesNo("Would you like the pastry heated? (+RM1.00) [Y/N]: ");
        boolean gf = readYesNo("Select Gluten-Free option? (+RM2.00) [Y/N]: ");
        return new Pastry(
            template.getItemId(),
            template.getName(),
            template.getBasePrice(),
            template.getStock(),
            heated,
            gf
        );
    }

    /**
     * Shows the current cart and lets the user confirm checkout, remove items,
     * continue shopping, or cancel the order.
     *
     * @return true to keep shopping, false to proceed to checkout or exit cancelled order
     */
    private boolean reviewCartBeforeCheckout(Order order) {
        while (true) {
            printCartSummary(order);
            System.out.println("1. Proceed to Checkout");
            System.out.println("2. Add More Items");
            System.out.println("3. Remove an Item");
            System.out.println("4. Cancel Order");

            int choice = readInt("Select an option (1-4): ");
            switch (choice) {
                case 1:
                    if (order.getItems().isEmpty()) {
                        System.out.println("[Info] Your cart is empty. Add items or cancel order.");
                        break;
                    }
                    return false;
                case 2:
                    return true;
                case 3:
                    handleRemoveItem(order);
                    if (order.getItems().isEmpty()) {
                        System.out.println("[Info] Cart is now empty.");
                    }
                    break;
                case 4:
                    cancelAndRestoreOrder(order);
                    return false;
                default:
                    System.out.println("[Warning] Invalid choice.");
            }
        }
    }

    private void handleRemoveItem(Order order) {
        if (order.getItems().isEmpty()) {
            System.out.println("[Info] Your cart is currently empty.");
            return;
        }
        printCartSummary(order);
        System.out.print("Enter Item ID to remove: ");
        String itemId = scanner.nextLine().trim();

        int qtyToRestore = 0;
        for (OrderItem oi : order.getItems()) {
            if (oi.getItem().getItemId().equalsIgnoreCase(itemId)) {
                qtyToRestore += oi.getQuantity();
            }
        }

        try {
            order.removeItem(itemId);
            MenuItem catalogItem = findMenuItemById(itemId);
            if (catalogItem != null && qtyToRestore > 0) {
                catalogItem.restock(qtyToRestore);
            }
            System.out.println("[Removed] Item " + itemId.toUpperCase() + " removed and stock restored.");
        } catch (IllegalArgumentException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    private void cancelAndRestoreOrder(Order order) {
        for (OrderItem oi : order.getItems()) {
            MenuItem catalogItem = findMenuItemById(oi.getItem().getItemId());
            if (catalogItem != null) {
                catalogItem.restock(oi.getQuantity());
            }
        }
        order.setStatus("Cancelled");
        System.out.println("[Cancelled] Order " + order.getOrderId() + " cancelled and stock restored.");
    }

    private void printCartSummary(Order order) {
        System.out.println("\n--- CURRENT CART (" + order.getOrderId() + ") ---");
        for (OrderItem oi : order.getItems()) {
            System.out.println("  " + oi);
        }
        double subtotal = order.calculateSubtotal();
        double finalTotal = order.calculateFinalTotal();
        double discount = Math.round((subtotal - finalTotal) * 100.0) / 100.0;
        System.out.printf("Subtotal   : RM %.2f%n", subtotal);
        System.out.printf("Discount   : -RM %.2f%n", discount);
        System.out.printf("Final Total: RM %.2f%n", finalTotal);
    }

    private void processCheckout(Order order) {
        double finalTotal = order.calculateFinalTotal();
        printCartSummary(order);

        while (true) {
            System.out.println("\nSelect Payment Method:");
            System.out.println("1. Cash");
            System.out.println("2. E-Wallet");
            System.out.println("3. Credit / Debit Card");
            System.out.println("0. Cancel Order");

            int methodChoice = readInt("Choose payment method (0-3): ");
            if (methodChoice == 0) {
                cancelAndRestoreOrder(order);
                return;
            }

            String paymentId = String.format("PAY%03d", orders.size());
            Payment payment;

            switch (methodChoice) {
                case 1:
                    payment = new Payment(paymentId, "Cash");
                    double cashGiven = readDouble(String.format("Amount due is RM %.2f. Enter cash received: RM ", finalTotal));
                    try {
                        double change = payment.processPayment(finalTotal, cashGiven);
                        System.out.printf("[Payment Approved] Cash received: RM %.2f | Change: RM %.2f%n",
                            cashGiven, change);
                        finalizePaidOrder(order, payment, finalTotal);
                        return;
                    } catch (InsufficientPaymentException e) {
                        System.out.println("[Payment Failed] " + e.getMessage());
                        System.out.println("Please enter a sufficient cash amount or choose another payment method.");
                    }
                    break;

                case 2:
                    payment = new Payment(paymentId, "E-Wallet");
                    System.out.print("Enter E-Wallet ID / Phone (min 4 chars, no spaces): ");
                    String walletId = scanner.nextLine().trim();
                    if (payment.processPayment(finalTotal, walletId)) {
                        System.out.println("[Payment Approved] E-Wallet charged: RM " + String.format("%.2f", finalTotal));
                        finalizePaidOrder(order, payment, finalTotal);
                        return;
                    } else {
                        System.out.println("[Payment Failed] Invalid E-Wallet ID. Please try again.");
                    }
                    break;

                case 3:
                    payment = new Payment(paymentId, "Card");
                    System.out.print("Enter Card Number (12-19 digits): ");
                    String cardNo = scanner.nextLine().trim();
                    System.out.print("Enter 4-6 digit PIN: ");
                    String pin = scanner.nextLine().trim();
                    if (payment.processPayment(finalTotal, cardNo, pin)) {
                        System.out.println("[Payment Approved] Card charged: RM " + String.format("%.2f", finalTotal));
                        finalizePaidOrder(order, payment, finalTotal);
                        return;
                    } else {
                        System.out.println("[Payment Failed] Invalid card number or PIN format. Please try again.");
                    }
                    break;

                default:
                    System.out.println("[Warning] Invalid payment option. Choose 0-3.");
            }
        }
    }

    private void finalizePaidOrder(Order order, Payment payment, double finalTotal) {
        order.setPayment(payment);
        order.setStatus("Paid");
        order.getCustomer().earnPoints(finalTotal);
        System.out.println(order.generateReceipt());
    }

    private void handleAdminMode() {
        boolean inAdmin = true;
        while (inAdmin) {
            System.out.println("\n--- ADMIN MODE ---");
            System.out.println("1. Restock Menu Item");
            System.out.println("2. View Sales Report");
            System.out.println("3. View Registered Customers");
            System.out.println("4. Back to Main Menu");

            int choice = readInt("Select an option (1-4): ");
            switch (choice) {
                case 1:
                    displayMenu();
                    System.out.print("Enter Item ID to restock: ");
                    String itemId = scanner.nextLine().trim();
                    MenuItem item = findMenuItemById(itemId);
                    if (item == null) {
                        System.out.println("[Error] Menu item ID '" + itemId + "' not found.");
                    } else {
                        int qty = readPositiveInt("Enter restock quantity for " + item.getName() + ": ");
                        item.restock(qty);
                        System.out.printf("[Restocked] %s (%s) new stock: %d%n",
                            item.getName(), item.getItemId(), item.getStock());
                    }
                    break;
                case 2:
                    viewSalesReport();
                    break;
                case 3:
                    System.out.println("\n--- REGISTERED CUSTOMERS ---");
                    for (Customer c : customers) {
                        System.out.println("  " + c);
                    }
                    break;
                case 4:
                    inAdmin = false;
                    break;
                default:
                    System.out.println("[Warning] Invalid choice. Please enter 1-4.");
            }
        }
    }

    private MenuItem findMenuItemById(String itemId) {
        if (itemId == null) {
            return null;
        }
        String target = itemId.trim();
        for (MenuItem item : menu) {
            if (item.getItemId().equalsIgnoreCase(target)) {
                return item;
            }
        }
        return null;
    }

    private String generateCustomerId(String prefix) {
        return String.format("%s%03d", prefix, customers.size() + 1);
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = scanner.nextInt();
                scanner.nextLine();
                return value;
            } catch (InputMismatchException e) {
                scanner.nextLine();
                System.out.println("[Input Error] Invalid number. Please enter an integer.");
            }
        }
    }

    private int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("[Input Error] Quantity must be greater than zero.");
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = scanner.nextDouble();
                scanner.nextLine();
                return value;
            } catch (InputMismatchException e) {
                scanner.nextLine();
                System.out.println("[Input Error] Invalid amount. Please enter a numeric value.");
            }
        }
    }

    private boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("Y") || input.equals("YES")) {
                return true;
            }
            if (input.equals("N") || input.equals("NO")) {
                return false;
            }
            System.out.println("[Input Error] Please enter Y or N.");
        }
    }

    // ==================== Entry Point ====================

    public static void main(String[] args) {
        CafeSystem system = new CafeSystem();
        system.start();
    }
}
