/**
 * Custom checked exception thrown when a cash payment provided by a customer
 * is less than the total amount due for an order.
 */
public class InsufficientPaymentException extends Exception {

    /**
     * Constructs an InsufficientPaymentException with the specified detail message.
     *
     * @param message Explanation of the insufficient payment
     */
    public InsufficientPaymentException(String message) {
        super(message);
    }
}
