package com.activity.googlefitservice.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Data
@Document(collection = "google_tokens")
public class GoogleToken {
    @Id
    private String id;
    private String userId;
    private String accessToken;
    private String refreshToken;
    private Instant expiresAt; // epoch seconds when token expires
    private List<String> scopes;
}
