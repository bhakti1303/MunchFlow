package exception;

// Thrown when an email address is not in a valid format.
// It is a checked exception (extends Exception), so the compiler forces the
// calling code to handle it with try/catch or to declare it with throws.
public class InvalidEmailException extends Exception {

    public InvalidEmailException(String message) {
        super(message);
    }
}
