package com.activity.googlefitservice.service;

import com.activity.googlefitservice.dto.ActivityCreateRequest;
import com.activity.googlefitservice.model.GoogleToken;
import com.activity.googlefitservice.util.ActivityTypeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.core.ParameterizedTypeReference;


import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class GoogleFitService {

    private final GoogleOAuthService googleOAuthService; // now for Strava tokens
    private final WebClient.Builder webClientBuilder;

    @Value("${strava.api.base-url}")
    private String stravaBaseUrl;

    // Fetch activities from Strava within [start, end]
    public List<ActivityCreateRequest> fetchSessions(String userId, Instant start, Instant end) {
        GoogleToken token = googleOAuthService.ensureValidAccessToken(userId);

        WebClient client = webClientBuilder.build();
        // Strava uses page/per_page with date filters like before/after epoch seconds
        long after = start.getEpochSecond();
        long before = end.getEpochSecond();

        int page = 1;
        int perPage = 100;
        List<ActivityCreateRequest> activities = new ArrayList<>();
        while (true) {
            int finalPage = page;
            List<Map<String, Object>> resp = client.get()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("https")
                            .host("www.strava.com")
                            .path("/api/v3/athlete/activities")
                            .queryParam("after", after)
                            .queryParam("before", before)
                            .queryParam("page", finalPage)
                            .queryParam("per_page", perPage)
                            .build())
                    .headers(h -> h.setBearerAuth(token.getAccessToken()))

                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
                     .block();


            if (resp == null || resp.isEmpty()) break;

            for (Map<String, Object> a : resp) {
                try {
                    String type = (String) a.getOrDefault("sport_type", (String) a.getOrDefault("type", ""));
                    String mappedType = ActivityTypeMapper.toActivityType(type);
                    Number movingSec = (Number) a.getOrDefault("moving_time", 0);
                    String startDate = (String) a.getOrDefault("start_date", null); // ISO 8601 UTC
                    LocalDateTime startTime = startDate != null ? LocalDateTime.parse(startDate.replace("Z", "")) : LocalDateTime.ofInstant(Instant.ofEpochSecond(((Number)a.getOrDefault("start_date_local_epoch", 0)).longValue()), ZoneOffset.UTC);

                    ActivityCreateRequest req = new ActivityCreateRequest();
                    req.setUserId(userId);
                    req.setType(mappedType);
                    req.setDuration(Math.max(1, movingSec.intValue() / 60));
                    // Calories not always available. Strava may provide 'calories' or 'kilojoules' (cycling). Use 0 if missing.
                    Number calories = (Number) a.get("calories");
                    if (calories == null) {
                        Number kj = (Number) a.get("kilojoules");
                        calories = kj != null ? Math.round(kj.doubleValue() * 0.239006) : 0; // kJ -> kcal approx
                    }
                    req.setCaloriesBurned(calories != null ? calories.intValue() : 0);
                    req.setStartTime(startTime);
                    activities.add(req);
                } catch (Exception ex) {
                    log.warn("Skipping Strava activity due to parse error: {}", ex.getMessage());
                }
            }

            if (resp.size() < perPage) break; // last page
            page++;
        }
        return activities;
    }
}
