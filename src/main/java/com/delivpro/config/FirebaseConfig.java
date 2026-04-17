package com.delivpro.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import java.io.IOException;

@Configuration
public class FirebaseConfig {

    @Value("${delivpro.firebase.credentials-path}")
    private Resource credentialsResource;

    // Feature flag (default: false)
    @Value("${delivpro.firebase.enabled:false}")
    private boolean firebaseEnabled;

    @PostConstruct
    public void initFirebase() throws IOException {

        if (!firebaseEnabled) {
            return;
        }

        if (FirebaseApp.getApps().isEmpty()) {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(
                            credentialsResource.getInputStream()))
                    .build();
            FirebaseApp.initializeApp(options);
        }
    }
}