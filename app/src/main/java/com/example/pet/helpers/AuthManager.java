package com.example.pet.helpers;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * AuthManager - Centralized authentication handler
 * Fixes login detection bug and provides safe user access
 * Prevents false "Please login first" errors
 */
public class AuthManager {

    private static final String TAG = "AuthManager";
    private static AuthManager instance;
    private final FirebaseAuth mAuth;
    private FirebaseUser currentUser;
    private AuthStateListener authStateListener;

    public interface AuthStateListener {
        void onAuthStateChanged(boolean isLoggedIn, @Nullable FirebaseUser user);
    }

    private AuthManager() {
        this.mAuth = FirebaseAuth.getInstance();
        this.currentUser = mAuth.getCurrentUser();
        setupAuthStateListener();
    }

    public static synchronized AuthManager getInstance() {
        if (instance == null) {
            instance = new AuthManager();
        }
        return instance;
    }

    private void setupAuthStateListener() {
        mAuth.addAuthStateListener(firebaseAuth -> {
            FirebaseUser user = firebaseAuth.getCurrentUser();
            currentUser = user;
            boolean loggedIn = (user != null);
            Log.d(TAG, "Auth state changed. Logged in: " + loggedIn);
            if (authStateListener != null) {
                authStateListener.onAuthStateChanged(loggedIn, user);
            }
        });
    }

    public void setAuthStateListener(AuthStateListener listener) {
        this.authStateListener = listener;
        // Immediate callback to handle current state
        if (listener != null) {
            listener.onAuthStateChanged(isLoggedIn(), getCurrentUser());
        }
    }

    public boolean isLoggedIn() {
        return mAuth.getCurrentUser() != null;
    }

    @Nullable
    public FirebaseUser getCurrentUser() {
        return mAuth.getCurrentUser();
    }

    @NonNull
    public String getCurrentUserId() {
        FirebaseUser user = getCurrentUser();
        return user != null ? user.getUid() : "";
    }

    @NonNull
    public String getCurrentUserEmail() {
        FirebaseUser user = getCurrentUser();
        return user != null && user.getEmail() != null ? user.getEmail() : "";
    }

    public void logout() {
        mAuth.signOut();
    }
}
