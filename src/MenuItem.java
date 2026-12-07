/**
 * Abstract superclass representing a generic item on the cafe menu.
 * Encapsulates common attributes such as ID, name, base price, and stock level,
 * and enforces polymorphic pricing and detail formatting across subclasses.
 */
public abstract class MenuItem {

    private String itemId;
    private String name;
    private double basePrice;
    private int stock;

    /**
     * Constructs a MenuItem with validated base price and stock.
     *
     * @param id    Unique menu item identifier (e.g., B001, P001)
     * @param name  Display name of the menu item
     * @param price Base price before customizations (must be non-negative)
     * @param stock Initial available stock quantity (must be non-negative)
     */
    public MenuItem(String id, String name, double price, int stock) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Item ID cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name cannot be empty.");
        }
        this.itemId = id.trim();
        this.name = name.trim();
        setBasePrice(price);
        setStock(stock);
    }

    // ==================== Setters & Getters ====================

    /**
     * Updates the base price of the menu item after validating non-negativity.
     *
     * @param price New base price
     */
    public void setBasePrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Base price cannot be negative.");
        }
        this.basePrice = price;
    }

    /**
     * Updates the stock quantity after validating non-negativity.
     *
     * @param stock New stock quantity
     */
    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }
        this.stock = stock;
    }

    public String getItemId() {
        return itemId;
    }

    public String getName() {
        return name;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public int getStock() {
        return stock;
    }

    // ==================== Business Methods ====================

    /**
     * Deducts the ordered quantity from current stock.
     *
     * @param qty Quantity to deduct (must be positive)
     * @throws OutOfStockException if requested quantity exceeds available stock
     */
    public void reduceStock(int qty) throws OutOfStockException {
        if (qty <= 0) {
            throw new IllegalArgumentException("Order quantity must be greater than zero.");
        }
        if (qty > this.stock) {
            throw new OutOfStockException(
                "Insufficient stock for " + name + " (" + itemId + "). Available: "
                + this.stock + ", Requested: " + qty
            );
        }
        this.stock -= qty;
    }

    /**
     * Replenishes inventory by adding the specified positive quantity.
     *
     * @param qty Quantity to add to stock
     */
    public void restock(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Restock quantity must be greater than zero.");
        }
        this.stock += qty;
    }

    /**
     * Calculates the final unit price of the item.
     * Subclasses override this method to apply item-specific surcharges.
     *
     * @return Calculated unit price
     */
    public double calculatePrice() {
        return basePrice;
    }

    /**
     * Returns a formatted summary of subclass-specific customization details.
     *
     * @return Item customization details
     */
    public abstract String getItemDetails();

    // ==================== toString ====================

    @Override
    public abstract String toString();
}
