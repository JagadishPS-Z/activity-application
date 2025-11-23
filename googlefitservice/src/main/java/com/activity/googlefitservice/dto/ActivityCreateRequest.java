package com.activity.googlefitservice.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ActivityCreateRequest {
    private String userId;
    // Must match activityservice enum names: RUNNING, WALKING, CYCLING, etc.
    private String type;
    private Integer duration; // minutes
    private Integer caloriesBurned; // optional
    private LocalDateTime startTime; // start time in UTC
}
