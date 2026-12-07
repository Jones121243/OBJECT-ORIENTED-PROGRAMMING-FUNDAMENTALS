import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * Core Order class combining composition (OrderItem list and Payment)
 * with aggregation (Customer reference).
 */
public class Order {

    private static final DateTimeFormatter RECEIPT_DATE_FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String orderId;
    private Customer customer;
    private ArrayList<OrderItem> items;
    private Payment payment;
    private LocalDateTime orderDate;
    private String status;

    /**
     * Constructs a new Pending Order associated with a Customer.
     *
     * @param orderId  Unique order identifier
     * @param customer Customer placing the order
     */
    public Order(String orderId, Customer customer) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID cannot be empty.");
        }
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }
        this.orderId = orderId.trim();
        this.customer = customer;
        this.items = new ArrayList<>();
        this.payment = null;
        this.orderDate = LocalDateTime.now();
        this.status = "Pending";
    }

    // ==================== Setters & Getters ====================

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Order status cannot be empty.");
        }
        this.status = status.trim();
    }

    public String getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    /**
     * Returns a shallow copy of the order items list to protect internal composition.
     *
     * @return List of OrderItem objects
     */
    public ArrayList<OrderItem> getItems() {
        return new ArrayList<>(items);
    }

    public Payment getPayment() {
        return payment;
    }

    public String getStatus() {
        return status;
    }

    // ==================== Business Methods ====================

    /**
     * Adds an item to the order after deducting stock.
     * Merges quantity if an identical item with matching customizations already exists.
     *
     * @param item MenuItem to add
     * @param qty  Quantity to order
     * @throws OutOfStockException if requested quantity exceeds available stock
     */
    public void addItem(MenuItem item, int qty) throws OutOfStockException {
        if (item == null) {
            throw new IllegalArgumentException("Menu item cannot be null.");
        }
        item.reduceStock(qty);

        for (OrderItem existing : items) {
            if (existing.getItem().getItemId().equalsIgnoreCase(item.getItemId())
                    && existing.getItem().getItemDetails().equals(item.getItemDetails())) {
                existing.setQuantity(existing.getQuantity() + qty);
                return;
            }
        }
        items.add(new OrderItem(item, qty));
    }

    /**
     * Removes all line items matching the specified item ID and restores their stock.
     *
     * @param itemId ID of the menu item to remove from the order
     */
    public void removeItem(String itemId) {
        if (itemId == null || itemId.trim().isEmpty()) {
            throw new IllegalArgumentException("Item ID cannot be empty.");
        }
        String targetId = itemId.trim();
        boolean removed = false;

        Iterator<OrderItem> iterator = items.iterator();
        while (iterator.hasNext()) {
            OrderItem orderItem = iterator.next();
            if (orderItem.getItem().getItemId().equalsIgnoreCase(targetId)) {
                orderItem.getItem().restock(orderItem.getQuantity());
                iterator.remove();
                removed = true;
            }
        }

        if (!removed) {
            throw new IllegalArgumentException("Item ID '" + targetId + "' was not found in this order.");
        }
    }

    /**
     * Computes the order subtotal before any customer discount.
     *
     * @return Sum of all OrderItem subtotals
     */
    public double calculateSubtotal() {
        double subtotal = 0.0;
        for (OrderItem orderItem : items) {
            subtotal += orderItem.getSubtotal();
        }
        return Math.round(subtotal * 100.0) / 100.0;
    }

    /**
     * Computes the final payable total using polymorphic customer discount logic.
     *
     * @return Final total after discount
     */
    public double calculateFinalTotal() {
        return customer.applyDiscount(calculateSubtotal());
    }

    /**
     * Generates a formatted console receipt showing items, discounts, payment, and points.
     *
     * @return Multi-line receipt string
     */
    public String generateReceipt() {
        StringBuilder sb = new StringBuilder();
        double subtotal = calculateSubtotal();
        double finalTotal = calculateFinalTotal();
        double discount = Math.round((subtotal - finalTotal) * 100.0) / 100.0;

        sb.append("\n============================================================\n");
        sb.append("                  SUNWAY BREW CAFE - RECEIPT                \n");
        sb.append("============================================================\n");
        sb.append(String.format("Order ID   : %s%n", orderId));
        sb.append(String.format("Date/Time  : %s%n", orderDate.format(RECEIPT_DATE_FMT)));
        sb.append(String.format("Status     : %s%n", status));
        sb.append(String.format("Customer   : %s (%s)%n", customer.getName(), customer.getCustomerId()));
        if (customer instanceof VIPCustomer) {
            VIPCustomer vip = (VIPCustomer) customer;
            sb.append(String.format("Membership : VIP %s (%.0f%% Discount)%n",
                vip.getMembershipTier(), vip.getDiscountRate() * 100));
        } else {
            sb.append("Membership : Regular Customer\n");
        }
        sb.append("------------------------------------------------------------\n");
        sb.append(String.format("%-4s %-20s %3s %10s %10s%n", "ID", "Item", "Qty", "Unit(RM)", "Total(RM)"));
        sb.append("------------------------------------------------------------\n");

        for (OrderItem oi : items) {
            MenuItem mi = oi.getItem();
            sb.append(String.format(
                "%-4s %-20s %3d %10.2f %10.2f%n",
                mi.getItemId(), mi.getName(), oi.getQuantity(), mi.calculatePrice(), oi.getSubtotal()
            ));
            sb.append(String.format("     -> %s%n", mi.getItemDetails()));
        }

        sb.append("------------------------------------------------------------\n");
        sb.append(String.format("%-40s RM %10.2f%n", "Subtotal:", subtotal));
        sb.append(String.format("%-40s-RM %10.2f%n", "Member Discount:", discount));
        sb.append(String.format("%-40s RM %10.2f%n", "FINAL TOTAL:", finalTotal));
        sb.append("------------------------------------------------------------\n");

        if (payment != null) {
            sb.append(String.format("Payment ID : %s%n", payment.getPaymentId()));
            sb.append(String.format("Method     : %s%n", payment.getPaymentMethod()));
            sb.append(String.format("Amount Paid: RM %.2f%n", payment.getAmountPaid()));
            if ("Cash".equalsIgnoreCase(payment.getPaymentMethod())) {
                double change = Math.max(0.0, Math.round((payment.getAmountPaid() - finalTotal) * 100.0) / 100.0);
                sb.append(String.format("Change     : RM %.2f%n", change));
            }
        } else {
            sb.append("Payment    : Pending\n");
        }

        sb.append(String.format("Total Loyalty Points: %d pts%n", customer.getPoints()));
        sb.append("============================================================\n");
        sb.append("           Thank you for visiting Sunway Brew Cafe!       \n");
        sb.append("============================================================\n");
        return sb.toString();
    }

    // ==================== toString ====================

    @Override
    public String toString() {
        String payMethod = (payment != null) ? payment.getPaymentMethod() : "None";
        return String.format(
            "Order[%s] | %s | Customer: %s | Items: %d | Total: RM %.2f | Payment: %s | Status: %s",
            orderId,
            orderDate.format(RECEIPT_DATE_FMT),
            customer.getName(),
            items.size(),
            calculateFinalTotal(),
            payMethod,
            status
        );
    }
}
