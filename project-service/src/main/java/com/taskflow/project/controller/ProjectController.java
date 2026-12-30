package com.taskflow.project.controller;

import com.taskflow.project.dto.*;
import com.taskflow.project.entity.Project;
import com.taskflow.project.service.ProjectService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService)
    {
        this.projectService = projectService;
    }

    // Create project
    @PostMapping
    public ProjectResponse createProject(@Valid @RequestBody CreateProjectRequest request, @RequestHeader("X-User-Id") UUID creatorId) {

        Project project = projectService.createProject(request, creatorId);

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getOrganizationId()
        );
    }

    // Add project member
    @PostMapping("/{projectId}/members")
    public String addMember(@PathVariable UUID projectId, @Valid @RequestBody AddProjectMemberRequest request, @RequestHeader("X-User-Id") UUID actorId)
    {
        projectService.addMember(projectId, request.userId(), actorId);

        return "Project member added successfully";
    }

    // Validate project membership
    @GetMapping("/{projectId}/members/{userId}")
    public boolean isProjectMember(@PathVariable UUID projectId, @PathVariable UUID userId)
    {
        return projectService.isProjectMember(projectId, userId);
    }

    @GetMapping
    public List<Project> getProject()
    {
        return projectService.getProject();
    }
}