package rs.ac.uns.ftn.dishcovery.ui.fragment.auth;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.appbar.MaterialToolbar;

import rs.ac.uns.ftn.dishcovery.R;

public class SignupFragment extends Fragment {

    public SignupFragment() {
        super(R.layout.fragment_signup);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        MaterialToolbar toolbar = view.findViewById(R.id.backToolbar);

        toolbar.setNavigationOnClickListener(v ->
                NavHostFragment.findNavController(this).navigateUp()
        );

        view.findViewById(R.id.loginButton).setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_signupFragment_to_loginFragment));

        view.findViewById(R.id.signupButton).setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_signupFragment_to_regionFragment));
    }
}