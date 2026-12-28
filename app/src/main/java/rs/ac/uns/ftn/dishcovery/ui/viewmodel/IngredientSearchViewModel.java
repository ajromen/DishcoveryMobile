package rs.ac.uns.ftn.dishcovery.ui.viewmodel;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.AndroidViewModel;

import com.google.firebase.auth.FirebaseAuth;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import rs.ac.uns.ftn.dishcovery.data.SampleRecipes;
import rs.ac.uns.ftn.dishcovery.data.model.IngredientMatch;

public class IngredientSearchViewModel extends AndroidViewModel {
    private final Set<String> manual = new HashSet<>();
    private final SharedPreferences storage;
    private final String pantryKey;
    private final Set<String> pantry;
    private boolean usingPantry;
    private int maxMissing;

    public final List<String> ingredients = SampleRecipes.getAllIngredients();
    public final int limit = SampleRecipes.ALL.stream()
            .mapToInt(recipe -> recipe.ingredients.size()).max().orElse(0);

    public IngredientSearchViewModel(Application application) {
        super(application);
        storage = application.getSharedPreferences("ingredient_inventory", Context.MODE_PRIVATE);
        String uid = FirebaseAuth.getInstance().getUid();
        pantryKey = uid == null ? "guest" : "user_" + uid;
        pantry = new HashSet<>(storage.getStringSet(pantryKey, Set.of()));
    }

    public void usePantry(boolean enabled) {
        usingPantry = enabled;
    }

    public boolean usingPantry() {
        return usingPantry;
    }

    private Set<String> selected() {
        return usingPantry ? pantry : manual;
    }

    public boolean has(String name) {
        return selected().contains(name);
    }

    public int selectedCount() {
        return selected().size();
    }

    public void select(String ingredient, boolean checked) {
        if (checked) selected().add(ingredient);
        else selected().remove(ingredient);
        if (usingPantry) storage.edit().putStringSet(pantryKey, new HashSet<>(pantry)).apply();
    }

    public void clearManual() {
        manual.clear();
    }

    public int maxMissing() {
        return maxMissing;
    }

    public void changeLimit(int delta) {
        maxMissing = Math.max(0, Math.min(limit, maxMissing + delta));
    }

    public List<IngredientMatch> matches() {
        return IngredientMatch.find(SampleRecipes.ALL, selected(), maxMissing);
    }
}
