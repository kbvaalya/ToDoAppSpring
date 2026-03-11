package com.example.todo.dto;

import com.example.todo.model.Task;

public record TaskDto(
        Long id,
        String title,
        String description,
        boolean completed,
        Task.Priority priority,
        String createdAt
) {
    public static TaskDto from(Task t) {
        return new TaskDto(
                t.getId(),
                t.getTitle(),
                t.getDescription(),
                t.isCompleted(),
                t.getPriority(),
                t.getCreatedAt() != null ? t.getCreatedAt().toString() : ""
        );
    }
}
