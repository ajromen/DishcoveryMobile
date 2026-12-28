package rs.ac.uns.ftn.dishcovery.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import rs.ac.uns.ftn.dishcovery.data.SampleRecipes;
import rs.ac.uns.ftn.dishcovery.data.model.RecipeFilters;
import java.util.List;

import rs.ac.uns.ftn.dishcovery.data.model.RecipeSummary;

public class RecipeSearchViewModel extends ViewModel {
    public final List<RecipeSummary> recipes = SampleRecipes.ALL;
    private RecipeFilters filters = new RecipeFilters();
    private String query = "";

    public RecipeFilters getFilters() {
        return filters;
    }

    public void apply(RecipeFilters filters) {
        this.filters = filters;
        search(query);
    }

    private final MutableLiveData<List<RecipeSummary>> results = new MutableLiveData<>(recipes);

    public LiveData<List<RecipeSummary>> getResults() {
        return results;
    }

    public void search(String query) {
        this.query = query;
        results.setValue(find(filters));
    }

    public List<RecipeSummary> find(RecipeFilters filters) {
        List<RecipeSummary> matches = new ArrayList<>();
        for (RecipeSummary recipe : recipes) {
            if (recipe.matchesTitle(query) && filters.matches(recipe)) {
                matches.add(recipe);
            }
        }
        return matches;
    }
}
