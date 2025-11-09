package com.medibase.app.utils;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class FirebaseConfig {
    public static void initializeFirebase() {
        // Enable anonymous authentication for Firestore access
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        
        // Get Firestore instance
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        
        mAuth.signInAnonymously()
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    // Anonymous sign-in successful, enable network
                    db.enableNetwork().addOnCompleteListener(networkTask -> {
                        // Network enabled
                    });
                } else {
                    // Try to enable network anyway
                    try {
                        db.enableNetwork();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
    }
}
