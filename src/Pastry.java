/**
 * Represents a bakery or pastry menu item.
 * Extends MenuItem with heating service and gluten-free option attributes.
 */
public class Pastry extends MenuItem {

    private static final double HEATING_SURCHARGE = 1.00;
    private static final double GLUTEN_FREE_SURCHARGE = 2.00;

    private boolean isHeated;
    private boolean isGlutenFree;

    /**
     * Constructs a Pastry item with heating and gluten-free preferences.
     *
     * @param id     Unique pastry ID
     * @param name   Pastry name
     * @param price  Base price
     * @param stock  Available stock
     * @param heated Whether the pastry should be warmed before serving
     * @param gf     Whether the gluten-free version is selected
     */
    public Pastry(String id, String name, double price, int stock, boolean heated, boolean gf) {
        super(id, name, price, stock);
        setHeated(heated);
        setGlutenFree(gf);
    }

    // ==================== Setters & Getters ====================

    public void setHeated(boolean heated) {
        this.isHeated = heated;
    }

    public void setGlutenFree(boolean gf) {
        this.isGlutenFree = gf;
    }

    public boolean isHeated() {
        return isHeated;
    }

    public boolean isGlutenFree() {
        return isGlutenFree;
    }

    // ==================== Business Methods ====================

    /**
     * Calculates unit price including heating and gluten-free surcharges if selected.
     *
     * @return Final pastry unit price
     */
    @Override
    public double calculatePrice() {
        double price = getBasePrice();
        if (isHeated) {
            price += HEATING_SURCHARGE;
        }
        if (isGlutenFree) {
            price += GLUTEN_FREE_SURCHARGE;
        }
        return Math.round(price * 100.0) / 100.0;
    }

    /**
     * Returns formatted pastry customization details.
     *
     * @return Heating and gluten-free summary
     */
    @Override
    public String getItemDetails() {
        return String.format(
            "Heated: %s | Gluten-Free: %s",
            isHeated ? "Yes" : "No",
            isGlutenFree ? "Yes" : "No"
        );
    }

    // ==================== toString ====================

    @Override
    public String toString() {
        return String.format(
            "[%s] %-22s | Base: RM %6.2f | Stock: %3d | %s",
            getItemId(), getName(), getBasePrice(), getStock(), getItemDetails()
        );
    }
}
