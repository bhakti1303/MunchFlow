package service;

import model.FoodItem;
import model.Order;
import model.Restaurant;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

// Reports written with Streams and lambdas.
// Each report takes a list that the DAO classes already loaded from the database,
// so no new SQL is needed. Every method is one short stream pipeline:
// source -> (filter / map / sorted / distinct / limit) -> result.
public class ReportService {

    // Report 1: the best rated restaurants (highest rating first)
    public List<Restaurant> topRatedRestaurants(List<Restaurant> restaurants, int count) {
        return restaurants.stream()
                .sorted(Restaurant.BY_RATING_HIGH_TO_LOW)
                .limit(count)
                .collect(Collectors.toList());
    }

    // Report 2: only vegetarian dishes, cheapest first
    public List<FoodItem> vegetarianDishesByPrice(List<FoodItem> items) {
        return items.stream()
                .filter(item -> item.isVegetarian())      // lambda
                .sorted(FoodItem.BY_PRICE_LOW_TO_HIGH)
                .collect(Collectors.toList());
    }

    // Report 3: every cuisine once (distinct), in alphabetical order
    public List<String> uniqueCuisines(List<Restaurant> restaurants) {
        return restaurants.stream()
                .map(Restaurant::getCuisine)              // method reference
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // Report 4: total money spent on all the given orders
    public double totalSpent(List<Order> orders) {
        return orders.stream()
                .mapToDouble(Order::getTotal)
                .sum();
    }

    // Helper: restaurant id -> restaurant name (used to print which restaurant a dish is from)
    public Map<Integer, String> restaurantNames(List<Restaurant> restaurants) {
        return restaurants.stream()
                .collect(Collectors.toMap(Restaurant::getId, Restaurant::getName));
    }
}
