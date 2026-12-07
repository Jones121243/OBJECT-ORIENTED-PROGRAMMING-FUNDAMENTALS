/**
 * Represents a VIP loyalty member who receives percentage discounts
 * and earns double loyalty points on every purchase.
 */
public class VIPCustomer extends Customer {

    private String membershipTier;
    private double discountRate;

    /**
     * Constructs a VIPCustomer with a membership tier and discount rate.
     *
     * @param id    Unique customer ID
     * @param name  Customer full name
     * @param phone Customer phone number
     * @param tier  VIP tier name (e.g., "Silver", "Gold", "Platinum")
     * @param rate  Discount rate between 0.0 and 1.0 (e.g., 0.15 for 15%)
     */
    public VIPCustomer(String id, String name, String phone, String tier, double rate) {
        super(id, name, phone);
        setMembershipTier(tier);
        setDiscountRate(rate);
    }

    // ==================== Setters & Getters ====================

    public void setMembershipTier(String tier) {
        if (tier == null || tier.trim().isEmpty()) {
            throw new IllegalArgumentException("Membership tier cannot be empty.");
        }
        this.membershipTier = tier.trim();
    }

    public void setDiscountRate(double rate) {
        if (rate < 0.0 || rate > 1.0) {
            throw new IllegalArgumentException("Discount rate must be between 0.0 and 1.0.");
        }
        this.discountRate = rate;
    }

    public String getMembershipTier() {
        return membershipTier;
    }

    public double getDiscountRate() {
        return discountRate;
    }

    // ==================== Business Methods ====================

    /**
     * Applies the VIP percentage discount to the order subtotal.
     *
     * @param total Order subtotal before discount
     * @return Discounted final total rounded to 2 decimal places
     */
    @Override
    public double applyDiscount(double total) {
        if (total < 0) {
            throw new IllegalArgumentException("Order total cannot be negative.");
        }
        double discounted = total * (1.0 - discountRate);
        return Math.round(discounted * 100.0) / 100.0;
    }

    /**
     * Awards double loyalty points (2 points per RM 1 spent) by directly
     * updating the inherited protected points field.
     *
     * @param amount Final paid amount
     */
    @Override
    public void earnPoints(double amount) {
        if (amount > 0) {
            this.points += (int) Math.floor(amount) * 2;
        }
    }

    // ==================== toString ====================

    @Override
    public String toString() {
        return String.format(
            "[%s] %s (Phone: %s | Tier: VIP %s (%.0f%% off) | Points: %d)",
            getCustomerId(), getName(), getPhone(), membershipTier, discountRate * 100, points
        );
    }
}
