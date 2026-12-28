package rs.ac.uns.ftn.dishcovery.ui.fragment.search;

import android.os.Bundle;
import android.content.Context;
import java.util.Set;
import com.google.android.material.chip.Chip;
import rs.ac.uns.ftn.dishcovery.data.model.RecipeFilters;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.appbar.MaterialToolbar;

import rs.ac.uns.ftn.dishcovery.R;
import rs.ac.uns.ftn.dishcovery.data.model.RecipeSummary;
import rs.ac.uns.ftn.dishcovery.databinding.FragmentRecipeSearchBinding;
import rs.ac.uns.ftn.dishcovery.databinding.ItemRecipeSummaryBinding;
import rs.ac.uns.ftn.dishcovery.ui.viewmodel.RecipeSearchViewModel;

public class RecipeSearchFragment extends Fragment {
    public RecipeSearchFragment() {
        super(R.layout.fragment_recipe_search);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        FragmentRecipeSearchBinding binding = FragmentRecipeSearchBinding.bind(view);
        MaterialToolbar toolbar = view.findViewById(R.id.backToolbar);
        toolbar.setTitleTextAppearance(requireContext(), R.style.TextAppearance_Dishcovery_Headline);
        toolbar.setTitle(R.string.search_recipes);
        toolbar.setNavigationOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        RecipeSearchViewModel model = new ViewModelProvider(this).get(RecipeSearchViewModel.class);
        binding.reset.setOnClickListener(v -> model.apply(new RecipeFilters()));
        binding.ingredientSearchButton.setOnClickListener(v -> {
            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_recipeSearchFragment_to_ingredientSearchFragment);
        });
        binding.filters.setOnClickListener(v -> {
            binding.getRoot().requestFocus();
            view.getWindowInsetsController()
                    .hide(android.view.WindowInsets.Type.ime());
            new RecipeFiltersDialog().show(getChildFragmentManager(), "filters");
        });
        ArrayAdapter<RecipeSummary> adapter = new ArrayAdapter<RecipeSummary>(requireContext(), 0) {
            @Override
            @NonNull
            public View getView(int position, View recycled, @NonNull ViewGroup parent) {
                ItemRecipeSummaryBinding row = recycled == null
                        ? ItemRecipeSummaryBinding.inflate(LayoutInflater.from(getContext()), parent, false)
                        : ItemRecipeSummaryBinding.bind(recycled);
                RecipeSummary recipe = getItem(position);
                bindRecipe(row, recipe);
                return row.getRoot();
            }
        };
        binding.results.setEmptyView(binding.empty);
        binding.results.setAdapter(adapter);
        model.getResults().observe(getViewLifecycleOwner(), matches -> {
            int count = model.getFilters().count();
            binding.filters.setText(count == 0 ? getString(R.string.filters)
                    : getString(R.string.filters_count, count));
            binding.count.setText(resultCount(requireContext(), matches.size()));
            binding.reset.setVisibility(count == 0 ? View.GONE : View.VISIBLE);
            binding.activeBar.setVisibility(count == 0 ? View.GONE : View.VISIBLE);
            binding.active.removeAllViews();
            RecipeFilters filters = model.getFilters();
            for (Set<String> group : java.util.List.of(filters.dishes, filters.diets,
                    filters.meals, filters.methods, filters.excludedAllergens, filters.available)) {
                for (String value : new java.util.TreeSet<>(group)) {
                    String label = value;
                    if (group == filters.excludedAllergens) label = getString(R.string.without_value, value);
                    if (group == filters.available) label = getString(R.string.available_value, value);
                    addChip(binding, label, () -> {
                        group.remove(value);
                        model.apply(filters);
                    });
                }
            }
            if (!filters.minimum.isEmpty() || !filters.maximum.isEmpty()) {
                addChip(binding, timeLabel(requireContext(), filters), () -> {
                    filters.minimum = filters.maximum = "";
                    model.apply(filters);
                });
            }
            adapter.setNotifyOnChange(false);
            adapter.clear();
            adapter.addAll(matches);
            adapter.notifyDataSetChanged();
        });
        binding.query.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable text) {
                model.search(text.toString());
            }
        });
    }

    private void addChip(FragmentRecipeSearchBinding binding, String label, Runnable remove) {
        Chip chip = (Chip) getLayoutInflater().inflate(R.layout.filter_chip, binding.active, false);
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) chip.getLayoutParams();
        params.setMarginEnd(Math.round(8 * getResources().getDisplayMetrics().density));
        chip.setText(label);
        chip.setCheckable(false);
        chip.setChipBackgroundColorResource(R.color.tag_primary_background);
        chip.setCloseIconVisible(true);
        chip.setOnCloseIconClickListener(v -> remove.run());
        binding.active.addView(chip);
    }

    static void bindRecipe(ItemRecipeSummaryBinding row, RecipeSummary recipe) {
        Context context = row.getRoot().getContext();
        row.title.setText(recipe.title);
        row.author.setText(context.getString(R.string.recipe_author, recipe.author));
        row.meal.setText(String.join("  ·  ", recipe.meal, recipe.dish));
        row.rating.setText(context.getString(R.string.rating_value, recipe.rating));
        row.categories.setText(String.join(" · ",
                String.join(", ", recipe.diets), String.join(", ", recipe.methods)));
        row.stats.setText(context.getString(R.string.duration_servings, recipe.minutes, recipe.servings));
        row.allergens.setText(context.getString(R.string.recipe_allergens, recipe.allergens.isEmpty()
                ? context.getString(R.string.filter_none) : String.join(", ", recipe.allergens)));
    }

    static String resultCount(Context context, int count) {
        return count == 1 ? context.getString(R.string.search_single)
                : context.getString(R.string.search_count, count);
    }

    static String timeLabel(Context context, RecipeFilters filters) {
        String[] units = context.getResources().getStringArray(R.array.time_units);
        String min = filters.minimum + " " + units[filters.minimumHours ? 1 : 0];
        String max = filters.maximum + " " + units[filters.maximumHours ? 1 : 0];
        if (filters.minimum.isEmpty() && filters.maximum.isEmpty()) return context.getString(R.string.any_choice);
        if (filters.minimum.isEmpty()) return context.getString(R.string.time_maximum, max);
        if (filters.maximum.isEmpty()) return context.getString(R.string.time_minimum, min);
        return context.getString(R.string.time_range, min, max);
    }
}
