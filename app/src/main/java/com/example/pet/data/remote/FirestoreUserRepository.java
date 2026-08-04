package com.example.pet.data.remote;

import com.example.pet.data.model.User;
import com.example.pet.data.repository.DataCallback;
import com.example.pet.data.repository.UserRepository;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Firestore implementation of UserRepository
 */
public class FirestoreUserRepository implements UserRepository {
    private final FirebaseFirestore db;
    private final CollectionReference usersCollection;

    public FirestoreUserRepository() {
        this.db = FirebaseFirestore.getInstance();
        this.usersCollection = db.collection("users");
    }

    @Override
    public void createUser(User user, DataCallback<Void> callback) {
        if (user.getUid() == null) {
            callback.onFailure(new Exception("User UID is required"));
            return;
        }
        usersCollection.document(user.getUid()).set(user)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    @Override
    public void getUserById(String uid, DataCallback<User> callback) {
        usersCollection.document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        callback.onSuccess(documentSnapshot.toObject(User.class));
                    } else {
                        callback.onFailure(new Exception("User not found"));
                    }
                })
                .addOnFailureListener(callback::onFailure);
    }

    @Override
    public void updateUser(User user, DataCallback<Void> callback) {
        if (user.getUid() == null) {
            callback.onFailure(new Exception("User UID is required for update"));
            return;
        }
        usersCollection.document(user.getUid()).set(user)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    @Override
    public void deleteUser(String uid, DataCallback<Void> callback) {
        usersCollection.document(uid).delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }
}
