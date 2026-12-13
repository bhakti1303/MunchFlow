package exception;

// Thrown when an item quantity is outside the allowed range.
// It is a checked exception (extends Exception), so the compiler forces the
// calling code to handle it with try/catch or to declare it with throws.
public class InvalidQuantityException extends Exception {

    public InvalidQuantityException(String message) {
        super(message);
    }
}
