package rs.ac.uns.ftn.dishcovery.ui.fragment.search;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;

import java.util.List;
import java.util.Locale;

import rs.ac.uns.ftn.dishcovery.R;
import rs.ac.uns.ftn.dishcovery.data.model.IngredientMatch;
import rs.ac.uns.ftn.dishcovery.databinding.FragmentIngredientSearchBinding;
import rs.ac.uns.ftn.dishcovery.databinding.ItemRecipeSummaryBinding;
import rs.ac.uns.ftn.dishcovery.ui.viewmodel.IngredientSearchViewModel;

public class IngredientSearchFragment extends Fragment {
    private IngredientSearchViewModel model;
    private FragmentIngredientSearchBinding binding;

    public IngredientSearchFragment() {
        super(R.layout.fragment_ingredient_search);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentIngredientSearchBinding.bind(view);
        model = new ViewModelProvider(this).get(IngredientSearchViewModel.class);
        MaterialToolbar toolbar = view.findViewById(R.id.backToolbar);
        toolbar.setNavigationOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        binding.selectionModeGroup.check(model.usingPantry() ? R.id.pantryButton : R.id.manualButton);
        binding.selectionModeGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            model.usePantry(checkedId == R.id.pantryButton);
            binding.ingredientSearchInput.clearFocus();
            view.getWindowInsetsController().hide(WindowInsets.Type.ime());
            showIngredients();
        });
        binding.clearSelection.setOnClickListener(v -> {
            model.clearManual();
            binding.ingredientSearchInput.setText("");
            showIngredients();
        });
        binding.decrease.setOnClickListener(v -> changeLimit(-1));
        binding.increase.setOnClickListener(v -> changeLimit(1));

        binding.ingredientSearchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { filterChips(); }
        });
        showIngredients();
    }

    private void showIngredients() {
        boolean pantry = model.usingPantry();
        binding.ingredientSearchLayout.setVisibility(pantry ? View.GONE : View.VISIBLE);
        binding.pantryHelp.setVisibility(pantry ? View.VISIBLE : View.GONE);
        binding.clearSelection.setVisibility(pantry ? View.GONE : View.VISIBLE);
        binding.ingredientsChipGroup.removeAllViews();
        for (String ingredient : model.ingredients) {
            Chip chip = (Chip) getLayoutInflater().inflate(
                    R.layout.filter_chip, binding.ingredientsChipGroup, false);
            chip.setText(ingredient);
            chip.setCheckable(true);
            chip.setChecked(model.has(ingredient));
            chip.setOnCheckedChangeListener((button, checked) -> {
                model.select(ingredient, checked);
                showResults();
            });
            binding.ingredientsChipGroup.addView(chip);
        }
        filterChips();
        showResults();
    }

    private void filterChips() {
        String query = model.usingPantry() ? "" :
                binding.ingredientSearchInput.getText().toString().trim().toLowerCase(Locale.ROOT);
        int visible = 0;
        for (int i = 0; i < binding.ingredientsChipGroup.getChildCount(); i++) {
            Chip chip = (Chip) binding.ingredientsChipGroup.getChildAt(i);
            boolean matches = chip.getText().toString().toLowerCase(Locale.ROOT).contains(query);
            chip.setVisibility(matches ? View.VISIBLE : View.GONE);
            if (matches) visible++;
        }
        binding.noIngredients.setVisibility(visible == 0 ? View.VISIBLE : View.GONE);
    }

    private void changeLimit(int delta) {
        model.changeLimit(delta);
        showResults();
    }

    private void showResults() {
        binding.selectionCount.setText(getString(R.string.ingredients_selected, model.selectedCount()));
        binding.clearSelection.setEnabled(model.selectedCount() > 0);
        binding.limit.setText(String.valueOf(model.maxMissing()));
        binding.decrease.setEnabled(model.maxMissing() > 0);
        binding.increase.setEnabled(model.maxMissing() < model.limit);

        List<IngredientMatch> matches = model.matches();
        binding.resultCount.setText(RecipeSearchFragment.resultCount(requireContext(), matches.size()));
        binding.emptyResults.setVisibility(matches.isEmpty() ? View.VISIBLE : View.GONE);
        binding.results.removeAllViews();
        for (IngredientMatch match : matches) {
            ItemRecipeSummaryBinding row = ItemRecipeSummaryBinding.inflate(
                    getLayoutInflater(), binding.results, false);
            RecipeSearchFragment.bindRecipe(row, match.recipe);
            boolean ready = match.missing.isEmpty();
            row.availability.setVisibility(View.VISIBLE);
            row.availability.setTextColor(requireContext().getColor(
                    ready ? R.color.search_action : R.color.tag_warning_foreground));
            row.availability.setText(ready ? getString(R.string.ready_to_cook)
                    : getString(R.string.missing_list, match.missing.size(), String.join(", ", match.missing)));
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) row.getRoot().getLayoutParams();
            params.topMargin = Math.round(12 * getResources().getDisplayMetrics().density);
            binding.results.addView(row.getRoot());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
