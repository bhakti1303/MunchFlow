package util;

import exception.InvalidEmailException;
import exception.InvalidQuantityException;
import exception.WeakPasswordException;

// All input checks are in one place. Each method throws our own exception
// when the input is wrong, and the caller (Main) shows a friendly message.
public class ValidationUtil {

    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MIN_QUANTITY = 1;
    public static final int MAX_QUANTITY = 20;

    public static void validateEmail(String email) throws InvalidEmailException {
        if (email == null || email.isEmpty()) {
            throw new InvalidEmailException("Invalid email: it cannot be empty");
        }
        if (email.contains(" ")) {
            throw new InvalidEmailException("Invalid email: it cannot contain spaces");
        }

        int at = email.indexOf('@');
        if (at == -1) {
            throw new InvalidEmailException("Invalid email: it must contain @");
        }
        if (at != email.lastIndexOf('@')) {
            throw new InvalidEmailException("Invalid email: it must contain only one @");
        }
        if (at == 0) {
            throw new InvalidEmailException("Invalid email: there must be some text before @");
        }

        // after the @ we need something like  example.com
        int dot = email.indexOf('.', at);
        if (dot == -1 || dot == at + 1 || email.endsWith(".")) {
            throw new InvalidEmailException("Invalid email: the part after @ must look like example.com");
        }
    }

    public static void validatePassword(String password) throws WeakPasswordException {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new WeakPasswordException("Weak password: it must have at least "
                    + MIN_PASSWORD_LENGTH + " characters");
        }
    }

    // quantity = how many the user wants to add now,
    // alreadyInCart = how many of the same item are already in the cart
    public static void validateQuantity(int quantity, int alreadyInCart) throws InvalidQuantityException {
        if (quantity < MIN_QUANTITY) {
            throw new InvalidQuantityException("Invalid quantity: it must be at least " + MIN_QUANTITY);
        }
        if (quantity > MAX_QUANTITY) {
            throw new InvalidQuantityException("Invalid quantity: you can order at most "
                    + MAX_QUANTITY + " of one item");
        }
        if (alreadyInCart + quantity > MAX_QUANTITY) {
            throw new InvalidQuantityException("Invalid quantity: you already have " + alreadyInCart
                    + " in your cart and the limit is " + MAX_QUANTITY + " per item");
        }
    }
}
