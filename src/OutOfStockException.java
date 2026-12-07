/**
 * Custom checked exception thrown when a requested item quantity
 * exceeds the available stock in inventory.
 */
public class OutOfStockException extends Exception {

    /**
     * Constructs an OutOfStockException with the specified detail message.
     *
     * @param message Explanation of the stock shortage
     */
    public OutOfStockException(String message) {
        super(message);
    }
}
