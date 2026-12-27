package rs.ac.uns.ftn.dishcovery.data.model;

import org.junit.Test;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RecipeSummaryTest {
    private final RecipeSummary recipe = rs.ac.uns.ftn.dishcovery.data.SampleRecipes.ALL.get(2);

    @Test public void matchesPartialTitleIgnoringCaseAndSurroundingSpaces() {
        assertTrue(recipe.matchesTitle("  ATO Pa "));
    }

    @Test public void blankMatchesAnyTitle() {
        assertTrue(recipe.matchesTitle("   "));
        assertTrue(recipe.matchesTitle(""));
    }

    @Test public void doesNotSearchOtherFields() {
        assertFalse(recipe.matchesTitle("Ana"));
        assertFalse(recipe.matchesTitle("Lunch"));
    }
}
