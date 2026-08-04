package com.example.pet.data;

import com.example.pet.data.remote.FirestoreAdoptionRepository;
import com.example.pet.data.remote.FirestorePetRepository;
import com.example.pet.data.remote.FirestoreUserRepository;
import com.example.pet.data.repository.AdoptionRepository;
import com.example.pet.data.repository.PetRepository;
import com.example.pet.data.repository.UserRepository;

/**
 * Central Service to access all Firestore Repositories.
 * Singleton pattern for easy access across the app.
 */
public class FirestoreService {
    private static FirestoreService instance;
    
    private final UserRepository userRepository;
    private final PetRepository petRepository;
    private final AdoptionRepository adoptionRepository;

    private FirestoreService() {
        this.userRepository = new FirestoreUserRepository();
        this.petRepository = new FirestorePetRepository();
        this.adoptionRepository = new FirestoreAdoptionRepository();
    }

    public static synchronized FirestoreService getInstance() {
        if (instance == null) {
            instance = new FirestoreService();
        }
        return instance;
    }

    public UserRepository getUserRepository() {
        return userRepository;
    }

    public PetRepository getPetRepository() {
        return petRepository;
    }

    public AdoptionRepository getAdoptionRepository() {
        return adoptionRepository;
    }
}
