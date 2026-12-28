package rs.ac.uns.ftn.dishcovery.data.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class IngredientMatch {
    public final RecipeSummary recipe;
    public final List<String> missing;

    private IngredientMatch(RecipeSummary recipe, Set<String> missing) {
        this.recipe = recipe;
        this.missing = List.copyOf(missing);
    }

    public static List<IngredientMatch> find(List<RecipeSummary> recipes, Set<String> available,
                                             int maxMissing) {
        List<IngredientMatch> matches = new ArrayList<>();
        for (RecipeSummary recipe : recipes) {
            // Count each ingredient once, in recipe order.
            Set<String> missing = new LinkedHashSet<>(recipe.ingredients);
            missing.removeAll(available);
            if (missing.size() <= maxMissing) {
                matches.add(new IngredientMatch(recipe, missing));
            }
        }
        matches.sort(Comparator.comparingInt(match -> match.missing.size()));
        return matches;
    }
}
