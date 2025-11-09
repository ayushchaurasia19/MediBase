package com.medibase.app.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.google.firebase.firestore.FirebaseFirestore;
import com.medibase.app.R;
import com.medibase.app.ui.AddMemberActivity;

public class HomeFragment extends Fragment {
    private TextView totalMembersText, lastMemberText, upcomingAppointmentsText;
    private Button addMemberBtn, myQRBtn;
    private ProgressBar progressBar;
    private FirebaseFirestore firestore;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        firestore = FirebaseFirestore.getInstance();

        totalMembersText = view.findViewById(R.id.totalMembersText);
        lastMemberText = view.findViewById(R.id.lastMemberText);
        upcomingAppointmentsText = view.findViewById(R.id.upcomingAppointmentsText);
        addMemberBtn = view.findViewById(R.id.addMemberBtn);
        myQRBtn = view.findViewById(R.id.myQRBtn);
        progressBar = view.findViewById(R.id.progressBar);

        addMemberBtn.setOnClickListener(v -> startActivity(new Intent(getActivity(), AddMemberActivity.class)));
        
        loadDashboardData();
        return view;
    }

    private void loadDashboardData() {
        progressBar.setVisibility(View.VISIBLE);
        
        firestore.collection("members")
            .get().addOnSuccessListener(snapshot -> {
                int count = snapshot.size();
                totalMembersText.setText("Total Members: " + count);
                if (count > 0) {
                    String name = snapshot.getDocuments().get(count - 1).getString("name");
                    lastMemberText.setText("Last Member: " + (name != null ? name : "N/A"));
                } else {
                    lastMemberText.setText("Last Member: None");
                }
                progressBar.setVisibility(View.GONE);
            }).addOnFailureListener(e -> {
                totalMembersText.setText("Error loading data");
                progressBar.setVisibility(View.GONE);
            });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDashboardData();
    }
}
