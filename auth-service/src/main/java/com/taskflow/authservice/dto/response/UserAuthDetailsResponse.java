
package com.taskflow.authservice.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class UserAuthDetailsResponse {

    private UUID userId;
    private String userEmail;
    private String userPasswordHash;
    private AccountStatus userAccountStatus;
}
