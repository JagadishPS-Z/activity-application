package com.activity.gateway_service.user;

import lombok.Data;

@Data
public class RegisterRequest {

    private String keycloakId;
    private String password;
    private String name;
    private String email;

}
