package com.taskflow.authservice.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthLoginResponse {

    private String accessToken;
    private String tokenType;
    private long expiresIn;
}
