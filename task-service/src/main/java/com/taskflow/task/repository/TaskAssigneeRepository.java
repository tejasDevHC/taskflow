package com.taskflow.task.repository;

import com.taskflow.task.entity.TaskAssignee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskAssigneeRepository extends JpaRepository<TaskAssignee, UUID>
{
    List<TaskAssignee> findAllByTask_Id(UUID taskId);

    Optional<TaskAssignee> findByTask_IdAndUserId(UUID taskId, UUID userId);

    boolean existsByTask_IdAndUserId(UUID taskId, UUID userId);
}
