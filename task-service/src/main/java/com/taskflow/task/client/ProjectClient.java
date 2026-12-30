package com.taskflow.task.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(
        name = "project-service",
        url = "${services.project.url}"
)
public interface ProjectClient
{
    @GetMapping("/api/projects/{projectId}/members/{userId}")
    Boolean isProjectMember(@PathVariable("projectId") UUID projectId,
                            @PathVariable("userId") UUID userId
    );
}
