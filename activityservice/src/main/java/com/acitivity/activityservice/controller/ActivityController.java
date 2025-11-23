package com.acitivity.activityservice.controller;

import com.acitivity.activityservice.models.ActivityEntity;
import com.acitivity.activityservice.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activity")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;

    @GetMapping("/{id}")
    public ResponseEntity<ActivityEntity> getUserById(@PathVariable("id") String id) {
        return ResponseEntity.ok(activityService.getActivityById(id));
    }

    @GetMapping("/all")
    public ResponseEntity<List<ActivityEntity>> getAllUserActivity(@RequestHeader("X-User-ID") String UserId) {
        return ResponseEntity.ok(activityService.getAllUserActivity(UserId));
    }

    @PostMapping("/create")
    public ResponseEntity<ActivityEntity> createActivity(@RequestBody ActivityEntity activity,@RequestHeader("X-User-ID") String UserId) {
        if(activity.getUserId()==null) {
            activity.setUserId(UserId);
        }
        ActivityEntity createdActivity = activityService.createActivity(activity);
        return ResponseEntity.ok(createdActivity);
    }
}
