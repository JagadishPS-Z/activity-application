package com.activity.aiservice.service;

import com.activity.aiservice.model.ActivityEntity;
import com.activity.aiservice.model.Recommendation;
import com.activity.aiservice.repository.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityListenerService {
    private final ActivityAIService activityAIService;
    private final RecommendationRepository recommendationRepository;

    @KafkaListener(topics = "${kafka.topic.name}", groupId = "${spring.kafka.consumer.group-id}")
    public void processActivityEvent(ActivityEntity activity) {// Logic to process activity event
        log.info("Processing activity event: {}", activity.getUserId());
        Recommendation recommendation= activityAIService.generateActivityRecommendation(activity);
            recommendationRepository.save(recommendation);
    }
}
