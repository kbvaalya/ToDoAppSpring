package com.example.todo.dto;

import com.example.todo.model.Task;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TaskRequest(
        @NotBlank @Size(max = 500) String title,
        @Size(max = 2000) String description,
        Task.Priority priority
) {}
