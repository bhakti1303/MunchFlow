import dao.FoodItemDAO;
import dao.OrderDAO;
import dao.RestaurantDAO;
import dao.UserDAO;
import exception.InvalidEmailException;
import exception.InvalidQuantityException;
import exception.WeakPasswordException;
import model.Cart;
import model.CartItem;
import model.FoodItem;
import model.Order;
import model.Restaurant;
import model.User;
import service.ReportService;
import thread.OrderProcessor;
import util.InputUtil;
import util.ReceiptWriter;
import util.ValidationUtil;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {

    private static final UserDAO userDAO = new UserDAO();
    private static final RestaurantDAO restaurantDAO = new RestaurantDAO();
    private static final FoodItemDAO foodDAO = new FoodItemDAO();
    private static final OrderDAO orderDAO = new OrderDAO();
    private static final ReportService reportService = new ReportService();

    private static final ExecutorService executor = Executors.newFixedThreadPool(5);

    public static void main(String[] args) {

        System.out.println("=================================");
        System.out.println("   Welcome to MunchFlow");
        System.out.println("=================================");

        while (true) {
            System.out.println("\n1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");

            int choice = InputUtil.readInt("Choice: ");

            switch (choice) {
                case 1 -> register();
                case 2 -> login();
                case 3 -> {
                    System.out.println("Goodbye! See you soon.");
                    executor.shutdown();
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    // ---------- REGISTER ----------
    private static void register() {
        System.out.println("\n--- Register ---");
        String name = InputUtil.readString("Name: ");
        String email = InputUtil.readString("Email: ");
        String password = InputUtil.readString("Password: ");

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            System.out.println("No field can be empty!");
            return;
        }

        try {
            ValidationUtil.validateEmail(email);
            ValidationUtil.validatePassword(password);

            if (userDAO.register(name, email, password, "CUSTOMER")) {
                System.out.println("Registration successful! Please login now.");
            } else {
                System.out.println("Registration failed.");
            }
        } catch (InvalidEmailException | WeakPasswordException e) {
            // multi-catch: both exceptions are handled the same way
            System.out.println("Registration failed. " + e.getMessage());
        } finally {
            System.out.println("(Registration attempt finished)");
        }
    }

    // ---------- LOGIN ----------
    private static void login() {
        System.out.println("\n--- Login ---");
        String email = InputUtil.readString("Email: ");
        String password = InputUtil.readString("Password: ");

        User user = userDAO.login(email, password);

        if (user == null) {
            System.out.println("Incorrect email or password!");
            return;
        }

        System.out.println("\nWelcome, " + user.getName() + "!");
        customerMenu(user);
    }

    // ---------- CUSTOMER MENU ----------
    private static void customerMenu(User user) {
        Cart cart = new Cart();

        while (true) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. View restaurants");
            System.out.println("2. View a restaurant's menu");
            System.out.println("3. Add item to cart");
            System.out.println("4. View cart");
            System.out.println("5. Remove item from cart");
            System.out.println("6. Place order");
            System.out.println("7. My orders");
            System.out.println("8. Reports");
            System.out.println("9. Save receipt of an order");
            System.out.println("10. Logout");

            int choice = InputUtil.readInt("Choice: ");

            switch (choice) {
                case 1 -> viewRestaurants();
                case 2 -> showMenu();
                case 3 -> addToCart(cart);
                case 4 -> viewCart(cart);
                case 5 -> removeFromCart(cart);
                case 6 -> placeOrder(user, cart);
                case 7 -> myOrders(user);
                case 8 -> reportsMenu(user);
                case 9 -> saveOrderReceipt(user);
                case 10 -> {
                    System.out.println("Logged out.");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    private static void showRestaurants() {
        System.out.println("\n===== RESTAURANTS =====");
        List<Restaurant> list = restaurantDAO.getAllRestaurants();
        for (Restaurant r : list) {
            System.out.println(r.getId() + ". " + r);
        }
    }

    // Menu option 1: list restaurants, the user can choose how to sort them
    private static void viewRestaurants() {
        List<Restaurant> list = restaurantDAO.getAllRestaurants();
        sortRestaurants(list);

        System.out.println("\n===== RESTAURANTS =====");
        for (Restaurant r : list) {
            System.out.println(r.getId() + ". " + r);
        }
    }

    // ---------- SORTING ----------
    private static void sortRestaurants(List<Restaurant> list) {
        System.out.println("\nSort restaurants by:");
        System.out.println("1. Default order");
        System.out.println("2. Rating (highest first)");
        System.out.println("3. Name (A to Z)");

        int choice = InputUtil.readInt("Choice: ");
        switch (choice) {
            case 1 -> { }   // keep database order
            case 2 -> Collections.sort(list, Restaurant.BY_RATING_HIGH_TO_LOW);
            case 3 -> Collections.sort(list, Restaurant.BY_NAME);
            default -> System.out.println("Invalid choice, showing default order.");
        }
    }

    private static void sortMenu(List<FoodItem> menu) {
        System.out.println("\nSort menu by:");
        System.out.println("1. Default order");
        System.out.println("2. Price (low to high)");
        System.out.println("3. Price (high to low)");

        int choice = InputUtil.readInt("Choice: ");
        switch (choice) {
            case 1 -> { }   // keep database order
            case 2 -> Collections.sort(menu, FoodItem.BY_PRICE_LOW_TO_HIGH);
            case 3 -> Collections.sort(menu, FoodItem.BY_PRICE_HIGH_TO_LOW);
            default -> System.out.println("Invalid choice, showing default order.");
        }
    }

    private static void showMenu() {
        showRestaurants();
        int id = InputUtil.readInt("\nEnter restaurant ID: ");

        List<FoodItem> menu = foodDAO.getMenuByRestaurant(id);
        if (menu.isEmpty()) {
            System.out.println("No menu found for this ID.");
            return;
        }

        sortMenu(menu);

        System.out.println("\n===== MENU =====");
        for (FoodItem f : menu) {
            System.out.println(f);
        }
    }

    // ---------- CART ----------
    private static void addToCart(Cart cart) {
        showRestaurants();
        int rid = InputUtil.readInt("\nEnter restaurant ID: ");

        List<FoodItem> menu = foodDAO.getMenuByRestaurant(rid);
        if (menu.isEmpty()) {
            System.out.println("No menu found for this ID.");
            return;
        }

        System.out.println("\n===== MENU =====");
        for (FoodItem f : menu) {
            System.out.println(f);
        }

        int foodId = InputUtil.readInt("\nEnter food ID to add: ");
        FoodItem food = foodDAO.getFoodById(foodId);

        if (food == null || food.getRestaurantId() != rid) {
            System.out.println("Invalid food ID for this restaurant.");
            return;
        }

        int qty = InputUtil.readInt("Quantity: ");
        try {
            ValidationUtil.validateQuantity(qty, cart.getQuantityOf(foodId));
        } catch (InvalidQuantityException e) {
            System.out.println(e.getMessage());
            return;
        }

        if (cart.addItem(food, qty)) {
            System.out.println(food.getName() + " x" + qty + " added to cart.");
        } else {
            System.out.println("Your cart has items from another restaurant.");
            String ans = InputUtil.readString("Clear cart and add this item? (y/n): ");
            if (ans.equalsIgnoreCase("y")) {
                cart.clear();
                cart.addItem(food, qty);
                System.out.println("Cart cleared. " + food.getName() + " x" + qty + " added.");
            }
        }
    }

    private static void viewCart(Cart cart) {
        if (cart.isEmpty()) {
            System.out.println("\nYour cart is empty.");
            return;
        }
        System.out.println("\n===== YOUR CART =====");
        for (CartItem ci : cart.getItems()) {
            System.out.println(ci);
        }
        System.out.println("---------------------");
        System.out.println("TOTAL: Rs." + cart.getTotal());
    }

    private static void removeFromCart(Cart cart) {
        if (cart.isEmpty()) {
            System.out.println("\nYour cart is empty. Nothing to remove.");
            return;
        }

        System.out.println("\n===== REMOVE ITEM =====");
        for (CartItem ci : cart.getItems()) {
            System.out.println("ID " + ci.getFood().getId() + ": " + ci);
        }

        int foodId = InputUtil.readInt("Enter food ID to remove: ");
        if (cart.removeItem(foodId)) {
            System.out.println("Item removed from cart.");
            if (cart.isEmpty()) {
                System.out.println("Your cart is now empty.");
            } else {
                viewCart(cart);
            }
        } else {
            System.out.println("That item is not in your cart.");
        }
    }

    // ---------- ORDER ----------
    private static void placeOrder(User user, Cart cart) {
        if (cart.isEmpty()) {
            System.out.println("\nYour cart is empty. Add items first.");
            return;
        }

        viewCart(cart);
        String ans = InputUtil.readString("\nConfirm order? (y/n): ");
        if (!ans.equalsIgnoreCase("y")) {
            System.out.println("Order cancelled.");
            return;
        }

        int orderId = orderDAO.placeOrder(user.getId(), cart);
        if (orderId > 0) {
            System.out.println("\nOrder placed successfully! Your order ID is #" + orderId);

            // Save the receipt before the cart is cleared (we still need its items)
            String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            saveReceipt(orderId, user, cart.getRestaurantId(), cart.getItems(), cart.getTotal(), "PLACED", now);

            cart.clear();
            // Background thread: status badalna + delivery partner assign karna
            executor.submit(new OrderProcessor(orderId));
        } else {
            System.out.println("Could not place the order. Please try again.");
        }
    }

    private static void myOrders(User user) {
        List<Order> orders = orderDAO.getOrdersByUser(user.getId());
        if (orders.isEmpty()) {
            System.out.println("\nYou have no orders yet.");
            return;
        }
        System.out.println("\n===== MY ORDERS =====");
        for (Order o : orders) {
            System.out.println(o);
        }
    }

    // ---------- RECEIPTS ----------
    // Menu option 9: pick one of your old orders and save its receipt
    private static void saveOrderReceipt(User user) {
        List<Order> orders = orderDAO.getOrdersByUser(user.getId());
        if (orders.isEmpty()) {
            System.out.println("\nYou have no orders yet.");
            return;
        }

        System.out.println("\n===== MY ORDERS =====");
        for (Order o : orders) {
            System.out.println(o);
        }

        int orderId = InputUtil.readInt("\nEnter order ID to save its receipt: ");

        // only orders of this user are in the list, so nobody can print another user's receipt
        Order chosen = null;
        for (Order o : orders) {
            if (o.getId() == orderId) {
                chosen = o;
            }
        }
        if (chosen == null) {
            System.out.println("Invalid order ID.");
            return;
        }

        List<CartItem> items = orderDAO.getItemsByOrder(orderId);
        if (items.isEmpty()) {
            System.out.println("No items found for this order.");
            return;
        }

        int restaurantId = items.get(0).getFood().getRestaurantId();
        saveReceipt(chosen.getId(), user, restaurantId, items,
                    chosen.getTotal(), chosen.getStatus(), chosen.getDate());
    }

    // Builds and saves a receipt file; shows a friendly message if the file cannot be written
    private static void saveReceipt(int orderId, User user, int restaurantId,
                                    Collection<CartItem> items, double total,
                                    String status, String date) {
        Map<Integer, String> names = reportService.restaurantNames(restaurantDAO.getAllRestaurants());
        String restaurantName = names.getOrDefault(restaurantId, "Unknown restaurant");

        try {
            String path = ReceiptWriter.saveReceipt(orderId, user.getName(), restaurantName,
                                                    items, total, status, date);
            System.out.println("Receipt saved: " + path);
        } catch (IOException e) {
            System.out.println("Sorry, the receipt could not be saved (" + e.getMessage() + ").");
        }
    }

    // ---------- REPORTS ----------
    private static void reportsMenu(User user) {
        while (true) {
            System.out.println("\n--- Reports ---");
            System.out.println("1. Top 3 rated restaurants");
            System.out.println("2. Vegetarian dishes (cheapest first)");
            System.out.println("3. All cuisines available");
            System.out.println("4. My total spending");
            System.out.println("5. Back");

            int choice = InputUtil.readInt("Choice: ");

            switch (choice) {
                case 1 -> topRestaurantsReport();
                case 2 -> vegetarianReport();
                case 3 -> cuisinesReport();
                case 4 -> spendingReport(user);
                case 5 -> { return; }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    private static void topRestaurantsReport() {
        List<Restaurant> restaurants = restaurantDAO.getAllRestaurants();
        System.out.println("\n===== TOP 3 RATED RESTAURANTS =====");
        reportService.topRatedRestaurants(restaurants, 3)
                .forEach(r -> System.out.println(r.getName() + " - rating " + r.getRating()));
    }

    private static void vegetarianReport() {
        Map<Integer, String> names = reportService.restaurantNames(restaurantDAO.getAllRestaurants());
        List<FoodItem> dishes = reportService.vegetarianDishesByPrice(foodDAO.getAllFoodItems());

        System.out.println("\n===== VEGETARIAN DISHES (CHEAPEST FIRST) =====");
        dishes.forEach(f -> System.out.println(
                f.getName() + " - Rs." + f.getPrice() + "  (" + names.get(f.getRestaurantId()) + ")"));
    }

    private static void cuisinesReport() {
        System.out.println("\n===== CUISINES AVAILABLE =====");
        reportService.uniqueCuisines(restaurantDAO.getAllRestaurants())
                .forEach(System.out::println);
    }

    private static void spendingReport(User user) {
        List<Order> orders = orderDAO.getOrdersByUser(user.getId());
        double total = reportService.totalSpent(orders);
        System.out.println("\n===== MY TOTAL SPENDING =====");
        System.out.println("Orders placed: " + orders.size());
        System.out.println("Total spent: Rs." + String.format("%.2f", total));
    }
}
