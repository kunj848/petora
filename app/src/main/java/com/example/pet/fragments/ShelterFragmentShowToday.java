package com.example.pet.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pet.R;
import com.example.pet.adapters.ShelterRequestAdapter;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class ShelterFragmentShowToday extends Fragment {

    private RecyclerView rvRequests;
    private ShelterRequestAdapter adapter;
    private List<DocumentSnapshot> requestList;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.shelter_fragment_show_today, container, false);

        rvRequests = view.findViewById(R.id.rvRequests);
        requestList = new ArrayList<>();
        adapter = new ShelterRequestAdapter(getContext(), requestList);

        rvRequests.setLayoutManager(new LinearLayoutManager(getContext()));
        rvRequests.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        fetchAdoptionRequests();

        return view;
    }

    private void fetchAdoptionRequests() {
        // Real-time listener for Shelter side
        db.collection("AdoptionRequests")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        return;
                    }

                    if (value != null) {
                        requestList.clear();
                        requestList.addAll(value.getDocuments());
                        adapter.notifyDataSetChanged();
                    }
                });
    }
}
