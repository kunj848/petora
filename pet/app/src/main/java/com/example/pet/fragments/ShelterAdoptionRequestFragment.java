package com.example.pet.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pet.R;
import com.example.pet.ShelterAdoptionRequestAdapter;
import com.example.pet.models.AdoptionRequestModel;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

/**
 * ✅ PRODUCTION-LEVEL FRAGMENT: Shelter Adoption Requests View
 * 
 * Displays all adoption requests in real-time from Firestore
 * Connected to shelter_bottom_menu.xml nav_requests_today
 */
public class ShelterAdoptionRequestFragment extends Fragment {

    private static final String TAG = "ShelterAdoptionRequestFragment";

    // ✅ UI COMPONENTS
    private RecyclerView rvAdoptionRequests;
    private ProgressBar progressBar;
    private TextView tvNoRequests;
    private ShelterAdoptionRequestAdapter adapter;
    private List<AdoptionRequestModel> requestList;

    // ✅ FIREBASE
    private FirebaseFirestore db;

    public ShelterAdoptionRequestFragment() {
        // Required empty public constructor
    }

    public static ShelterAdoptionRequestFragment newInstance() {
        return new ShelterAdoptionRequestFragment();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_shelter_adoption, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // ✅ Initialize
        db = FirebaseFirestore.getInstance();
        requestList = new ArrayList<>();

        // ✅ Setup UI
        initializeUI(view);

        // ✅ Fetch requests with real-time listener
        fetchAdoptionRequests();
    }

    /**
     * ✅ Initialize UI components
     */
    private void initializeUI(View view) {
        try {
            rvAdoptionRequests = view.findViewById(R.id.rvAdoptionRequests);
            progressBar = view.findViewById(R.id.progressBar);
            tvNoRequests = view.findViewById(R.id.tvNoRequests);

            // ✅ Setup RecyclerView
            rvAdoptionRequests.setLayoutManager(new LinearLayoutManager(getContext()));
            adapter = new ShelterAdoptionRequestAdapter(getContext(), requestList);
            rvAdoptionRequests.setAdapter(adapter);

        } catch (Exception e) {
            Log.e(TAG, "Error initializing UI", e);
            Toast.makeText(getContext(), "Error loading UI", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * ✅ PRODUCTION-LEVEL: Fetch adoption requests with real-time updates
     */
    private void fetchAdoptionRequests() {
        try {
            showLoadingState(true);

            // ✅ Query adoption requests (ordered by newest first)
            db.collection("AdoptionRequests")
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .addSnapshotListener((value, error) -> {
                        try {
                            if (error != null) {
                                Log.e(TAG, "Firestore error", error);
                                Toast.makeText(getContext(),
                                        "Error loading requests", Toast.LENGTH_SHORT).show();
                                showLoadingState(false);
                                return;
                            }

                            // ✅ Update list with real-time data
                            if (value != null) {
                                requestList.clear();
                                value.getDocuments().forEach(doc -> {
                                    try {
                                        AdoptionRequestModel request = doc.toObject(AdoptionRequestModel.class);
                                        if (request != null) {
                                            request.setRequestId(doc.getId());
                                            requestList.add(request);
                                        }
                                    } catch (Exception e) {
                                        Log.e(TAG, "Error parsing request", e);
                                    }
                                });

                                adapter.notifyDataSetChanged();

                                // ✅ Show/hide empty state
                                if (requestList.isEmpty()) {
                                    tvNoRequests.setVisibility(View.VISIBLE);
                                    rvAdoptionRequests.setVisibility(View.GONE);
                                } else {
                                    tvNoRequests.setVisibility(View.GONE);
                                    rvAdoptionRequests.setVisibility(View.VISIBLE);
                                }
                            }

                            showLoadingState(false);

                        } catch (Exception e) {
                            Log.e(TAG, "Error processing snapshot", e);
                            showLoadingState(false);
                        }
                    });

        } catch (Exception e) {
            Log.e(TAG, "Exception in fetchAdoptionRequests", e);
            Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            showLoadingState(false);
        }
    }

    /**
     * ✅ Show/hide loading state
     */
    private void showLoadingState(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            rvAdoptionRequests.setVisibility(View.GONE);
            tvNoRequests.setVisibility(View.GONE);
        } else {
            progressBar.setVisibility(View.GONE);
        }
    }
}

