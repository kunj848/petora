package com.example.pet.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pet.R;
import com.example.pet.adapters.MedicalAdapter;
import com.example.pet.models.DoctorModel;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * MedicalFragmentClient - Displays doctors fetched from Firestore 'Medical' collection.
 */
public class MedicalFragmentClient extends Fragment {

    private static final String TAG = "MedicalFragmentClient";
    private RecyclerView rvMedical;
    private MedicalAdapter adapter;
    private List<DoctorModel> doctorList;
    private ProgressBar progressBar;
    private FirebaseFirestore db;

    public MedicalFragmentClient() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.medical_fragment_client, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize UI
        rvMedical = view.findViewById(R.id.rvMedical);
        progressBar = view.findViewById(R.id.progressBar);

        db = FirebaseFirestore.getInstance();
        doctorList = new ArrayList<>();
        adapter = new MedicalAdapter(doctorList);

        rvMedical.setLayoutManager(new LinearLayoutManager(getContext()));
        rvMedical.setAdapter(adapter);

        fetchDoctorData();
    }

    private void fetchDoctorData() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        db.collection("Medical")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    doctorList.clear();

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        DoctorModel doctor = document.toObject(DoctorModel.class);
                        doctorList.add(doctor);
                    }

                    adapter.notifyDataSetChanged();
                    Log.d(TAG, "Fetched " + doctorList.size() + " doctors from Firestore");
                })
                .addOnFailureListener(e -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    Log.e(TAG, "Error fetching doctors", e);
                    Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
