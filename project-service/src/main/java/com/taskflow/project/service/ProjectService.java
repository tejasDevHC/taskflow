package com.taskflow.project.service;

import com.taskflow.project.client.OrganizationClient;
import com.taskflow.project.dto.CreateProjectRequest;
import com.taskflow.project.entity.*;
import com.taskflow.project.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository memberRepository;
    private final OrganizationClient organizationClient;

    public ProjectService(ProjectRepository projectRepository, ProjectMemberRepository memberRepository, OrganizationClient organizationClient)
    {
        this.projectRepository = projectRepository;
        this.memberRepository = memberRepository;
        this.organizationClient = organizationClient;
    }

    // Create project after validating organization access
    @Transactional
    public Project createProject(CreateProjectRequest request, UUID creatorId)
    {
        // Step 1: Ask Organization Service for user's role
        String organizationRole = organizationClient.getMemberRole(request.organizationId(), creatorId);

        // Step 2: Only OWNER or ADMIN can create projects
        if (!"OWNER".equals(organizationRole)
                && !"ADMIN".equals(organizationRole)) {

            throw new RuntimeException("You are not authorized to create projects");
        }

        // Step 3: Create project
        Project project = new Project(request.name(), request.description(), request.organizationId());

        Project savedProject = projectRepository.save(project);

        // Step 4: Make creator the project admin
        ProjectMember creator = new ProjectMember(savedProject, creatorId, ProjectRole.PROJECT_ADMIN);

        memberRepository.save(creator);

        return savedProject;
    }

    // Add a member to a project
    @Transactional
    public ProjectMember addMember(UUID projectId, UUID userId, UUID actorId)
    {
        // Step 1: Find project
        Project project = projectRepository.findById(projectId).orElseThrow(() -> new RuntimeException("Project not found"));

        // Step 2: Only project admin can add members
        ProjectMember actor = memberRepository.findByProjectIdAndUserId(projectId, actorId)
                .orElseThrow(() -> new RuntimeException("You are not a project member")
                );

        if (actor.getRole() != ProjectRole.PROJECT_ADMIN) {
            throw new RuntimeException(
                    "Only project admins can add members"
            );
        }

        // Step 3: Verify that user belongs to the organization
        boolean validOrganizationMember = organizationClient.isMember(project.getOrganizationId(),userId);

        if (!validOrganizationMember) {
            throw new RuntimeException(
                    "User does not belong to this organization"
            );
        }

        // Step 4: Check for duplicate membership
        if (memberRepository.existsByProjectIdAndUserId(projectId, userId))
        {
            throw new RuntimeException(
                    "User is already a project member"
            );
        }

        // Step 5: Save membership
        ProjectMember member = new ProjectMember(project, userId, ProjectRole.MEMBER);

        return memberRepository.save(member);
    }

    public boolean isProjectMember(UUID projectId, UUID userId)
    {
        return memberRepository.existsByProjectIdAndUserId(projectId, userId);
    }

    public List<Project> getProject()
    {
        return projectRepository.findAll();
    }
}