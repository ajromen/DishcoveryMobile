package rs.ac.uns.ftn.dishcovery.ui.fragment.onboarding;

import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import rs.ac.uns.ftn.dishcovery.R;

public class WelcomeFragment extends Fragment {

    public WelcomeFragment() {
        super(R.layout.fragment_welcome);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView vegetables = view.findViewById(R.id.welcomeVegetables);

        float offset = 10f * getResources().getDisplayMetrics().density;

        vegetables.setAlpha(0f);
        vegetables.setScaleX(0.9f);
        vegetables.setScaleY(0.9f);
        vegetables.setTranslationY(offset);

        vegetables.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .translationY(0f)
                .setDuration(300)
                .setStartDelay(0)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        view.findViewById(R.id.searchRecipesButton).setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_welcomeFragment_to_recipeSearchFragment));

        view.findViewById(R.id.getStartedButton).setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_welcomeFragment_to_loginFragment)
        );
    }
}