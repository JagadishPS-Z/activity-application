package com.activity.googlefitservice.service;

import com.activity.googlefitservice.dto.ActivityCreateRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActivityForwarderService {

    private final WebClient.Builder webClientBuilder; // load-balanced

    public void forwardToActivityService(List<ActivityCreateRequest> activities,String userId) {
        WebClient client = webClientBuilder.build();
        for (ActivityCreateRequest req : activities) {
            try {
                client.post()
                        .uri("http://localhost:8081/api/activity/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-User-ID",userId)
                        .bodyValue(req)
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();
            } catch (Exception e) {
                log.error("Failed to forward activity for user {}: {}", req.getUserId(), e.getMessage());
            }
        }
    }
}
