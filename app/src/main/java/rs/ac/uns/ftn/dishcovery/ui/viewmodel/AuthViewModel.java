package rs.ac.uns.ftn.dishcovery.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import rs.ac.uns.ftn.dishcovery.data.remote.auth.FirebaseAuthService;

public class AuthViewModel extends ViewModel {

    private final FirebaseAuthService authService = new FirebaseAuthService();
    private final MutableLiveData<AuthState> state = new MutableLiveData<>(AuthState.idle());

    public LiveData<AuthState> getState() {
        return state;
    }

    public void login(String email, String password) {
        if (email.isEmpty() || password.isEmpty()) {
            state.setValue(AuthState.error("Please fill in all fields"));
            return;
        }
        state.setValue(AuthState.loading());
        authService.signIn(email, password, task -> {
            if (task.isSuccessful()) {
                state.setValue(AuthState.success());
            } else {
                state.setValue(AuthState.error(task.getException() != null
                        ? task.getException().getMessage()
                        : "Login failed"));
            }
        });
    }

    public void loginWithGoogle(String idToken) {
        state.setValue(AuthState.loading());
        authService.signInWithGoogle(idToken, task -> {
            if (task.isSuccessful()) {
                state.setValue(AuthState.success());
            } else {
                state.setValue(AuthState.error(task.getException() != null
                        ? task.getException().getMessage()
                        : "Google sign-in failed"));
            }
        });
    }

    public void signUp(String email, String password) {
        state.setValue(AuthState.loading());
        authService.signUp(email, password, task -> {
            if (task.isSuccessful()) {
                state.setValue(AuthState.success());
            } else {
                state.setValue(AuthState.error(task.getException() != null
                        ? task.getException().getMessage()
                        : "Sign up failed"));
            }
        });
    }

    public void resetState() {
        state.setValue(AuthState.idle());
    }
}