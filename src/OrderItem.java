/**
 * Represents a single line item within an Order, linking a MenuItem
 * (aggregation) with the ordered quantity.
 */
public class OrderItem {

    private MenuItem item;
    private int quantity;

    /**
     * Constructs an OrderItem with a menu item and positive quantity.
     *
     * @param item Ordered MenuItem instance
     * @param qty  Ordered quantity (must be positive)
     */
    public OrderItem(MenuItem item, int qty) {
        if (item == null) {
            throw new IllegalArgumentException("Menu item cannot be null.");
        }
        this.item = item;
        setQuantity(qty);
    }

    // ==================== Setters & Getters ====================

    /**
     * Updates the quantity of this line item after validating positivity.
     *
     * @param qty New quantity
     */
    public void setQuantity(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        this.quantity = qty;
    }

    public MenuItem getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    // ==================== Business Methods ====================

    /**
     * Calculates the subtotal for this line item using polymorphic unit pricing.
     *
     * @return Unit price multiplied by quantity
     */
    public double getSubtotal() {
        return Math.round(item.calculatePrice() * quantity * 100.0) / 100.0;
    }

    // ==================== toString ====================

    @Override
    public String toString() {
        return String.format(
            "%-20s x%-2d @ RM %6.2f = RM %7.2f (%s)",
            item.getName(), quantity, item.calculatePrice(), getSubtotal(), item.getItemDetails()
        );
    }
}
