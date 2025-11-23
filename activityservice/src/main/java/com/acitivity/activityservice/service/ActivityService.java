package com.acitivity.activityservice.service;

import com.acitivity.activityservice.models.ActivityEntity;
import com.acitivity.activityservice.repository.ActivityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActivityService {

    public final ActivityRepository activityRepository;

    private final KafkaTemplate<String, ActivityEntity> kafkaTemplate;
    private final WebClient.Builder webClientBuilder;

    @Value("${kafka.topic.name}")
    private String topic;

    public ActivityEntity getActivityById(String id) {
        return activityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Activity Not Found"));
    }

    public ActivityEntity createActivity(ActivityEntity activity) {
        try {
                Boolean userExists = webClientBuilder.build().get().uri("http://USER-SERVICE/api/user/" + activity.getUserId()+"/validate")
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .block(); // Just to verify if user exists, you can handle the response as needed
            if (!userExists) throw new Exception("User not found for activity");
        }
        catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error validating user for activity: " + e.getMessage());
            throw new RuntimeException("User not found for activity");
        }
        ActivityEntity savedActivity = activityRepository.save(activity);
        kafkaTemplate.send(topic, savedActivity.getUserId(),savedActivity);
        return savedActivity;
    }

    public List<ActivityEntity> getAllUserActivity(String userId) {
        return activityRepository.findByUserId(userId);
    }


}
