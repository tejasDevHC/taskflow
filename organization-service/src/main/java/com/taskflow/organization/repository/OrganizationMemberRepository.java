package com.taskflow.organization.repository;

import com.taskflow.organization.entity.OrganizationMember;
import com.taskflow.organization.entity.OrganizationRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OrganizationMemberRepository
        extends JpaRepository<OrganizationMember, UUID> {

    boolean existsByOrganizationIdAndUserId(
            UUID organizationId,
            UUID userId
    );

    Optional<OrganizationMember> findByOrganizationIdAndUserId(
            UUID organizationId,
            UUID userId
    );

    boolean existsByOrganizationIdAndUserIdAndRole(
            UUID organizationId,
            UUID userId,
            OrganizationRole role
    );
}