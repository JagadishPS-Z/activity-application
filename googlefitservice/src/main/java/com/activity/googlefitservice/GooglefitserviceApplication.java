package com.activity.googlefitservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class GooglefitserviceApplication {
    public static void main(String[] args) {
        SpringApplication.run(GooglefitserviceApplication.class, args);
    }
}
