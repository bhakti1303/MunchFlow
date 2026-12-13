package util;

import model.CartItem;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Locale;

// Creates a text receipt for an order and saves it in the "receipts" folder.
public class ReceiptWriter {

    private static final String FOLDER = "receipts";

    // Builds the receipt text with a StringBuilder (no file is touched here)
    public static String buildReceipt(int orderId, String customerName, String restaurantName,
                                      Collection<CartItem> items, double total,
                                      String status, String date) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================").append(System.lineSeparator());
        sb.append("            MUNCHFLOW RECEIPT").append(System.lineSeparator());
        sb.append("========================================").append(System.lineSeparator());
        sb.append("Order ID   : #").append(orderId).append(System.lineSeparator());
        sb.append("Customer   : ").append(customerName).append(System.lineSeparator());
        sb.append("Restaurant : ").append(restaurantName).append(System.lineSeparator());
        sb.append("Date       : ").append(date).append(System.lineSeparator());
        sb.append("Status     : ").append(status).append(System.lineSeparator());
        sb.append("----------------------------------------").append(System.lineSeparator());

        for (CartItem ci : items) {
            // name (left aligned), quantity, price of this line
            sb.append(String.format(Locale.US, "%-22s x%-3d Rs.%9.2f%n",
                    ci.getFood().getName(), ci.getQuantity(), ci.getSubtotal()));
        }

        sb.append("----------------------------------------").append(System.lineSeparator());
        sb.append(String.format(Locale.US, "%-27s Rs.%9.2f%n", "TOTAL", total));
        sb.append("========================================").append(System.lineSeparator());
        sb.append("Thank you for ordering with MunchFlow!").append(System.lineSeparator());
        return sb.toString();
    }

    // Writes the receipt to receipts/receipt_order_<id>.txt and returns the file path.
    // try-with-resources closes the writer automatically, even if writing fails.
    public static String saveReceipt(int orderId, String customerName, String restaurantName,
                                     Collection<CartItem> items, double total,
                                     String status, String date) throws IOException {
        File folder = new File(FOLDER);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("could not create the '" + FOLDER + "' folder");
        }

        File file = new File(folder, "receipt_order_" + orderId + ".txt");
        String text = buildReceipt(orderId, customerName, restaurantName, items, total, status, date);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
            writer.write(text);
        }
        return file.getPath();
    }
}
