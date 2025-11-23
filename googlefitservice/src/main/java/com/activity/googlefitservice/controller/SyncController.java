package com.activity.googlefitservice.controller;

import com.activity.googlefitservice.dto.ActivityCreateRequest;
import com.activity.googlefitservice.service.ActivityForwarderService;
import com.activity.googlefitservice.service.GoogleFitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@RestController
@RequestMapping("/api/strava")
@RequiredArgsConstructor
public class SyncController {

    private final GoogleFitService googleFitService;
    private final ActivityForwarderService forwarderService;

    @PostMapping("/sync")
    public Mono<List<ActivityCreateRequest>> sync(@RequestParam String userId,
                             @RequestParam(required = false) Long startMillis,
                             @RequestParam(required = false) Long endMillis) {

                final Instant start = startMillis != null ? Instant.ofEpochMilli(startMillis) : Instant.EPOCH; // all-time start
               final Instant end = endMillis != null ? Instant.ofEpochMilli(endMillis) : Instant.now();
        return Mono.fromCallable(() -> googleFitService.fetchSessions(userId, start, end))
                   .subscribeOn(Schedulers.boundedElastic())
                   .flatMap(activities -> Mono.fromRunnable(() -> forwarderService.forwardToActivityService(activities,userId))
                                              .subscribeOn(Schedulers.boundedElastic())
                                              .thenReturn(activities));
    }
}
