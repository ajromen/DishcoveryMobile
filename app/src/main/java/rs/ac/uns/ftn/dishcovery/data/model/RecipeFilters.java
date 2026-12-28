package rs.ac.uns.ftn.dishcovery.data.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class RecipeFilters {
    public final Set<String> dishes = new HashSet<>();
    public final Set<String> diets = new HashSet<>();
    public final Set<String> meals = new HashSet<>();
    public final Set<String> methods = new HashSet<>();
    public final Set<String> excludedAllergens = new HashSet<>();
    public final Set<String> available = new HashSet<>();
    public String minimum = "", maximum = "";
    public boolean minimumHours, maximumHours;

    private static long minutes(String input, boolean hours, long fallback) {
        return input.isEmpty() ? fallback : Long.parseLong(input) * (hours ? 60 : 1);
    }

    private long minMinutes() {
        return minutes(minimum, minimumHours, 0);
    }

    private long maxMinutes() {
        return minutes(maximum, maximumHours, Long.MAX_VALUE);
    }

    public boolean validRange() {
        return minMinutes() <= maxMinutes();
    }

    public int count() {
        return dishes.size() + diets.size() + meals.size() + methods.size()
                + excludedAllergens.size() + available.size()
                + (minimum.isEmpty() && maximum.isEmpty() ? 0 : 1);
    }

    private static boolean matchesAny(Set<String> selected, List<String> values) {
        return selected.isEmpty() || !Collections.disjoint(selected, values);
    }

    public boolean matches(RecipeSummary recipe) {
        return (dishes.isEmpty() || dishes.contains(recipe.dish))
                && (meals.isEmpty() || meals.contains(recipe.meal))
                && matchesAny(diets, recipe.diets)
                && matchesAny(methods, recipe.methods)
                && Collections.disjoint(excludedAllergens, recipe.allergens)
                && (available.isEmpty() || available.containsAll(recipe.ingredients))
                && recipe.minutes >= minMinutes() && recipe.minutes <= maxMinutes();
    }
}
