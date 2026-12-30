
package com.taskflow.task.service;

import com.taskflow.task.client.ProjectClient;
import com.taskflow.task.dto.*;
import com.taskflow.task.entity.Task;
import com.taskflow.task.entity.TaskAssignee;
import com.taskflow.task.enums.TaskStatus;
import com.taskflow.task.repository.TaskAssigneeRepository;
import com.taskflow.task.repository.TaskRepository;

import feign.FeignException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskAssigneeRepository taskAssigneeRepository;
    private final ProjectClient projectClient;

    public TaskService(TaskRepository taskRepository, TaskAssigneeRepository taskAssigneeRepository, ProjectClient projectClient)
    {
        this.taskRepository = taskRepository;
        this.taskAssigneeRepository = taskAssigneeRepository;
        this.projectClient = projectClient;
    }

    // CREATE TASK
    @Transactional
    public TaskResponse createTask(CreateTaskRequest request, UUID actorId)
    {
        validateProjectMembership(request.projectId(), actorId);

        Task task = new Task();

        task.setProjectId(request.projectId());
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setPriority(request.priority());
        task.setCreatedBy(actorId);
        task.setDueDate(request.dueDate());
        task.setStatus(TaskStatus.TODO);

        Task savedTask = taskRepository.save(task);

        return mapToResponse(savedTask);
    }

    // GET ONE TASK
    @Transactional(readOnly = true)
    public TaskResponse getTask(UUID taskId)
    {
        Task task = getActiveTask(taskId);

        return mapToResponse(task);
    }

    // GET ALL TASKS OF A PROJECT
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByProject(UUID projectId)
    {
        return taskRepository
                .findAllByProjectIdAndDeletedAtIsNull(projectId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ASSIGN ONE USER
    @Transactional
    public TaskResponse assignUser(UUID taskId, UUID userId, UUID actorId)
    {
        Task task = getActiveTask(taskId);

        validateProjectMembership(task.getProjectId(), actorId);
        validateProjectMembership(task.getProjectId(), userId);

        boolean alreadyAssigned = taskAssigneeRepository.existsByTask_IdAndUserId(taskId, userId);

        if (alreadyAssigned)
        {
            throw new IllegalStateException("User is already assigned to this task");
        }

        TaskAssignee assignee = new TaskAssignee();

        assignee.setTask(task);
        assignee.setUserId(userId);
        assignee.setAssignedBy(actorId);

        taskAssigneeRepository.save(assignee);

        return mapToResponse(task);
    }

    // REMOVE ONE ASSIGNEE
    @Transactional
    public TaskResponse removeAssignee(UUID taskId, UUID userId, UUID actorId)
    {

        Task task = getActiveTask(taskId);

        validateProjectMembership(task.getProjectId(), actorId);

        TaskAssignee assignee = taskAssigneeRepository.findByTask_IdAndUserId(taskId, userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User is not assigned to this task")
                );

        taskAssigneeRepository.delete(assignee);

        return mapToResponse(task);
    }

    // UPDATE TASK STATUS
    @Transactional
    public TaskResponse updateTaskStatus(UUID taskId, TaskStatus status, UUID actorId)
    {
        Task task = getActiveTask(taskId);

        validateProjectMembership(task.getProjectId(), actorId);

        task.setStatus(status);

        Task updatedTask = taskRepository.save(task);

        return mapToResponse(updatedTask);
    }

    // FETCH ACTIVE TASK
    private Task getActiveTask(UUID taskId)
    {
        return taskRepository.findByIdAndDeletedAtIsNull(taskId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Task not found: " + taskId)
                );
    }

    // VALIDATE PROJECT MEMBERSHIP USING OPENFEIGN
    private void validateProjectMembership(UUID projectId, UUID userId)
    {
        try
        {
            Boolean isMember = projectClient.isProjectMember(projectId, userId);

            if (!Boolean.TRUE.equals(isMember))
            {
                throw new IllegalStateException("User is not a member of this project");
            }

        }
        catch (FeignException exception)
        {
            throw new IllegalStateException("Unable to validate project membership", exception);
        }
    }

    // ENTITY TO RESPONSE DTO MAPPER
    private TaskResponse mapToResponse(Task task)
    {
        List<TaskAssigneeResponse> assignees = taskAssigneeRepository
                        .findAllByTask_Id(task.getId())
                        .stream()
                        .map(assignee -> new TaskAssigneeResponse(
                                assignee.getUserId(),
                                assignee.getAssignedBy(),
                                assignee.getAssignedAt()
                        ))
                        .toList();

        return new TaskResponse(
                task.getId(),
                task.getProjectId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getCreatedBy(),
                task.getDueDate(),
                task.getCreatedAt(),
                task.getUpdatedAt(),
                assignees
        );
    }


}
