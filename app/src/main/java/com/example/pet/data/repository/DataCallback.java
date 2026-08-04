package com.example.pet.data.repository;

/**
 * Generic callback for data operations.
 * @param <T> The type of data returned on success.
 */
public interface DataCallback<T> {
    void onSuccess(T result);
    void onFailure(Exception e);
}
