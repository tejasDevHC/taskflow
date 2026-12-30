package com.taskflow.organization.service;

import com.taskflow.organization.dto.CreateOrganizationRequest;
import com.taskflow.organization.entity.Organization;
import com.taskflow.organization.entity.OrganizationMember;
import com.taskflow.organization.entity.OrganizationRole;
import com.taskflow.organization.repository.OrganizationMemberRepository;
import com.taskflow.organization.repository.OrganizationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class OrganizationService
{
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository memberRepository;


    public OrganizationService(OrganizationRepository organizationRepository, OrganizationMemberRepository memberRepository) {
        this.organizationRepository = organizationRepository;
        this.memberRepository = memberRepository;
    }

    public List<Organization> getOrganization()
    {
        return organizationRepository.findAll();
    }
    public Organization createOrganization(CreateOrganizationRequest request, UUID creatorId) {
        Organization organization = new Organization(request.name());

        Organization savedOrganization = organizationRepository.save(organization);

        OrganizationMember owner = new OrganizationMember(savedOrganization, creatorId, OrganizationRole.OWNER);

        memberRepository.save(owner);

        return savedOrganization;
    }

    public OrganizationMember addMember(UUID organizationId, UUID userId, OrganizationRole role) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() ->
                        new RuntimeException("Organization not found")
                );

        if (memberRepository.existsByOrganizationIdAndUserId(organizationId, userId)) {
            throw new RuntimeException(
                    "User is already a member of this organization"
            );
        }

        OrganizationMember member = new OrganizationMember(organization, userId, role);

        return memberRepository.save(member);
    }

    public boolean organizationExists(UUID organizationId)
    {
        return organizationRepository.existsById(organizationId);
    }

    public boolean isOrganizationMember(UUID organizationId, UUID userId)
    {
        return memberRepository.existsByOrganizationIdAndUserId(organizationId, userId);
    }

    public OrganizationRole getMemberRole(UUID organizationId, UUID userId)
    {
        OrganizationMember member = memberRepository.findByOrganizationIdAndUserId(organizationId, userId)
                .orElseThrow(() ->
                        new RuntimeException("Membership not found")
                );

        return member.getRole();
    }
}
