package model;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class Cart {

    private int restaurantId = -1;

    // key = food id, value = the cart item.
    // A map lets us find an item directly by its id (no loop needed).
    // LinkedHashMap keeps the items in the order they were added.
    private final Map<Integer, CartItem> items = new LinkedHashMap<>();

    public int getRestaurantId() { return restaurantId; }
    public boolean isEmpty() { return items.isEmpty(); }

    // Read-only view of the items (so other classes cannot change the cart by accident)
    public Collection<CartItem> getItems() {
        return Collections.unmodifiableCollection(items.values());
    }

    public boolean addItem(FoodItem food, int quantity) {
        if (!items.isEmpty() && restaurantId != food.getRestaurantId()) {
            return false;
        }
        restaurantId = food.getRestaurantId();

        CartItem existing = items.get(food.getId());
        if (existing != null) {
            existing.addQuantity(quantity);
        } else {
            items.put(food.getId(), new CartItem(food, quantity));
        }
        return true;
    }

    // Remove one item completely. Returns false if that food is not in the cart.
    public boolean removeItem(int foodId) {
        boolean removed = items.remove(foodId) != null;
        if (items.isEmpty()) {
            restaurantId = -1;   // empty cart: the user may now order from any restaurant
        }
        return removed;
    }

    // How many of this food are already in the cart (0 if none)
    public int getQuantityOf(int foodId) {
        CartItem ci = items.get(foodId);
        return ci == null ? 0 : ci.getQuantity();
    }

    public double getTotal() {
        double total = 0;
        for (CartItem ci : items.values()) total += ci.getSubtotal();
        return total;
    }

    public void clear() {
        items.clear();
        restaurantId = -1;
    }
}
