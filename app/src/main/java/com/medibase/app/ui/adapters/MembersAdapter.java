package com.medibase.app.ui.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.medibase.app.R;
import com.medibase.app.ui.QRDisplayActivity;

import java.util.ArrayList;
import java.util.List;

public class MembersAdapter extends RecyclerView.Adapter<MembersAdapter.ViewHolder> {
    private List<DocumentSnapshot> members = new ArrayList<>();
    private Context context;

    public MembersAdapter(Context context) {
        this.context = context;
    }

    public void updateMembers(List<DocumentSnapshot> newMembers) {
        this.members = newMembers;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_member, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DocumentSnapshot member = members.get(position);
        String name = member.getString("name");
        Long age = member.getLong("age");
        String memberId = member.getId();

        holder.nameTextView.setText(name != null ? name : "N/A");
        holder.ageTextView.setText("Age: " + (age != null ? age : "N/A"));

        holder.viewQRButton.setOnClickListener(v -> {
            Intent intent = new Intent(context, QRDisplayActivity.class);
            intent.putExtra("memberId", memberId);
            context.startActivity(intent);
        });

        holder.deleteButton.setOnClickListener(v -> {
            FirebaseFirestore firestore = FirebaseFirestore.getInstance();
            firestore.collection("members").document(memberId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Member deleted", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Error deleting member: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
        });
    }

    @Override
    public int getItemCount() {
        return members.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, ageTextView;
        Button viewQRButton, deleteButton;

        public ViewHolder(View view) {
            super(view);
            nameTextView = view.findViewById(R.id.memberNameText);
            ageTextView = view.findViewById(R.id.memberAgeText);
            viewQRButton = view.findViewById(R.id.viewQRButton);
            deleteButton = view.findViewById(R.id.deleteMemberButton);
        }
    }
}
