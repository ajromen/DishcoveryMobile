package rs.ac.uns.ftn.dishcovery.data.model;

import java.util.List;
import java.util.Locale;

public final class RecipeSummary {
    public final String title, author, dish, meal;
    public final List<String> diets, methods, allergens, ingredients;
    public final int minutes, servings;
    public final double rating;

    public RecipeSummary(String title, String author, String dish, String meal,
                         List<String> diets, List<String> methods, List<String> allergens,
                         List<String> ingredients, int minutes, int servings, double rating) {
        this.title = title;
        this.author = author;
        this.dish = dish;
        this.meal = meal;
        this.diets = diets;
        this.methods = methods;
        this.allergens = allergens;
        this.ingredients = ingredients;
        this.minutes = minutes;
        this.servings = servings;
        this.rating = rating;
    }

    public boolean matchesTitle(String query) {
        return title.toLowerCase(Locale.ROOT).contains(query.trim().toLowerCase(Locale.ROOT));
    }
}
