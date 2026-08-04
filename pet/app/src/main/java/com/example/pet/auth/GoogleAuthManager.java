package com.example.pet.auth;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;

/**
 * GoogleAuthManager implementation.
 * This version uses Google Play services.
 */
public class GoogleAuthManager {
    private static final String TAG = "GoogleAuthManager";
    public static final int GOOGLE_SIGN_IN_CODE = 9001;
    private static final String PREFS = "google_auth_prefs";
    private static final String PREF_USER_ID = "google_user_id";
    private static final String PREF_USER_NAME = "google_user_name";
    private static final String PREF_USER_EMAIL = "google_user_email";
    private static final String PREF_USER_PHOTO = "google_user_photo";

    private Context context;
    private SharedPreferences sharedPreferences;
    private GoogleSignInClient googleSignInClient;
    private boolean initialized = false;

    public GoogleAuthManager(Context context) {
        this.context = context;
        this.sharedPreferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        
        try {
            GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestEmail()
                    .requestProfile()
                    .build();
            this.googleSignInClient = GoogleSignIn.getClient(context, gso);
            this.initialized = true;
        } catch (Exception e) {
            this.initialized = false;
        }
    }

    public boolean isInitialized() {
        return initialized;
    }

    public Intent getSignInIntent() {
        if (googleSignInClient != null) {
            return googleSignInClient.getSignInIntent();
        }
        return null;
    }

    public int getSignInCode() {
        return GOOGLE_SIGN_IN_CODE;
    }

    public GoogleSignInAccount handleSignInResult(Intent data) {
        try {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            GoogleSignInAccount account = task.getResult(ApiException.class);
            if (account != null) {
                saveUserData(
                        account.getId(),
                        account.getDisplayName(),
                        account.getEmail(),
                        account.getPhotoUrl() != null ? account.getPhotoUrl().toString() : ""
                );
            }
            return account;
        } catch (ApiException e) {
            return null;
        }
    }

    public void signOut(Activity activity) {
        signOut(activity, null);
    }

    public void signOut(Activity activity, Runnable onComplete) {
        if (googleSignInClient != null) {
            googleSignInClient.signOut().addOnCompleteListener(activity, task -> {
                clearUserData();
                if (onComplete != null) onComplete.run();
            });
        } else {
            clearUserData();
            if (onComplete != null) onComplete.run();
        }
    }

    public void revokeAccess(Activity activity) {
        revokeAccess(activity, null);
    }

    public void revokeAccess(Activity activity, Runnable onComplete) {
        if (googleSignInClient != null) {
            googleSignInClient.revokeAccess().addOnCompleteListener(activity, task -> {
                clearUserData();
                if (onComplete != null) onComplete.run();
            });
        } else {
            clearUserData();
            if (onComplete != null) onComplete.run();
        }
    }

    private void clearUserData() {
        sharedPreferences.edit().clear().apply();
    }

    // Local storage helpers used by the app
    public void saveUserData(String id, String name, String email, String photoUrl) {
        sharedPreferences.edit()
                .putString(PREF_USER_ID, id)
                .putString(PREF_USER_NAME, name)
                .putString(PREF_USER_EMAIL, email)
                .putString(PREF_USER_PHOTO, photoUrl)
                .apply();
    }

    public String getUserId() { return sharedPreferences.getString(PREF_USER_ID, ""); }
    public String getUserName() { return sharedPreferences.getString(PREF_USER_NAME, ""); }
    public String getUserEmail() { return sharedPreferences.getString(PREF_USER_EMAIL, ""); }
    public String getUserPhotoUrl() { return sharedPreferences.getString(PREF_USER_PHOTO, ""); }

    public boolean isLoggedIn() { return !getUserId().isEmpty(); }

    public GoogleSignInAccount getCurrentUser() {
        return GoogleSignIn.getLastSignedInAccount(context);
    }
}
