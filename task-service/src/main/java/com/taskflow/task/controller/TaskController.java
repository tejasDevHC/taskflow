
package com.taskflow.task.controller;

import com.taskflow.task.dto.*;
import com.taskflow.task.service.TaskService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService)
    {
        this.taskService = taskService;
    }

    // CREATE TASK
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody CreateTaskRequest request, @RequestHeader("X-User-Id") UUID actorId)
    {
        TaskResponse response = taskService.createTask(request, actorId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET TASK
    @GetMapping("/{taskId}")
    public ResponseEntity<TaskResponse> getTask(@PathVariable UUID taskId, HttpServletRequest request)
    {
        System.out.println("Received URL: " + request.getRequestURI());
        System.out.println("Received Header: " + request.getHeader("X-Gateway-Source"));
        return ResponseEntity.ok(taskService.getTask(taskId));
    }

    // GET TASKS BY PROJECT
    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<TaskResponse>> getTasksByProject(@PathVariable UUID projectId)
    {
        return ResponseEntity.ok(
                taskService.getTasksByProject(projectId)
        );
    }

    // ASSIGN USER
    @PostMapping("/{taskId}/assignees")
    public ResponseEntity<TaskResponse> assignUser(@PathVariable UUID taskId, @Valid @RequestBody AssignUserRequest request, @RequestHeader("X-User-Id") UUID actorId)
    {
        return ResponseEntity.ok(taskService.assignUser(taskId, request.userId(), actorId));
    }

    // REMOVE ASSIGNEE
    @DeleteMapping("/{taskId}/assignees/{userId}")
    public ResponseEntity<TaskResponse> removeAssignee(@PathVariable UUID taskId, @PathVariable UUID userId, @RequestHeader("X-User-Id") UUID actorId)
    {
        return ResponseEntity.ok(taskService.removeAssignee(taskId, userId, actorId));
    }

    // UPDATE STATUS
    @PatchMapping("/{taskId}/status")
    public ResponseEntity<TaskResponse> updateTaskStatus(@PathVariable UUID taskId, @Valid @RequestBody UpdateTaskStatusRequest request, @RequestHeader("X-User-Id") UUID actorId)
    {
        return ResponseEntity.ok(taskService.updateTaskStatus(taskId, request.status(), actorId));
    }
}
