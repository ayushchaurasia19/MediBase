package com.medibase.app.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.medibase.app.R;
import com.medibase.app.ui.AddMemberActivity;
import com.medibase.app.ui.adapters.MembersAdapter;

public class MembersFragment extends Fragment {
    private FirebaseFirestore firestore;
    private MembersAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_members, container, false);
        firestore = FirebaseFirestore.getInstance();

        RecyclerView recyclerView = view.findViewById(R.id.membersRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new MembersAdapter(getContext());
        recyclerView.setAdapter(adapter);

        FloatingActionButton fab = view.findViewById(R.id.addMemberFab);
        fab.setOnClickListener(v -> startActivity(new Intent(getActivity(), AddMemberActivity.class)));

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
