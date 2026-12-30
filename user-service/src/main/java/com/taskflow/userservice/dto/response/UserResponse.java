package com.taskflow.userservice.dto.response;

import com.taskflow.userservice.entity.AccountStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class UserResponse
{
    private UUID userId;
    private String userEmail;
    private String userFirstName;
    private String userLastName;
    private AccountStatus userAccountStatus;
    private LocalDateTime userCreatedAt;
}
