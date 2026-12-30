
package com.taskflow.authservice.service;

import com.taskflow.authservice.client.UserServiceClient;
import com.taskflow.authservice.config.JwtTokenProvider;
import com.taskflow.authservice.dto.request.AuthLoginRequest;
import com.taskflow.authservice.dto.response.AccountStatus;
import com.taskflow.authservice.dto.response.AuthLoginResponse;
import com.taskflow.authservice.dto.response.UserAuthDetailsResponse;

import feign.FeignException;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService
{
    private final UserServiceClient userServiceClient;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Value("${taskflow.security.internal-api-key}")
    private String internalServiceKey;

    @Value("${jwt.access-token-expiration:3600}")
    private long accessTokenExpiration;

    public AuthLoginResponse loginUser(AuthLoginRequest authLoginRequest)
    {
        String userEmail = authLoginRequest
                .getUserEmail()
                .trim()
                .toLowerCase();

        UserAuthDetailsResponse userAuthDetailsResponse;

        System.out.println("Calling User Service at: " + userServiceClient.getClass().getName());

        try {
            userAuthDetailsResponse = userServiceClient.getUserAuthDetails(userEmail, internalServiceKey);
        }
        catch (FeignException.NotFound exception)
        {
            throw invalidCredentials();
        }

        if (userAuthDetailsResponse.getUserAccountStatus() != AccountStatus.ACTIVE)
        {
            throw invalidCredentials();
        }

        boolean validPassword = passwordEncoder.matches(
                authLoginRequest.getUserPassword(),
                userAuthDetailsResponse.getUserPasswordHash()
        );

        if (!validPassword)
        {
            throw invalidCredentials();
        }

        Instant issuedAt = Instant.now();
        Instant expiration = issuedAt.plusSeconds(accessTokenExpiration);

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userAuthDetailsResponse.getUserId().toString());

        String accessToken = jwtTokenProvider.signToken(
                claims,
                userEmail,
                Date.from(issuedAt),
                Date.from(expiration)
        );

        return AuthLoginResponse.builder()
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresIn(accessTokenExpiration)
                .build();
    }

    private ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
        );
    }
}
