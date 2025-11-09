package com.medibase.app.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.medibase.app.R;

import java.util.ArrayList;
import java.util.List;

public class QRAdapter extends RecyclerView.Adapter<QRAdapter.ViewHolder> {
    private List<DocumentSnapshot> members = new ArrayList<>();
    private Context context;
    private OnQRClickListener listener;

    public interface OnQRClickListener {
        void onQRClick(String memberId);
    }

    public QRAdapter(Context context, OnQRClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void updateMembers(List<DocumentSnapshot> newMembers) {
        this.members = newMembers;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_qr, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DocumentSnapshot member = members.get(position);
        String name = member.getString("name");
        String memberId = member.getId();

        holder.nameTextView.setText(name != null ? name : "N/A");
        holder.qrButton.setOnClickListener(v -> listener.onQRClick(memberId));
    }

    @Override
    public int getItemCount() {
        return members.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        Button qrButton;

        public ViewHolder(View view) {
            super(view);
            nameTextView = view.findViewById(R.id.qrMemberNameText);
            qrButton = view.findViewById(R.id.showQRButton);
        }
    }
}
