package com.medibase.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.medibase.app.R;
import com.medibase.app.ui.fragments.MembersFragment;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AddMemberActivity extends AppCompatActivity {
    private EditText nameEt, ageEt, heightEt, weightEt, guardianNameEt, guardianAddressEt;
    private EditText guardianPhoneEt, emergencyNameEt, emergencyAddressEt, insuranceEt, policyEt;
    private EditText allergiesEt, asthmaEt, convulsionsEt, diabetesEt, additionalEt, specialEt;
    private Spinner sexSpinner;
    private Button saveBtn, cancelBtn;
    private ProgressBar progressBar;
    private FirebaseFirestore firestore;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_member);

        firestore = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        initializeViews();
        setupListeners();
    }

    private void initializeViews() {
        nameEt = findViewById(R.id.nameEt);
        ageEt = findViewById(R.id.ageEt);
        sexSpinner = findViewById(R.id.sexSpinner);
        heightEt = findViewById(R.id.heightEt);
        weightEt = findViewById(R.id.weightEt);
        guardianNameEt = findViewById(R.id.guardianNameEt);
        guardianAddressEt = findViewById(R.id.guardianAddressEt);
        guardianPhoneEt = findViewById(R.id.guardianPhoneEt);
        emergencyNameEt = findViewById(R.id.emergencyNameEt);
        emergencyAddressEt = findViewById(R.id.emergencyAddressEt);
        insuranceEt = findViewById(R.id.insuranceEt);
        policyEt = findViewById(R.id.policyEt);
        allergiesEt = findViewById(R.id.allergiesEt);
        asthmaEt = findViewById(R.id.asthmaEt);
        convulsionsEt = findViewById(R.id.convulsionsEt);
        diabetesEt = findViewById(R.id.diabetesEt);
        additionalEt = findViewById(R.id.additionalEt);
        specialEt = findViewById(R.id.specialEt);
        saveBtn = findViewById(R.id.saveBtn);
        cancelBtn = findViewById(R.id.cancelBtn);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupListeners() {
        saveBtn.setOnClickListener(v -> saveMember());
        cancelBtn.setOnClickListener(v -> finish());
    }

    private void saveMember() {
        if (!validateInputs()) return;

        progressBar.setVisibility(View.VISIBLE);
        saveBtn.setEnabled(false);

        performSave();
    }

    private void performSave() {
        String memberId = UUID.randomUUID().toString();

        Map<String, Object> memberData = new HashMap<>();
        memberData.put("name", nameEt.getText().toString());
        memberData.put("age", Integer.parseInt(ageEt.getText().toString()));
        memberData.put("sex", sexSpinner.getSelectedItem().toString());
        memberData.put("height", heightEt.getText().toString());
        memberData.put("weight", weightEt.getText().toString());
        memberData.put("guardian_name", guardianNameEt.getText().toString());
        memberData.put("guardian_address", guardianAddressEt.getText().toString());
        memberData.put("guardian_phone", guardianPhoneEt.getText().toString());
        memberData.put("emergency_name", emergencyNameEt.getText().toString());
        memberData.put("emergency_address", emergencyAddressEt.getText().toString());
        memberData.put("insurance_carrier", insuranceEt.getText().toString());
        memberData.put("policy_number", policyEt.getText().toString());
        memberData.put("allergies", allergiesEt.getText().toString());
        memberData.put("asthma", asthmaEt.getText().toString());
        memberData.put("convulsions", convulsionsEt.getText().toString());
        memberData.put("diabetes", diabetesEt.getText().toString());
        memberData.put("additional_info", additionalEt.getText().toString());
        memberData.put("special_instructions", specialEt.getText().toString());
        memberData.put("qr_id", memberId);

        firestore.collection("members")
            .document(memberId)
            .set(memberData)
            .addOnSuccessListener(aVoid -> {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AddMemberActivity.this, "Member saved successfully", Toast.LENGTH_SHORT).show();
                finish();
            })
            .addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                saveBtn.setEnabled(true);
                String errorMsg = "Error saving member: " + (e.getMessage() != null ? e.getMessage() : "Unknown error");
                Toast.makeText(AddMemberActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                android.util.Log.e("AddMember", errorMsg, e);
            });
    }

    private boolean validateInputs() {
        if (TextUtils.isEmpty(nameEt.getText())) {
            nameEt.setError("Name is required");
            return false;
        }
        if (TextUtils.isEmpty(ageEt.getText())) {
            ageEt.setError("Age is required");
            return false;
        }
        if (TextUtils.isEmpty(guardianPhoneEt.getText())) {
            guardianPhoneEt.setError("Guardian phone is required");
            return false;
        }
        return true;
    }
}
