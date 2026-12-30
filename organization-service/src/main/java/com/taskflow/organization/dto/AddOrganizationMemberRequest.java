package com.taskflow.organization.dto;

import com.taskflow.organization.entity.OrganizationRole;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AddOrganizationMemberRequest(
        @NotNull UUID userId,
        @NotNull OrganizationRole role
) {
}