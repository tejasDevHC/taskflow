package com.taskflow.organization.controller;

import com.taskflow.organization.dto.*;
import com.taskflow.organization.entity.Organization;
import com.taskflow.organization.entity.OrganizationMember;
import com.taskflow.organization.entity.OrganizationRole;
import com.taskflow.organization.service.OrganizationService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
    @RequestMapping("/api/organizations")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService)
    {
        this.organizationService = organizationService;
    }

    // Create organization
    @PostMapping
    public OrganizationResponse createOrganization(@Valid @RequestBody CreateOrganizationRequest request, @RequestHeader("X-User-Id") UUID creatorId)
    {
        Organization organization = organizationService.createOrganization(request, creatorId);

        return new OrganizationResponse(organization.getId(), organization.getName());
    }

    @GetMapping
    public List<Organization> getOrganization()
    {
        return organizationService.getOrganization();
    }

    // Add organization member
    @PostMapping("/{organizationId}/members")
    public String addMember(@PathVariable UUID organizationId, @Valid @RequestBody AddOrganizationMemberRequest request)
    {
        organizationService.addMember(organizationId, request.userId(), request.role());

        return "Member added successfully";
    }

    // Validate organization membership
    @GetMapping("/{organizationId}/members/{userId}")
    public boolean isMember(@PathVariable UUID organizationId, @PathVariable UUID userId)
    {
        return organizationService.isOrganizationMember(organizationId, userId);
    }

    // Get organization member role
    @GetMapping("/{organizationId}/members/{userId}/role")
    public OrganizationRole getMemberRole(@PathVariable UUID organizationId, @PathVariable UUID userId)
    {
        return organizationService.getMemberRole(organizationId, userId);
    }
}