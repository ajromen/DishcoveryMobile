package rs.ac.uns.ftn.dishcovery.data.model;

import org.junit.Test;

import java.util.List;
import java.util.stream.Collectors;
import rs.ac.uns.ftn.dishcovery.data.SampleRecipes;

import static org.junit.Assert.*;

public class RecipeFiltersTest {
    private final RecipeFilters filters = new RecipeFilters();

    private List<String> results(String query) {
        return SampleRecipes.ALL.stream()
                .filter(r -> r.matchesTitle(query) && filters.matches(r))
                .map(r -> r.title).collect(Collectors.toList());
    }

    @Test public void combinedBreakfastExample() {
        filters.dishes.add("Sandwich");
        filters.diets.add("Fasting");
        filters.meals.add("Breakfast");
        filters.maximum = "29";
        assertEquals(2, results("").size());
        filters.excludedAllergens.add("Peanuts");
        assertEquals(List.of("Tomato sandwich"), results("TOM"));
        assertTrue(results("banana").isEmpty());
        filters.meals.clear();
        filters.meals.add("Dinner");
        assertTrue(results("").isEmpty());
    }

    @Test public void mixedUnitsIncludeEndpoints() {
        filters.minimum = "10";
        filters.maximum = "2";
        filters.maximumHours = true;
        assertEquals(SampleRecipes.ALL.size(), results("").size());
        filters.minimum = "1";
        filters.minimumHours = true;
        assertEquals(List.of("Slow roasted vegetables"), results(""));
        filters.maximumHours = false;
        assertFalse(filters.validRange());
    }

    @Test public void excludesAnySelectedAllergen() {
        filters.excludedAllergens.addAll(List.of("Milk", "Celery"));
        assertEquals(List.of("Tomato sandwich", "Tomato pasta"), results("tomato"));
        assertTrue(results("mushroom").isEmpty());
    }

    @Test public void availableMustCoverAllIngredients() {
        filters.available.add("Pasta");
        assertTrue(results("").isEmpty());
        filters.available.addAll(List.of("Tomato", "Banana"));
        assertEquals(List.of("Tomato pasta"), results(""));
    }

    @Test public void alternativesWithinGroupAndIntersectionAcrossGroups() {
        filters.methods.addAll(List.of("Frying", "Baking"));
        assertEquals(3, results("").size());
        filters.diets.add("Vegan");
        assertEquals(List.of("Slow roasted vegetables"), results(""));
        filters.dishes.add("Soup");
        assertTrue(results("").isEmpty());
    }
}
