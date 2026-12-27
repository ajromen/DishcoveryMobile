package rs.ac.uns.ftn.dishcovery.ui.fragment.search;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;

import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.chip.Chip;

import java.util.Set;
import java.util.TreeSet;

import rs.ac.uns.ftn.dishcovery.R;
import rs.ac.uns.ftn.dishcovery.data.model.RecipeFilters;
import rs.ac.uns.ftn.dishcovery.data.model.RecipeSummary;
import rs.ac.uns.ftn.dishcovery.databinding.DialogRecipeFiltersBinding;
import rs.ac.uns.ftn.dishcovery.databinding.FilterSectionBinding;
import rs.ac.uns.ftn.dishcovery.databinding.FilterTimeBinding;
import rs.ac.uns.ftn.dishcovery.ui.viewmodel.RecipeSearchViewModel;

public class RecipeFiltersDialog extends DialogFragment {
    private RecipeSearchViewModel model;
    private DialogRecipeFiltersBinding form;
    private RecipeFilters draft;
    private int nextChipId;
    private int expanded;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        setStyle(STYLE_NO_TITLE, R.style.SearchFilterTheme);
        if (state != null) expanded = state.getInt("expanded");
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("expanded", expanded);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle state) {
        model = new ViewModelProvider(requireParentFragment()).get(RecipeSearchViewModel.class);
        form = DialogRecipeFiltersBinding.inflate(inflater, container, false);
        ViewCompat.setOnApplyWindowInsetsListener(form.getRoot(), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        form.toolbar.setNavigationOnClickListener(v -> dismiss());
        form.reset.setOnClickListener(v -> {
            expanded = 0;
            populate(new RecipeFilters());
            form.scroll.scrollTo(0, 0);
        });
        form.showResults.setOnClickListener(v -> {
            model.apply(draft);
            dismiss();
        });
        populate(model.getFilters());
        return form.getRoot();
    }

    private void populate(RecipeFilters current) {
        draft = new RecipeFilters();
        nextChipId = 1;
        form.sections.removeAllViews();
        Set<String> dishes = new TreeSet<>(), meals = new TreeSet<>(), diets = new TreeSet<>();
        Set<String> methods = new TreeSet<>(), allergens = new TreeSet<>(), ingredients = new TreeSet<>();
        for (RecipeSummary recipe : model.recipes) {
            dishes.add(recipe.dish);
            meals.add(recipe.meal);
            diets.addAll(recipe.diets);
            methods.addAll(recipe.methods);
            allergens.addAll(recipe.allergens);
            ingredients.addAll(recipe.ingredients);
        }
        choices(R.string.filter_dish, dishes, current.dishes, draft.dishes);
        choices(R.string.filter_diet, diets, current.diets, draft.diets);
        choices(R.string.filter_meal, meals, current.meals, draft.meals);
        time(current);
        choices(R.string.filter_method, methods, current.methods, draft.methods);
        choices(R.string.filter_allergens, allergens, current.excludedAllergens, draft.excludedAllergens);
        choices(R.string.filter_available, ingredients, current.available, draft.available);
        updateCount();
    }

    private FilterSectionBinding section(int label) {
        FilterSectionBinding row = FilterSectionBinding.inflate(getLayoutInflater(), form.sections, true);
        row.label.setText(label);
        toggle(row, expanded == label);
        row.header.setOnClickListener(v -> {
            expanded = expanded == label ? 0 : label;
            for (int i = 0; i < form.sections.getChildCount(); i++) {
                View child = form.sections.getChildAt(i);
                toggle(FilterSectionBinding.bind(child), child == row.getRoot() && expanded != 0);
            }
            if (expanded != 0) form.scroll.post(() -> {
                if (form != null) form.scroll.smoothScrollTo(0, row.getRoot().getTop());
            });
        });
        return row;
    }

    private void toggle(FilterSectionBinding row, boolean open) {
        row.details.setVisibility(open ? View.VISIBLE : View.GONE);
        row.arrow.setRotation(open ? 180 : 0);
    }

    private void choices(int label, Set<String> options, Set<String> current, Set<String> selected) {
        FilterSectionBinding row = section(label);
        if (label == R.string.filter_available) row.help.setVisibility(View.VISIBLE);
        selected.addAll(current);
        Runnable summarize = () -> {
            int empty = label == R.string.filter_allergens ? R.string.no_exclusions : R.string.any_choice;
            row.summary.setText(selected.isEmpty() ? getString(empty) : String.join(", ", new TreeSet<>(selected)));
            row.summary.setTextColor(requireContext().getColor(selected.isEmpty() ? R.color.subtitle : R.color.search_action));
        };
        summarize.run();
        for (String option : options) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.filter_chip, row.choices, false);
            chip.setId(nextChipId++);
            chip.setText(option);
            chip.setChecked(selected.contains(option));
            chip.setOnCheckedChangeListener((button, checked) -> {
                if (checked) selected.add(option);
                else selected.remove(option);
                summarize.run();
                updateCount();
            });
            row.choices.addView(chip);
        }
    }

    private void time(RecipeFilters current) {
        FilterSectionBinding row = section(R.string.filter_time);
        FilterTimeBinding fields = FilterTimeBinding.inflate(getLayoutInflater(), row.details, true);
        fields.minTime.setText(current.minimum);
        fields.maxTime.setText(current.maximum);
        fields.minUnit.setSelection(current.minimumHours ? 1 : 0);
        fields.maxUnit.setSelection(current.maximumHours ? 1 : 0);
        RecipeFilters target = draft;
        Runnable refresh = () -> {
            if (form == null || target != draft) return;
            draft.minimum = fields.minTime.getText().toString();
            draft.maximum = fields.maxTime.getText().toString();
            draft.minimumHours = fields.minUnit.getSelectedItemPosition() == 1;
            draft.maximumHours = fields.maxUnit.getSelectedItemPosition() == 1;
            row.summary.setText(draft.validRange() ? RecipeSearchFragment.timeLabel(requireContext(), draft)
                    : getString(R.string.filter_range_error));
            row.summary.setTextColor(requireContext().getColor(draft.validRange() ? R.color.subtitle : R.color.danger));
            updateCount();
        };
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable text) { refresh.run(); }
        };
        fields.minTime.addTextChangedListener(watcher);
        fields.maxTime.addTextChangedListener(watcher);
        AdapterView.OnItemSelectedListener units = new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                refresh.run();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        };
        fields.minUnit.setOnItemSelectedListener(units);
        fields.maxUnit.setOnItemSelectedListener(units);
        refresh.run();
    }

    private void updateCount() {
        form.showResults.setEnabled(draft.validRange());
        form.showResults.setText(getString(R.string.show_results,
                RecipeSearchFragment.resultCount(requireContext(), model.find(draft).size())));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        form = null;
    }
}
