package com.activity.googlefitservice.service;

import com.activity.googlefitservice.config.StravaProperties;
import com.activity.googlefitservice.model.GoogleToken;
import com.activity.googlefitservice.repository.GoogleTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class GoogleOAuthService {

    private final GoogleTokenRepository tokenRepository;
    private final WebClient.Builder webClientBuilder;
    private final StravaProperties props;

    private static final String AUTH_URL = "https://www.strava.com/oauth/authorize";
    private static final String TOKEN_URL = "https://www.strava.com/api/v3/oauth/token";

    public String buildAuthorizationUrl(String userId) {
        ensureConfigured();
        List<String> scopes = props.getOauth().getScopes();
        String scopeStr = String.join(",", scopes == null ? List.of() : scopes);
        return AUTH_URL
                + "?response_type=code"
                + "&client_id=" + props.getOauth().getClientId()
                + "&redirect_uri=" + props.getOauth().getRedirectUri()
                + "&scope=" + scopeStr
                + "&approval_prompt=force"
                + "&state=" + userId;
    }

    // Blocking fetch + save, offloaded to boundedElastic to avoid blocking event loop
    public Mono<Void> handleAuthorizationCallback(String code, String stateUserId) {
        ensureConfigured();
        log.info("handleAuthorizationCallback: start userId={}, codePresent={}", stateUserId, (code != null && !code.isBlank()));
        return Mono.fromRunnable(() -> {
            WebClient webClient = webClientBuilder.build();

            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("code", code);
            form.add("client_id", props.getOauth().getClientId());
            form.add("client_secret", props.getOauth().getClientSecret());
            form.add("redirect_uri", props.getOauth().getRedirectUri());
            form.add("grant_type", "authorization_code");

            // BLOCK to fetch token from Strava
            Map<String, Object> tokenResp = webClient.post()
                    .uri(TOKEN_URL)
                    .bodyValue(form)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, resp -> resp.bodyToMono(String.class).flatMap(body -> {
                        log.error("Strava token exchange failed: status={}, body={}", resp.statusCode(), body);
                        return Mono.error(new IllegalStateException("Strava token exchange failed: " + resp.statusCode()));
                    }))
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();

            if (tokenResp == null) {
                throw new IllegalStateException("Strava token exchange returned empty response");
            }

            log.debug("handleAuthorizationCallback: token response keys={} for userId={}", tokenResp.keySet(), stateUserId);

            String accessToken = (String) tokenResp.get("access_token");
            String refreshToken = (String) tokenResp.get("refresh_token");
            Number expiresAt = (Number) tokenResp.get("expires_at");

            if (accessToken == null || accessToken.isBlank()) {
                log.error("Strava token exchange returned no access_token. Response keys: {}", tokenResp.keySet());
                throw new IllegalStateException("No access_token in Strava response");
            }

            // BLOCK to save token in Mongo
            log.debug("handleAuthorizationCallback: preparing to save token for userId={}", stateUserId);
            GoogleToken token = tokenRepository.findByUserId(stateUserId).orElse(new GoogleToken());
            token.setUserId(stateUserId);
            token.setAccessToken(accessToken);
            if (refreshToken != null && !refreshToken.isBlank()) token.setRefreshToken(refreshToken);
            token.setExpiresAt(expiresAt != null
                    ? Instant.ofEpochSecond(expiresAt.longValue())
                    : Instant.now().plusSeconds(3600));
            token.setScopes(props.getOauth().getScopes());
            tokenRepository.save(token);

            log.info("Strava token saved (blocking) for userId={}", stateUserId);
        })
        .subscribeOn(Schedulers.boundedElastic())
        .doOnSubscribe(s -> log.debug("handleAuthorizationCallback: subscribed for userId={}", stateUserId))
        .doOnError(err -> log.error("Callback processing failed for userId={}: {}", stateUserId, err.getMessage()))
        .doOnSuccess(v -> log.debug("handleAuthorizationCallback: completed for userId={}", stateUserId))
        .then();
    }

    // Synchronous method used by sync flow to ensure we have a valid access token
    @SuppressWarnings("unchecked")
    public GoogleToken ensureValidAccessToken(String userId) {
        ensureConfigured();
        GoogleToken token = tokenRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("No Strava token found for user: " + userId));

        if (token.getExpiresAt() != null && token.getExpiresAt().isAfter(Instant.now().plusSeconds(60))) {
            return token;
        }

        WebClient webClient = webClientBuilder.build();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", props.getOauth().getClientId());
        form.add("client_secret", props.getOauth().getClientSecret());
        form.add("grant_type", "refresh_token");
        form.add("refresh_token", token.getRefreshToken());

        Map<String, Object> tokenResp = webClient.post()
                .uri(TOKEN_URL)
                .bodyValue(form)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        String accessToken = (String) tokenResp.get("access_token");
        Number expiresAt = (Number) tokenResp.get("expires_at");
        String newRefresh = (String) tokenResp.get("refresh_token");

        token.setAccessToken(accessToken);
        if (newRefresh != null && !newRefresh.isBlank()) token.setRefreshToken(newRefresh);
        token.setExpiresAt(expiresAt != null
                ? Instant.ofEpochSecond(expiresAt.longValue())
                : Instant.now().plusSeconds(3600));

        return tokenRepository.save(token);
    }

    private void ensureConfigured() {
        boolean ok = notBlank(props.getOauth().getClientId())
                && notBlank(props.getOauth().getClientSecret())
                && notBlank(props.getOauth().getRedirectUri());
        if (!ok) {
            throw new IllegalStateException("Strava OAuth is not configured. Ensure 'strava.oauth.client-id', 'client-secret', 'redirect-uri' and 'scopes' are set via Config Server.");
        }
    }

    private boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }
}