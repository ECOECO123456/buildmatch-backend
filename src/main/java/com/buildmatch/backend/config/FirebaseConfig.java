package com.buildmatch.backend.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Configuration
public class FirebaseConfig {

    @PostConstruct
    public void init() throws Exception {
        if (!FirebaseApp.getApps().isEmpty()) return;

        InputStream serviceAccount;
        String json = System.getenv("FIREBASE_SERVICE_ACCOUNT_JSON");
        if (json != null && !json.isBlank()) {
            // Render
            serviceAccount = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        } else {
            // Local
            serviceAccount = getClass().getResourceAsStream("/serviceAccountKey.json");
            if (serviceAccount == null) {
                throw new IllegalStateException(
                        "Firebase service account not found. Put serviceAccountKey.json in src/main/resources or set FIREBASE_SERVICE_ACCOUNT_JSON.");
            }
        }

        FirebaseOptions options = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .build();
        FirebaseApp.initializeApp(options);
    }
}