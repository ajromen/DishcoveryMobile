package rs.ac.uns.ftn.dishcovery.ui.viewmodel;

import androidx.lifecycle.ViewModel;


public class SignupDraftViewModel extends ViewModel {
    private String username = "";
    private String email = "";
    private String password = "";
    private String region = null;

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getRegion() {
        return region;
    }

    public void setAccountDetails(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
    }

    public void setRegion(String region) {
        this.region = region;
    }
}