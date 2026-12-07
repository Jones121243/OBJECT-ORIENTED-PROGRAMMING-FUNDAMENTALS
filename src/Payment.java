/**
 * Handles order payment processing and state tracking.
 * Demonstrates compile-time polymorphism via three overloaded processPayment methods
 * supporting Cash, E-Wallet, and Card payments.
 */
public class Payment {

    private String paymentId;
    private double amountPaid;
    private String paymentMethod;
    private boolean isPaid;

    /**
     * Constructs a Payment record initialized as unpaid.
     *
     * @param paymentId Unique payment identifier
     * @param method    Payment method name ("Cash", "E-Wallet", or "Card")
     */
    public Payment(String paymentId, String method) {
        if (paymentId == null || paymentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment ID cannot be empty.");
        }
        if (method == null || method.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment method cannot be empty.");
        }
        this.paymentId = paymentId.trim();
        this.paymentMethod = method.trim();
        this.amountPaid = 0.0;
        this.isPaid = false;
    }

    // ==================== Getters ====================

    public String getPaymentId() {
        return paymentId;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public boolean isPaid() {
        return isPaid;
    }

    // ==================== Business Methods (Overloaded) ====================

    /**
     * Processes a cash payment and returns the calculated change.
     *
     * @param due  Total amount due
     * @param cash Cash amount tendered by customer
     * @return Change due back to the customer
     * @throws InsufficientPaymentException if cash tendered is less than amount due
     */
    public double processPayment(double due, double cash) throws InsufficientPaymentException {
        if (due < 0) {
            throw new IllegalArgumentException("Amount due cannot be negative.");
        }
        if (cash + 1e-6 < due) {
            throw new InsufficientPaymentException(
                String.format("Insufficient cash! Amount due: RM %.2f, Cash given: RM %.2f", due, cash)
            );
        }
        this.paymentMethod = "Cash";
        this.amountPaid = Math.round(cash * 100.0) / 100.0;
        this.isPaid = true;
        double change = cash - due;
        return Math.max(0.0, Math.round(change * 100.0) / 100.0);
    }

    /**
     * Processes an E-Wallet payment using an account/phone identifier.
     *
     * @param due       Total amount due
     * @param eWalletId Customer E-Wallet ID or registered handle (minimum 4 characters)
     * @return true if E-Wallet validation and payment succeed; false otherwise
     */
    public boolean processPayment(double due, String eWalletId) {
        if (due < 0 || eWalletId == null) {
            return false;
        }
        String trimmedId = eWalletId.trim();
        if (trimmedId.length() < 4 || trimmedId.contains(" ")) {
            return false;
        }
        this.paymentMethod = "E-Wallet";
        this.amountPaid = Math.round(due * 100.0) / 100.0;
        this.isPaid = true;
        return true;
    }

    /**
     * Processes a credit/debit card payment using card number and PIN validation.
     *
     * @param due    Total amount due
     * @param cardNo Card number (12 to 19 digits, spaces/dashes allowed)
     * @param pin    Security PIN (4 to 6 digits)
     * @return true if card credentials are valid and payment succeeds; false otherwise
     */
    public boolean processPayment(double due, String cardNo, String pin) {
        if (due < 0 || cardNo == null || pin == null) {
            return false;
        }
        String digitsOnly = cardNo.replaceAll("[\\s-]+", "");
        String cleanPin = pin.trim();
        if (!digitsOnly.matches("\\d{12,19}") || !cleanPin.matches("\\d{4,6}")) {
            return false;
        }
        this.paymentMethod = "Card";
        this.amountPaid = Math.round(due * 100.0) / 100.0;
        this.isPaid = true;
        return true;
    }

    // ==================== toString ====================

    @Override
    public String toString() {
        return String.format(
            "Payment[%s] | Method: %s | Paid: RM %.2f | Status: %s",
            paymentId, paymentMethod, amountPaid, isPaid ? "Completed" : "Unpaid"
        );
    }
}
