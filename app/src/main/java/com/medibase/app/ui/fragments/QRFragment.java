package com.medibase.app.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.medibase.app.R;
import com.medibase.app.ui.QRDisplayActivity;
import com.medibase.app.ui.adapters.QRAdapter;

public class QRFragment extends Fragment {
    private FirebaseFirestore firestore;
    private QRAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_qr, container, false);
        firestore = FirebaseFirestore.getInstance();

        RecyclerView recyclerView = view.findViewById(R.id.qrRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new QRAdapter(getContext(), memberId -> {
            Intent intent = new Intent(getActivity(), QRDisplayActivity.class);
            intent.putExtra("memberId", memberId);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        loadMembers();
        return view;
    }

    private void loadMembers() {
        firestore.collection("members")
            .addSnapshotListener((snapshot, e) -> {
                if (snapshot != null) {
                    adapter.updateMembers(snapshot.getDocuments());
                }
            });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadMembers();
    }
}
