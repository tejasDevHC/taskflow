package com.taskflow.project.client;

import com.taskflow.project.dto.OrganizationRole;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class OrganizationClient {

    private final RestClient organizationRestClient;

    public OrganizationClient(RestClient organizationRestClient)
    {
        this.organizationRestClient = organizationRestClient;
    }

    public String getMemberRole(UUID organizationId, UUID userId)
    {
        ResponseEntity<OrganizationRole> role = organizationRestClient.get()
                .uri("/api/organizations/{organizationId}/members/{userId}/role", organizationId, userId)
                .retrieve()
                .toEntity(OrganizationRole.class);

        return role.getBody().name();
    }

    public boolean isMember(UUID organizationId, UUID userId)
    {
        Boolean result = organizationRestClient.get()
                .uri("/api/organizations/{organizationId}/members/{userId}", organizationId, userId)
                .retrieve()
                .body(Boolean.class);

        return Boolean.TRUE.equals(result);
    }
}