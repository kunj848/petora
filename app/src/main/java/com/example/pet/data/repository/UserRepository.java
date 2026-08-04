package com.example.pet.data.repository;

import com.example.pet.data.model.User;

/**
 * Repository interface for User data operations.
 */
public interface UserRepository {
    void createUser(User user, DataCallback<Void> callback);
    void getUserById(String uid, DataCallback<User> callback);
    void updateUser(User user, DataCallback<Void> callback);
    void deleteUser(String uid, DataCallback<Void> callback);
}
