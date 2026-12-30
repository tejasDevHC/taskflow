package com.taskflow.userservice.controller;

import com.taskflow.userservice.dto.request.UserRegistrationRequest;
import com.taskflow.userservice.dto.response.UserAuthDetailsResponse;
import com.taskflow.userservice.dto.response.UserResponse;
import com.taskflow.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController
{
    private final UserService userService;

    @Value("${taskflow.security.internal-api-key}")
    private String internalApiKey;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(@Valid @RequestBody UserRegistrationRequest userRegistrationRequest)
    {
        UserResponse userResponse = userService.registerUser(userRegistrationRequest);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userResponse);
    }

    @GetMapping("/internal/auth-details")
    public ResponseEntity<UserAuthDetailsResponse> getUserAuthDetails(@RequestParam String userEmail,
                                                                      @RequestHeader("X-Internal-Service-Key") String providedInternalApiKey)
    {
        userService.validateInternalApiKey(providedInternalApiKey);

        UserAuthDetailsResponse userAuthDetailsResponse = userService.getUserAuthDetails(userEmail);

        return ResponseEntity.ok(userAuthDetailsResponse);
    }
}
