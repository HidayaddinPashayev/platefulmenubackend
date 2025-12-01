package com.Plateful.Plateful.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.io.InputStream;

@Configuration
@ConditionalOnProperty(prefix = "firebase", name = "enabled", havingValue = "true", matchIfMissing = true)
public class FirebaseConfig {

    private static final Logger logger = LoggerFactory.getLogger(FirebaseConfig.class);
    private final FirebaseProperties firebaseProperties;
    private final ResourceLoader resourceLoader;

    public FirebaseConfig(FirebaseProperties firebaseProperties, ResourceLoader resourceLoader) {
        this.firebaseProperties = firebaseProperties;
        this.resourceLoader = resourceLoader;
    }

    @Bean
    public FirebaseApp firebaseApp() {
        try {
            String dbUrl = firebaseProperties.getDatabase().getUrl();
            String credPath = firebaseProperties.getCredentials().getPath();

            if (dbUrl == null || dbUrl.isBlank()) {
                throw new IllegalStateException("firebase.database.url is missing or blank");
            }

            logger.info("Initializing Firebase with database URL: {}", dbUrl);

            FirebaseOptions options;
            if (credPath != null && !credPath.isBlank()) {
                Resource resource = resourceLoader.getResource(credPath);
                if (!resource.exists()) {
                    resource = resourceLoader.getResource("file:" + credPath);
                }
                if (!resource.exists()) {
                    throw new IllegalStateException("Firebase credentials not found at path: " + credPath);
                }
                try (InputStream serviceAccount = resource.getInputStream()) {
                    options = FirebaseOptions.builder()
                            .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                            .setDatabaseUrl(dbUrl)
                            .build();
                }
            } else {
                options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.getApplicationDefault())
                        .setDatabaseUrl(dbUrl)
                        .build();
            }

            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp app = FirebaseApp.initializeApp(options);
                logger.info("✅ FirebaseApp initialized successfully.");
                return app;
            } else {
                logger.warn("⚠️ FirebaseApp already initialized. Using existing instance.");
                return FirebaseApp.getInstance();
            }
        } catch (IOException e) {
            logger.error("❌ Failed to initialize Firebase: {}", e.getMessage());
            throw new RuntimeException("Failed to initialize Firebase", e);
        }
    }

    @Bean
    public DatabaseReference databaseReference(FirebaseApp firebaseApp) {
        // If you want to use Firebase Emulator locally, uncomment:
        // FirebaseDatabase.getInstance().useEmulator("localhost", 9000);
        DatabaseReference ref = FirebaseDatabase.getInstance(firebaseApp).getReference();
        logger.info("✅ Firebase Database Reference ready.");
        return ref;
    }
}
