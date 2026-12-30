package com.taskflow.authservice.controller;

import com.taskflow.authservice.dto.request.AuthLoginRequest;
import com.taskflow.authservice.dto.response.AuthLoginResponse;
import com.taskflow.authservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController
{
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthLoginResponse> loginUser(@Valid @RequestBody AuthLoginRequest authLoginRequest)
    {
        AuthLoginResponse authLoginResponse = authService.loginUser(authLoginRequest);

        return ResponseEntity.ok(authLoginResponse);
    }
}
