package com.activity.googlefitservice.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "strava")
@Getter
@Setter
public class StravaProperties {
    private OAuth oauth = new OAuth();
    private Api api = new Api();

    @Getter
    @Setter
    public static class OAuth {
        private String clientId;
        private String clientSecret;
        private String redirectUri;
        private List<String> scopes;
    }

    @Getter
    @Setter
    public static class Api {
        private String baseUrl;
    }
}
