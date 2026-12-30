package com.taskflow.project.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(
        name = "project_members",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"project_id", "user_id"}
                )
        }
)
public class ProjectMember
{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProjectRole role;

    public ProjectMember() {
    }

    public ProjectMember(
            Project project,
            UUID userId,
            ProjectRole role
    ) {
        this.project = project;
        this.userId = userId;
        this.role = role;
    }

    public UUID getId() {
        return id;
    }

    public Project getProject() {
        return project;
    }

    public UUID getUserId() {
        return userId;
    }

    public ProjectRole getRole() {
        return role;
    }
}