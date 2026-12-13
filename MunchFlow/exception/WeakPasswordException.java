package exception;

// Thrown when a password is too short.
// It is a checked exception (extends Exception), so the compiler forces the
// calling code to handle it with try/catch or to declare it with throws.
public class WeakPasswordException extends Exception {

    public WeakPasswordException(String message) {
        super(message);
    }
}
