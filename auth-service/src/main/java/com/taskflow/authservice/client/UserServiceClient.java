package com.taskflow.authservice.client;

import com.taskflow.authservice.dto.response.UserAuthDetailsResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "user-service",
        url = "${services.user-service.url}"
)
public interface UserServiceClient
{
    @GetMapping("/api/users/internal/auth-details")
    UserAuthDetailsResponse getUserAuthDetails(
            @RequestParam(value = "userEmail") String userEmail,
            @RequestHeader("X-Internal-Service-Key") String internalServiceKey
    );
}
