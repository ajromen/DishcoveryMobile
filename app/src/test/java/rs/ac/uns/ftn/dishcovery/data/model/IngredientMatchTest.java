package rs.ac.uns.ftn.dishcovery.data.model;

import org.junit.Test;
import java.util.List;
import java.util.Set;
import static org.junit.Assert.*;

public class IngredientMatchTest {
    private RecipeSummary recipe(String... ingredients) {
        return new RecipeSummary("Test", "Ana", "Soup", "Lunch", List.of(),
                List.of(), List.of(), List.of(ingredients), 20, 2, 4.5);
    }

    private final RecipeSummary soup = recipe("Tomato", "Celery", "Onion");
    private final RecipeSummary pasta = recipe("Tomato", "Pasta");
    private final List<RecipeSummary> recipes = List.of(soup, pasta);

    @Test public void zeroAllowsOnlyReadyRecipes() {
        List<IngredientMatch> results = IngredientMatch.find(recipes, Set.of("Tomato", "Pasta", "Milk"), 0);
        assertEquals(1, results.size());
        assertSame(pasta, results.get(0).recipe);
        assertTrue(results.get(0).missing.isEmpty());
    }

    @Test public void includesBoundaryAndSortsByNumberMissing() {
        List<IngredientMatch> results = IngredientMatch.find(recipes, Set.of("Tomato"), 2);
        assertEquals(List.of("Pasta"), results.get(0).missing);
        assertEquals(List.of("Celery", "Onion"), results.get(1).missing);
        assertEquals(1, IngredientMatch.find(recipes, Set.of("Tomato"), 1).size());
    }

    @Test public void emptyInventoryStillRespectsLimit() {
        assertTrue(IngredientMatch.find(recipes, Set.of(), 0).isEmpty());
        assertEquals(1, IngredientMatch.find(recipes, Set.of(), 2).size());
    }

    @Test public void repeatedIngredientsCountOnce() {
        RecipeSummary repeated = recipe("Milk", "Milk");
        assertEquals(List.of("Milk"), IngredientMatch.find(List.of(repeated), Set.of(), 1).get(0).missing);
    }
}
