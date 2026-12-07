import java.util.ArrayList;

/**
 * Represents a customizable beverage menu item.
 * Extends MenuItem with cup size, ice level, and optional add-ons.
 */
public class Beverage extends MenuItem {

    private static final double MEDIUM_SURCHARGE = 2.00;
    private static final double LARGE_SURCHARGE = 4.00;
    private static final double ADDON_PRICE = 1.50;

    private String size;
    private String iceLevel;
    private ArrayList<String> addOns;

    /**
     * Constructs a Beverage item with size and ice level preferences.
     *
     * @param id    Unique beverage ID
     * @param name  Beverage name
     * @param price Base price (Small size, no add-ons)
     * @param stock Available stock
     * @param size  Cup size ("S", "M", or "L")
     * @param ice   Ice level (e.g., "Hot", "No Ice", "Less Ice", "Normal Ice")
     */
    public Beverage(String id, String name, double price, int stock, String size, String ice) {
        super(id, name, price, stock);
        setSize(size);
        setIceLevel(ice);
        this.addOns = new ArrayList<>();
    }

    // ==================== Setters & Getters ====================

    /**
     * Sets and normalizes the cup size ("S", "M", or "L").
     *
     * @param size Cup size
     */
    public void setSize(String size) {
        if (size == null || size.trim().isEmpty()) {
            throw new IllegalArgumentException("Cup size cannot be empty.");
        }
        String normalized = size.trim().toUpperCase();
        if (normalized.equals("SMALL")) {
            normalized = "S";
        } else if (normalized.equals("MEDIUM")) {
            normalized = "M";
        } else if (normalized.equals("LARGE")) {
            normalized = "L";
        }
        if (!normalized.equals("S") && !normalized.equals("M") && !normalized.equals("L")) {
            throw new IllegalArgumentException("Invalid cup size. Choose S, M, or L.");
        }
        this.size = normalized;
    }

    /**
     * Sets the ice level preference for the beverage.
     *
     * @param iceLevel Ice preference
     */
    public void setIceLevel(String iceLevel) {
        if (iceLevel == null || iceLevel.trim().isEmpty()) {
            throw new IllegalArgumentException("Ice level cannot be empty.");
        }
        this.iceLevel = iceLevel.trim();
    }

    public String getSize() {
        return size;
    }

    public String getIceLevel() {
        return iceLevel;
    }

    /**
     * Returns a copy of the add-ons list to preserve encapsulation.
     *
     * @return List of selected add-ons
     */
    public ArrayList<String> getAddOns() {
        return new ArrayList<>(addOns);
    }

    // ==================== Business Methods ====================

    /**
     * Adds an extra topping or modifier to the beverage.
     *
     * @param addOn Add-on name (e.g., "Oat Milk", "Espresso Shot")
     */
    public void addAddOn(String addOn) {
        if (addOn == null || addOn.trim().isEmpty()) {
            throw new IllegalArgumentException("Add-on name cannot be empty.");
        }
        this.addOns.add(addOn.trim());
    }

    /**
     * Calculates unit price including cup size upcharge and add-ons.
     *
     * @return Final beverage unit price
     */
    @Override
    public double calculatePrice() {
        double price = getBasePrice();
        if ("M".equals(size)) {
            price += MEDIUM_SURCHARGE;
        } else if ("L".equals(size)) {
            price += LARGE_SURCHARGE;
        }
        price += addOns.size() * ADDON_PRICE;
        return Math.round(price * 100.0) / 100.0;
    }

    /**
     * Returns formatted beverage customization details.
     *
     * @return Size, ice level, and add-ons summary
     */
    @Override
    public String getItemDetails() {
        String addOnSummary = addOns.isEmpty() ? "None" : String.join(", ", addOns);
        return String.format("Size: %s | Ice: %s | Add-ons: %s", size, iceLevel, addOnSummary);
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
