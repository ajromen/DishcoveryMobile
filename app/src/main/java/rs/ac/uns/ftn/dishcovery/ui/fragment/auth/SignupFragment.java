package rs.ac.uns.ftn.dishcovery.ui.fragment.auth;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import rs.ac.uns.ftn.dishcovery.R;
import rs.ac.uns.ftn.dishcovery.data.remote.auth.GoogleSignInHelper;
import rs.ac.uns.ftn.dishcovery.ui.viewmodel.AuthState;
import rs.ac.uns.ftn.dishcovery.ui.viewmodel.AuthViewModel;
import rs.ac.uns.ftn.dishcovery.ui.viewmodel.SignupDraftViewModel;

public class SignupFragment extends Fragment {

    private static final String USERNAME_PATTERN = "^[A-Za-z0-9._]{3,50}$";
    private static final int MIN_PASSWORD_LENGTH = 8;

    private SignupDraftViewModel draft;
    private AuthViewModel authViewModel;
    private GoogleSignInHelper googleSignInHelper;

    public SignupFragment() {
        super(R.layout.fragment_signup);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        NavController navController = NavHostFragment.findNavController(this);

        draft = new ViewModelProvider(navController.getBackStackEntry(R.id.signupFragment))
                .get(SignupDraftViewModel.class);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        googleSignInHelper = new GoogleSignInHelper(requireContext());

        MaterialToolbar toolbar = view.findViewById(R.id.backToolbar);
        TextInputLayout usernameLayout = view.findViewById(R.id.fullNameLayout);
        TextInputLayout emailLayout = view.findViewById(R.id.emailLayout);
        TextInputLayout passwordLayout = view.findViewById(R.id.passwordLayout);
        TextInputEditText usernameInput = view.findViewById(R.id.fullNameInput);
        TextInputEditText emailInput = view.findViewById(R.id.emailInput);
        TextInputEditText passwordInput = view.findViewById(R.id.passwordInput);
        MaterialButton signupButton = view.findViewById(R.id.signupButton);
        MaterialButton googleButton = view.findViewById(R.id.googleButton);

        usernameInput.setText(draft.getUsername());
        emailInput.setText(draft.getEmail());
        passwordInput.setText(draft.getPassword());

        toolbar.setNavigationOnClickListener(v -> navController.navigateUp());

        view.findViewById(R.id.loginButton).setOnClickListener(v ->
                navController.navigate(R.id.action_signupFragment_to_loginFragment));

        signupButton.setOnClickListener(v -> {
            String username = usernameInput.getText().toString().trim();
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString();

            usernameLayout.setError(null);
            emailLayout.setError(null);
            passwordLayout.setError(null);

            boolean valid = true;

            if (!username.matches(USERNAME_PATTERN)) {
                usernameLayout.setError(getString(R.string.error_username_invalid));
                valid = false;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailLayout.setError(getString(R.string.error_email_invalid));
                valid = false;
            }
            if (password.length() < MIN_PASSWORD_LENGTH) {
                passwordLayout.setError(getString(R.string.error_password_short));
                valid = false;
            }

            if (!valid) {
                return;
            }

            draft.setAccountDetails(username, email, password);
            navController.navigate(R.id.action_signupFragment_to_regionFragment);
        });

        googleButton.setOnClickListener(v ->
                googleSignInHelper.signIn(requireActivity(), new GoogleSignInHelper.Callback() {
                    @Override
                    public void onIdToken(String idToken) {
                        authViewModel.loginWithGoogle(idToken);
                    }

                    @Override
                    public void onCancelled() {
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                    }
                }));

        authViewModel.getState().observe(getViewLifecycleOwner(), state -> {
            boolean loading = state.status == AuthState.Status.LOADING;
            signupButton.setEnabled(!loading);
            googleButton.setEnabled(!loading);

            switch (state.status) {
                case SUCCESS:
                    authViewModel.resetState();
                    break;
                case ERROR:
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show();
                    authViewModel.resetState();
                    break;
                default:
                    break;
            }
        });
    }
}