package com.medibase.app.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.medibase.app.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AppointmentsAdapter extends RecyclerView.Adapter<AppointmentsAdapter.ViewHolder> {
    private List<AppointmentSlot> appointments = new ArrayList<>();

    public static class AppointmentSlot {
        public String doctorName;
        public String patientName;
        public String specialization;
        public String date;
        public String time;
        public String status;

        public AppointmentSlot(String doctorName, String patientName, String specialization, String date, String time, String status) {
            this.doctorName = doctorName;
            this.patientName = patientName;
            this.specialization = specialization;
            this.date = date;
            this.time = time;
            this.status = status;
        }
    }

    public void updateAppointments(List<AppointmentSlot> newAppointments) {
        this.appointments = newAppointments;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_appointment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AppointmentSlot slot = appointments.get(position);
        holder.doctorTextView.setText("Doctor: " + slot.doctorName);
        holder.patientTextView.setText("Patient: " + slot.patientName);
        holder.specializationTextView.setText("Specialization: " + slot.specialization);
        holder.dateTextView.setText("Date: " + slot.date);
        holder.timeTextView.setText("Time: " + slot.time);
        
        if ("booked".equalsIgnoreCase(slot.status)) {
            holder.statusTextView.setText("Status: Booked");
            holder.statusTextView.setTextColor(holder.statusTextView.getContext().getResources().getColor(android.R.color.holo_red_dark));
        } else {
            holder.statusTextView.setText("Status: Available");
            holder.statusTextView.setTextColor(holder.statusTextView.getContext().getResources().getColor(android.R.color.holo_green_dark));
        }
    }

    @Override
    public int getItemCount() {
        return appointments.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView doctorTextView, patientTextView, specializationTextView, dateTextView, timeTextView, statusTextView;

        public ViewHolder(View view) {
            super(view);
            doctorTextView = view.findViewById(R.id.appointmentDoctorText);
            patientTextView = view.findViewById(R.id.appointmentPatientText);
            specializationTextView = view.findViewById(R.id.appointmentSpecializationText);
            dateTextView = view.findViewById(R.id.appointmentDateText);
            timeTextView = view.findViewById(R.id.appointmentTimeText);
            statusTextView = view.findViewById(R.id.appointmentStatusText);
        }
    }
}
