package com.buildmatch.backend.controller;

import com.buildmatch.backend.model.PostRequest;
import com.buildmatch.backend.model.PostResponse;
import com.buildmatch.backend.service.FirebaseService;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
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
@RequestMapping("/api/posts")
public class PostController {

    private final FirebaseService firebaseService;

    public PostController(FirebaseService firebaseService) {
        this.firebaseService = firebaseService;
    }

    @PostMapping
    public ResponseEntity<PostResponse> createPost(
            @RequestHeader("Authorization") String authToken,
            @RequestBody PostRequest req) throws Exception {
        FirebaseToken token = firebaseService.verifyToken(authToken);
        String uid = token.getUid();

        // User info
        String userName = "User";
        String role = "CLIENT";
        boolean verified = false;
        Firestore db = firebaseService.firestore();
        DocumentSnapshot workerDoc = db.collection("workers").document(uid).get().get();
        DocumentSnapshot clientDoc = null;
        if (workerDoc.exists()) {
            role = "WORKER";
            userName = readName(workerDoc);
            Boolean v = workerDoc.getBoolean("verified");
            verified = v != null && v;
        } else {
            clientDoc = db.collection("clients").document(uid).get().get();
            if (clientDoc.exists()) {
                userName = readName(clientDoc);
                Boolean v = clientDoc.getBoolean("verified");
                verified = v != null && v;
            }
        }

        Map<String, Object> data = new HashMap<>();
        data.put("userId", uid);
        data.put("userName", userName);
        data.put("role", role);
        data.put("verified", verified);
        data.put("title", req.getTitle());
        data.put("description", req.getDescription());
        data.put("caption", req.getDescription());
        data.put("timestamp", System.currentTimeMillis());
        db.collection("posts").add(data).get();

        return ResponseEntity.ok(new PostResponse());
    }

    private String readName(DocumentSnapshot doc) {
        String first = doc.getString("firstname");
        String last = doc.getString("lastname");
        String name = ((first != null ? first : "") + " " + (last != null ? last : "")).trim();
        if (!name.isEmpty()) return name;
        String full = doc.getString("name");
        return full != null ? full : "User";
    }
}