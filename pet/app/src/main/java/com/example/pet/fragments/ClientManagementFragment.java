package com.example.pet.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pet.R;
import com.example.pet.adapters.PetAdapter;
import com.example.pet.models.PetModel;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class ClientManagementFragment extends Fragment {

    private static final String TAG = "ClientManagementFrag";
    private RecyclerView recyclerView;
    private PetAdapter petAdapter;
    private List<PetModel> petList;
    private FirebaseFirestore db;
    private ListenerRegistration petListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_client_management, container, false);

        db = FirebaseFirestore.getInstance();
        recyclerView = view.findViewById(R.id.recyclerClientManagement);

        setupRecyclerView();
        startRealTimeUpdates();

        return view;
    }

    private void setupRecyclerView() {
        petList = new ArrayList<>();
        petAdapter = new PetAdapter(getContext(), petList);
        
        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), 2);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(petAdapter);
        recyclerView.setHasFixedSize(true);
    }

    private void startRealTimeUpdates() {
        petListener = db.collection("Pets")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Listen failed.", error);
                        return;
                    }

                    if (value != null) {
                        for (DocumentChange dc : value.getDocumentChanges()) {
                            PetModel pet = dc.getDocument().toObject(PetModel.class);
                            pet.setPetId(dc.getDocument().getId());

                            switch (dc.getType()) {
                                case ADDED:
                                    petList.add(dc.getNewIndex(), pet);
                                    petAdapter.notifyItemInserted(dc.getNewIndex());
                                    break;
                                case MODIFIED:
                                    if (dc.getOldIndex() == dc.getNewIndex()) {
                                        petList.set(dc.getOldIndex(), pet);
                                        petAdapter.notifyItemChanged(dc.getOldIndex());
                                    } else {
                                        petList.remove(dc.getOldIndex());
                                        petList.add(dc.getNewIndex(), pet);
                                        petAdapter.notifyItemMoved(dc.getOldIndex(), dc.getNewIndex());
                                        petAdapter.notifyItemChanged(dc.getNewIndex());
                                    }
                                    break;
                                case REMOVED:
                                    petList.remove(dc.getOldIndex());
                                    petAdapter.notifyItemRemoved(dc.getOldIndex());
                                    break;
                            }
                        }
                        Log.d(TAG, "Loaded " + petList.size() + " pets from Firestore");
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (petListener != null) {
            petListener.remove();
        }
    }
}
