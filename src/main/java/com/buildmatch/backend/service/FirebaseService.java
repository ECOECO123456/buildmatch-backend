package com.buildmatch.backend.service;

import com.google.cloud.firestore.Firestore;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import com.google.firebase.cloud.FirestoreClient;
import org.springframework.stereotype.Service;

@Service
public class FirebaseService {

    // Verify token
    public FirebaseToken verifyToken(String authHeader) throws Exception {
        String token = authHeader;
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return FirebaseAuth.getInstance().verifyIdToken(token);
    }

    // Firestore
    public Firestore firestore() {
        return FirestoreClient.getFirestore();
    }
}