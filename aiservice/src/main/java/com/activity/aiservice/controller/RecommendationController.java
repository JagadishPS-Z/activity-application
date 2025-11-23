package com.activity.aiservice.controller;

import com.activity.aiservice.model.Recommendation;
import com.activity.aiservice.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/recommendations")
public class RecommendationController {
    private final RecommendationService recommendationService;

    @GetMapping("/user/{id}")
    public ResponseEntity<List<Recommendation>> getUserRecommendations(@PathVariable("id") String userId) {
        return ResponseEntity.ok(recommendationService.getRecommendationsByUserId(userId));

    }

    @GetMapping("/activity/{id}")
    public ResponseEntity<Recommendation> getActivityRecommendations(@PathVariable("id") String activityId) {
        return ResponseEntity.ok(recommendationService.getRecommendationsByActivityId(activityId));

    }

}
