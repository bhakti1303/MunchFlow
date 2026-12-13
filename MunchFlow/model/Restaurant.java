package model;

import java.util.Comparator;

public class Restaurant implements Comparable<Restaurant> {

    private int id;
    private String name;
    private String cuisine;
    private double rating;
    private String deliveryTime;
    private String emoji;

    public Restaurant(int id, String name, String cuisine,
                      double rating, String deliveryTime, String emoji) {
        this.id = id;
        this.name = name;
        this.cuisine = cuisine;
        this.rating = rating;
        this.deliveryTime = deliveryTime;
        this.emoji = emoji;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCuisine() { return cuisine; }
    public double getRating() { return rating; }
    public String getDeliveryTime() { return deliveryTime; }
    public String getEmoji() { return emoji; }

    // ---------- Sorting ----------
    // Natural order (Comparable): alphabetical by name
    @Override
    public int compareTo(Restaurant other) {
        return this.name.compareToIgnoreCase(other.name);
    }

    // Comparators: extra ways to sort that the user can choose
    public static final Comparator<Restaurant> BY_NAME =
        Comparator.comparing(Restaurant::getName, String.CASE_INSENSITIVE_ORDER);

    // Higher rating first; if two ratings are equal, sort those by name
    public static final Comparator<Restaurant> BY_RATING_HIGH_TO_LOW =
        Comparator.comparingDouble(Restaurant::getRating).reversed().thenComparing(BY_NAME);

    @Override
    public String toString() {
        return emoji + " " + name + " (" + cuisine + ") ⭐" + rating + " | " + deliveryTime;
    }
}