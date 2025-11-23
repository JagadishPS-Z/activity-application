package com.acitivity.activityservice.models;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document("activities")
@Data
@RequiredArgsConstructor
public class ActivityEntity {
    @Id
    private String id;
    private String userId;
    private ActivityType type;
    private Integer duration;
    private Integer caloriesBurned;

    @CreatedDate
    private LocalDateTime startTime;
}
