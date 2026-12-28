package rs.ac.uns.ftn.dishcovery.data.remote.auth;

import android.app.Activity;
import android.content.Context;
import android.os.CancellationSignal;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialCancellationException;
import androidx.credentials.exceptions.GetCredentialException;

import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;

import rs.ac.uns.ftn.dishcovery.R;

public class GoogleSignInHelper {

    public interface Callback {
        void onIdToken(String idToken);

        void onCancelled();

        void onError(String message);
    }

    private final CredentialManager credentialManager;
    private final String webClientId;

    public GoogleSignInHelper(Context context) {
        credentialManager = CredentialManager.create(context);
        webClientId = context.getString(R.string.default_web_client_id);
    }

    public void signIn(Activity activity, Callback callback) {
        GetSignInWithGoogleOption option =
                new GetSignInWithGoogleOption.Builder(webClientId).build();

        GetCredentialRequest request = new GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build();

        credentialManager.getCredentialAsync(
                activity,
                request,
                new CancellationSignal(),
                ContextCompat.getMainExecutor(activity),
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override
                    public void onResult(GetCredentialResponse response) {
                        Credential credential = response.getCredential();

                        if (credential instanceof CustomCredential
                                && GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                                .equals(credential.getType())) {
                            try {
                                GoogleIdTokenCredential googleCredential =
                                        GoogleIdTokenCredential.createFrom(
                                                ((CustomCredential) credential).getData());
                                callback.onIdToken(googleCredential.getIdToken());
                            } catch (Exception e) {
                                callback.onError("Invalid Google credential");
                            }
                        } else {
                            callback.onError("Unexpected credential type");
                        }
                    }

                    @Override
                    public void onError(@NonNull GetCredentialException e) {
                        if (e instanceof GetCredentialCancellationException) {
                            callback.onCancelled();
                        } else {
                            callback.onError("Google sign-in failed: " + e.getMessage());
                        }
                    }
                });
    }
}