package com.medibase.app.ui.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.medibase.app.R;
import com.medibase.app.ui.adapters.AppointmentsAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AppointmentsFragment extends Fragment {
    private FirebaseFirestore firestore;
    private AppointmentsAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_appointments, container, false);
        firestore = FirebaseFirestore.getInstance();

        RecyclerView recyclerView = view.findViewById(R.id.appointmentsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AppointmentsAdapter();
        recyclerView.setAdapter(adapter);

        Button refreshBtn = view.findViewById(R.id.refreshBtn);
        refreshBtn.setOnClickListener(v -> loadAppointments());

        loadAppointments();
        return view;
    }

    private void loadAppointments() {
        firestore.collection("doctors")
            .get()
            .addOnSuccessListener(doctorsSnapshot -> {
                Log.d("AppointmentsFragment", "Loaded " + (doctorsSnapshot != null ? doctorsSnapshot.size() : 0) + " doctors");
                List<AppointmentsAdapter.AppointmentSlot> allSlots = new ArrayList<>();
                
                if (doctorsSnapshot != null && !doctorsSnapshot.isEmpty()) {
                    int[] totalSlots = {0};
                    int[] completedSlots = {0};
                    List<AppointmentsAdapter.AppointmentSlot> tempSlots = new ArrayList<>();
                    
                    for (DocumentSnapshot doctorDoc : doctorsSnapshot.getDocuments()) {
                        String doctorName = doctorDoc.getString("name");
                        String specialization = doctorDoc.getString("specialization");
                        String doctorId = doctorDoc.getId();
                        Log.d("AppointmentsFragment", "Loading slots for doctor: " + doctorName);
                        
                        doctorDoc.getReference().collection("slots")
                            .get()
                            .addOnSuccessListener(slotsSnapshot -> {
                                Log.d("AppointmentsFragment", "Loaded " + (slotsSnapshot != null ? slotsSnapshot.size() : 0) + " date slots for " + doctorName);
                                if (slotsSnapshot != null) {
                                    for (DocumentSnapshot dateDoc : slotsSnapshot.getDocuments()) {
                                        String dateKey = dateDoc.getId();
                                        Map<String, Object> timeSlots = dateDoc.getData();
                                        
                                        if (timeSlots != null) {
                                            for (String timeKey : timeSlots.keySet()) {
                                                Object timeObj = timeSlots.get(timeKey);
                                                if (timeObj instanceof Map) {
                                                    Map<String, Object> slotData = (Map<String, Object>) timeObj;
                                                    String status = (String) slotData.get("status");
                                                    String patientId = (String) slotData.get("patient");
                                                    
                                                    // Only show booked appointments, skip blocked slots
                                                    if (status != null && status.equals("booked") && patientId != null) {
                                                        totalSlots[0]++;
                                                        // Fetch patient name from members collection
                                                        firestore.collection("members").document(patientId)
                                                            .get()
                                                            .addOnSuccessListener(patientDoc -> {
                                                                String patientName = patientDoc.getString("name");
                                                                tempSlots.add(new AppointmentsAdapter.AppointmentSlot(
                                                                    doctorName != null ? doctorName : "N/A",
                                                                    patientName != null ? patientName : "N/A",
                                                                    specialization != null ? specialization : "N/A",
                                                                    dateKey,
                                                                    timeKey,
                                                                    status
                                                                ));
                                                                
                                                                completedSlots[0]++;
                                                                Log.d("AppointmentsFragment", "Loaded patient: " + patientName + ", Progress: " + completedSlots[0] + "/" + totalSlots[0]);
                                                                if (completedSlots[0] == totalSlots[0]) {
                                                                    adapter.updateAppointments(tempSlots);
                                                                    Log.d("AppointmentsFragment", "Updated adapter with " + tempSlots.size() + " slots");
                                                                }
                                                            })
                                                            .addOnFailureListener(e -> {
                                                                Log.e("AppointmentsFragment", "Error loading patient " + patientId, e);
                                                                completedSlots[0]++;
                                                                if (completedSlots[0] == totalSlots[0]) {
                                                                    adapter.updateAppointments(tempSlots);
                                                                }
                                                            });
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            })
                            .addOnFailureListener(e -> {
                                Log.e("AppointmentsFragment", "Error loading slots for " + doctorName, e);
                            });
                    }
                } else {
                    Log.d("AppointmentsFragment", "No doctors found");
                    adapter.updateAppointments(new ArrayList<>());
                }
            })
            .addOnFailureListener(e -> {
                Log.e("AppointmentsFragment", "Error loading doctors", e);
                Toast.makeText(getContext(), "Error loading doctors: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
    }
}
