package rs.ac.uns.ftn.dishcovery.ui.fragment.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import rs.ac.uns.ftn.dishcovery.R;
import rs.ac.uns.ftn.dishcovery.data.remote.auth.GoogleSignInHelper;
import rs.ac.uns.ftn.dishcovery.ui.viewmodel.AuthState;
import rs.ac.uns.ftn.dishcovery.ui.viewmodel.AuthViewModel;

public class LoginFragment extends Fragment {

    private AuthViewModel viewModel;
    private GoogleSignInHelper googleSignInHelper;

    public LoginFragment() {
        super(R.layout.fragment_login);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        googleSignInHelper = new GoogleSignInHelper(requireContext());

        MaterialToolbar toolbar = view.findViewById(R.id.backToolbar);
        TextInputEditText emailInput = view.findViewById(R.id.emailInput);
        TextInputEditText passwordInput = view.findViewById(R.id.passwordInput);
        MaterialButton loginButton = view.findViewById(R.id.loginButton);
        MaterialButton googleButton = view.findViewById(R.id.googleButton);

        toolbar.setNavigationOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_loginFragment_to_welcomeFragment));

        view.findViewById(R.id.signupButton).setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_loginFragment_to_signupFragment));

        loginButton.setOnClickListener(v -> viewModel.login(
                emailInput.getText().toString().trim(),
                passwordInput.getText().toString()));

        googleButton.setOnClickListener(v ->
                googleSignInHelper.signIn(requireActivity(), new GoogleSignInHelper.Callback() {
                    @Override
                    public void onIdToken(String idToken) {
                        viewModel.loginWithGoogle(idToken);
                    }

                    @Override
                    public void onCancelled() {
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                    }
                }));

        viewModel.getState().observe(getViewLifecycleOwner(), state -> {
            boolean loading = state.status == AuthState.Status.LOADING;
            loginButton.setEnabled(!loading);
            googleButton.setEnabled(!loading);

            switch (state.status) {
                case SUCCESS:
                    viewModel.resetState();
                    break;
                case ERROR:
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show();
                    viewModel.resetState();
                    break;
                default:
                    break;
            }
        });
    }
}