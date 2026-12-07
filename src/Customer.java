/**
 * Represents a regular cafe customer with basic contact information and loyalty points.
 * Uses protected points visibility so VIP subclasses can directly customize point accumulation.
 */
public class Customer {

    private String customerId;
    private String name;
    private String phone;
    protected int points;

    /**
     * Constructs a regular Customer with zero initial loyalty points.
     *
     * @param id    Unique customer ID
     * @param name  Customer full name
     * @param phone Customer phone number
     */
    public Customer(String id, String name, String phone) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer ID cannot be empty.");
        }
        this.customerId = id.trim();
        setName(name);
        setPhone(phone);
        this.points = 0;
    }

    // ==================== Setters & Getters ====================

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        this.name = name.trim();
    }

    public void setPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }
        this.phone = phone.trim();
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public int getPoints() {
        return points;
    }

    // ==================== Business Methods ====================

    /**
     * Applies customer discount to the order subtotal.
     * Regular customers pay the full amount without a discount.
     *
     * @param total Order subtotal before discount
     * @return Final total after discount
     */
    public double applyDiscount(double total) {
        if (total < 0) {
            throw new IllegalArgumentException("Order total cannot be negative.");
        }
        return Math.round(total * 100.0) / 100.0;
    }

    /**
     * Awards loyalty points at a rate of 1 point per RM 1 spent.
     *
     * @param amount Final paid amount
     */
    public void earnPoints(double amount) {
        if (amount > 0) {
            this.points += (int) Math.floor(amount);
        }
    }

    // ==================== toString ====================

    @Override
    public String toString() {
        return String.format(
            "[%s] %s (Phone: %s | Tier: Regular | Points: %d)",
            customerId, name, phone, points
        );
    }
}
