package com.taskflow.userservice.service;

import com.taskflow.userservice.dto.request.UserRegistrationRequest;
import com.taskflow.userservice.dto.response.UserAuthDetailsResponse;
import com.taskflow.userservice.dto.response.UserResponse;
import com.taskflow.userservice.entity.AccountStatus;
import com.taskflow.userservice.entity.User;
import com.taskflow.userservice.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService
{
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${taskflow.security.internal-api-key}")
    private String internalApiKey;

    // 1
    @Transactional
    public UserResponse registerUser(UserRegistrationRequest userRegistrationRequest)
    {
        String userEmail = userRegistrationRequest.getUserEmail().trim().toLowerCase(Locale.ROOT);

        if(userRepository.existsByUserEmail(userEmail))
        {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email is already registered"
            );
        }

        User user = User.builder()
                .userEmail(userEmail)
                .userPasswordHash(passwordEncoder.encode(userRegistrationRequest.getUserPassword()))
                .userFirstName(userRegistrationRequest.getUserFirstName().trim())
                .userLastName(userRegistrationRequest.getUserLastName().trim())
                .userAccountStatus(AccountStatus.ACTIVE)
                .build();

        User savedUser = userRepository.save(user);

        return mapToUserResponse(savedUser);
    }

    // 2
    public UserResponse mapToUserResponse(User user)
    {
        return UserResponse.builder()
                .userId(user.getUserId())
                .userEmail(user.getUserEmail())
                .userFirstName(user.getUserFirstName())
                .userLastName(user.getUserLastName())
                .userAccountStatus(user.getUserAccountStatus())
                .userCreatedAt(user.getUserCreatedAt())
                .build();
    }

    @Transactional
    public UserAuthDetailsResponse getUserAuthDetails(String userEmail)
    {
        String normalizedUserEmail = userEmail
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository.findByUserEmail(normalizedUserEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        return UserAuthDetailsResponse.builder()
                .userId(user.getUserId())
                .userEmail(user.getUserEmail())
                .userPasswordHash(user.getUserPasswordHash())
                .userAccountStatus(user.getUserAccountStatus())
                .build();
    }

    public void validateInternalApiKey(String providedInternalApiKey)
    {
        boolean validApiKey = MessageDigest.isEqual(
                internalApiKey.getBytes(StandardCharsets.UTF_8),
                providedInternalApiKey.getBytes(StandardCharsets.UTF_8)
        );

        if (!validApiKey)
        {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid internal service credentials"
            );
        }
    }
}
