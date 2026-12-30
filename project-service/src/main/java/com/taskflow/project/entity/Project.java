package com.taskflow.project.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    public Project() {
    }

    public Project(String name, String description, UUID organizationId) {
        this.name = name;
        this.description = description;
        this.organizationId = organizationId;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }
}