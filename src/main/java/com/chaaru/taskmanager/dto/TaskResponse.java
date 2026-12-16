package com.chaaru.taskmanager.dto;

import com.chaaru.taskmanager.model.Task;
import com.chaaru.taskmanager.model.TaskPriority;
import com.chaaru.taskmanager.model.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        LocalDate dueDate,
        String ownerUsername,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getOwner() != null ? task.getOwner().getUsername() : null,
                task.getCreatedAt(),
                task.getUpdatedAt());
    }
}
