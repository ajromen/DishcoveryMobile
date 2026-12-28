package rs.ac.uns.ftn.dishcovery.ui.viewmodel;

public class AuthState {
    public enum Status {IDLE, LOADING, SUCCESS, ERROR}

    public final Status status;
    public final String message;

    private AuthState(Status status, String message) {
        this.status = status;
        this.message = message;
    }

    public static AuthState idle() {
        return new AuthState(Status.IDLE, null);
    }

    public static AuthState loading() {
        return new AuthState(Status.LOADING, null);
    }

    public static AuthState success() {
        return new AuthState(Status.SUCCESS, null);
    }

    public static AuthState error(String msg) {
        return new AuthState(Status.ERROR, msg);
    }
}