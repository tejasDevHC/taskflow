
package com.taskflow.userservice.dto.response;

import com.taskflow.userservice.entity.AccountStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class UserAuthDetailsResponse
{
    private UUID userId;
    private String userEmail;
    private String userPasswordHash;
    private AccountStatus userAccountStatus;
}
