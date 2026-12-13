package com.buildmatch.backend.controller;

import com.buildmatch.backend.model.RegisterRequest;
import com.buildmatch.backend.model.UserSyncResponse;
import com.buildmatch.backend.service.FirebaseService;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.SetOptions;
import com.google.firebase.auth.FirebaseToken;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final FirebaseService firebaseService;

    public UserController(FirebaseService firebaseService) {
        this.firebaseService = firebaseService;
    }

    // Login sync
    @PostMapping("/sync")
    public ResponseEntity<UserSyncResponse> syncUserLogin(
            @RequestHeader("Authorization") String authToken) throws Exception {
        FirebaseToken token = firebaseService.verifyToken(authToken);
        String uid = token.getUid();
        String email = token.getEmail();
        String role = findRole(uid);

        UserSyncResponse res = new UserSyncResponse();
        res.setUid(uid);
        res.setEmail(email);
        res.setRole(role);
        res.setMessage("OK");
        return ResponseEntity.ok(res);
    }

    // Register
    @PostMapping("/register")
    public ResponseEntity<UserSyncResponse> register(
            @RequestHeader("Authorization") String authToken,
            @RequestBody RegisterRequest req) throws Exception {
        FirebaseToken token = firebaseService.verifyToken(authToken);
        String uid = token.getUid();
        String email = token.getEmail() != null ? token.getEmail() : req.getEmail();
        String role = req.getRole() != null ? req.getRole().toUpperCase() : "CLIENT";
        String collection = "WORKER".equals(role) ? "workers" : "clients";

        Map<String, Object> data = new HashMap<>();
        putIfNotNull(data, "firstname", req.getFirstname());
        putIfNotNull(data, "lastname", req.getLastname());
        String first = req.getFirstname() != null ? req.getFirstname() : "";
        String last = req.getLastname() != null ? req.getLastname() : "";
        String fullName = (first + " " + last).trim();
        if (!fullName.isEmpty()) data.put("name", fullName);
        putIfNotNull(data, "age", req.getAge());
        putIfNotNull(data, "address", req.getAddress());
        putIfNotNull(data, "contact", req.getContact());
        putIfNotNull(data, "email", email);
        if (req.getSkills() != null) data.put("skills", req.getSkills());
        putIfNotNull(data, "experience", req.getExperience());
        putIfNotNull(data, "idType", req.getIdType());
        putIfNotNull(data, "idNumber", req.getIdNumber());
        putIfNotNull(data, "idName", req.getIdName());
        putIfNotNull(data, "idAddress", req.getIdAddress());
        data.put("verified", false);
        data.put("createdAt", System.currentTimeMillis());

        Firestore db = firebaseService.firestore();
        db.collection(collection).document(uid).set(data, SetOptions.merge()).get();

        UserSyncResponse res = new UserSyncResponse();
        res.setUid(uid);
        res.setEmail(email);
        res.setRole(role);
        res.setMessage("Registered");
        return ResponseEntity.ok(res);
    }

    // Find role
    private String findRole(String uid) throws Exception {
        Firestore db = firebaseService.firestore();
        DocumentSnapshot workerDoc = db.collection("workers").document(uid).get().get();
        if (workerDoc.exists()) return "WORKER";
        DocumentSnapshot clientDoc = db.collection("clients").document(uid).get().get();
        if (clientDoc.exists()) return "CLIENT";
        return null;
    }

    private void putIfNotNull(Map<String, Object> data, String key, String value) {
        if (value != null) data.put(key, value);
    }
}