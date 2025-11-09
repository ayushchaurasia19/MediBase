package com.medibase.app.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.google.firebase.auth.FirebaseAuth;
import com.medibase.app.R;

public class SignupDialogFragment extends DialogFragment {

    private EditText signupEmailEditText, signupPasswordEditText, confirmPasswordEditText;
    private Button signupConfirmButton;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_signup, container, false);

        mAuth = FirebaseAuth.getInstance();

        signupEmailEditText = view.findViewById(R.id.signupEmailEditText);
        signupPasswordEditText = view.findViewById(R.id.signupPasswordEditText);
        confirmPasswordEditText = view.findViewById(R.id.confirmPasswordEditText);
        signupConfirmButton = view.findViewById(R.id.signupConfirmButton);
        progressBar = view.findViewById(R.id.signupProgressBar);

        signupConfirmButton.setOnClickListener(v -> createAccount());

        return view;
    }

    @Override
    public android.app.Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Create Account")
                .setNegativeButton("Cancel", null);
        return builder.create();
    }

    private void createAccount() {
        String email = signupEmailEditText.getText().toString().trim();
        String password = signupPasswordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(email)) {
            signupEmailEditText.setError("Email is required");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            signupPasswordEditText.setError("Password is required");
            return;
        }

        if (password.length() < 6) {
            signupPasswordEditText.setError("Password must be at least 6 characters");
            return;
        }

        if (!password.equals(confirmPassword)) {
            confirmPasswordEditText.setError("Passwords do not match");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        signupConfirmButton.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    signupConfirmButton.setEnabled(true);

                    if (task.isSuccessful()) {
                        Toast.makeText(getActivity(), "Account created successfully. Please login.", Toast.LENGTH_SHORT).show();
                        dismiss();
                    } else {
                        Toast.makeText(getActivity(), "Signup failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
