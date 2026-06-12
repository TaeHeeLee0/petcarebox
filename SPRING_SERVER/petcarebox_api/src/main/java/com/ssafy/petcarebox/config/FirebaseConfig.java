package com.ssafy.petcarebox.config;

import com.google.auth.oauth2.GoogleCredentials; // ✅ 빨간줄 없어야 함
import com.google.firebase.FirebaseApp;         // ✅ 빨간줄 없어야 함
import com.google.firebase.FirebaseOptions;     // ✅ 빨간줄 없어야 함
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.InputStream;

@Configuration
public class FirebaseConfig {

    @Value("${firebase.service-account}")
    private Resource serviceAccount;

    @PostConstruct
    public void init() throws Exception {
        if (!FirebaseApp.getApps().isEmpty()) return;

        try (InputStream is = serviceAccount.getInputStream()) {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(is))
                    .build();
            FirebaseApp.initializeApp(options);
        }
    }
}
