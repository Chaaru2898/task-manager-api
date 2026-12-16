package com.chaaru.taskmanager.dto;

import com.chaaru.taskmanager.model.TaskPriority;
import com.chaaru.taskmanager.model.TaskStatus;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 5000) String description,
        TaskStatus status,
        TaskPriority priority,
        @FutureOrPresent(message = "dueDate must be today or in the future") LocalDate dueDate) {
}
