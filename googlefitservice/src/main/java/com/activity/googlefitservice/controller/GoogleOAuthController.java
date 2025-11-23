package com.activity.googlefitservice.controller;

import com.activity.googlefitservice.service.GoogleOAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/strava")
@RequiredArgsConstructor
public class GoogleOAuthController {

    private final GoogleOAuthService googleOAuthService;

    @GetMapping("/authorize")
    public ResponseEntity<Void> authorize(@RequestParam String userId) {
        String url = googleOAuthService.buildAuthorizationUrl(userId);
        return ResponseEntity.status(302).header(HttpHeaders.LOCATION, url).build();
    }

    @GetMapping("/callback")
    public Mono<ResponseEntity<Void>> callback(@RequestParam String code, @RequestParam String state) {
        return googleOAuthService.handleAuthorizationCallback(code, state)
        .then(Mono.just(                    ResponseEntity.status(302)
                .header(HttpHeaders.LOCATION, "http://localhost:5173/activities")
                .build()));
    }
}
