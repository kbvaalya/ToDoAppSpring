package com.example.todo.controller;

import com.example.todo.model.Task;
import com.example.todo.model.User;
import com.example.todo.repository.TaskRepository;
import com.example.todo.repository.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskController(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    private User getUser(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping
    public ResponseEntity<List<TaskDto>> getTasks(@AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        List<TaskDto> tasks = taskRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(TaskDto::from).toList();
        return ResponseEntity.ok(tasks);
    }

    @PostMapping
    public ResponseEntity<TaskDto> createTask(@Valid @RequestBody TaskRequest req,
                                               @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        Task task = new Task();
        task.setTitle(req.title());
        task.setDescription(req.description());
        task.setPriority(req.priority() != null ? req.priority() : Task.Priority.MEDIUM);
        task.setUser(user);
        return ResponseEntity.ok(TaskDto.from(taskRepository.save(task)));
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<TaskDto> toggleTask(@PathVariable Long id,
                                               @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        return taskRepository.findByIdAndUserId(id, user.getId())
                .map(task -> {
                    task.setCompleted(!task.isCompleted());
                    return ResponseEntity.ok(TaskDto.from(taskRepository.save(task)));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskDto> updateTask(@PathVariable Long id,
                                               @Valid @RequestBody TaskRequest req,
                                               @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        return taskRepository.findByIdAndUserId(id, user.getId())
                .map(task -> {
                    task.setTitle(req.title());
                    task.setDescription(req.description());
                    if (req.priority() != null) task.setPriority(req.priority());
                    return ResponseEntity.ok(TaskDto.from(taskRepository.save(task)));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable Long id,
                                         @AuthenticationPrincipal UserDetails userDetails) {
        User user = getUser(userDetails);
        return taskRepository.findByIdAndUserId(id, user.getId())
                .map(task -> {
                    taskRepository.delete(task);
                    return ResponseEntity.ok(Map.of("deleted", true));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    public record TaskRequest(
            @NotBlank @Size(max = 500) String title,
            @Size(max = 2000) String description,
            Task.Priority priority) {}

    public record TaskDto(Long id, String title, String description,
                          boolean completed, Task.Priority priority, String createdAt) {
        public static TaskDto from(Task t) {
            return new TaskDto(t.getId(), t.getTitle(), t.getDescription(),
                    t.isCompleted(), t.getPriority(),
                    t.getCreatedAt() != null ? t.getCreatedAt().toString() : "");
        }
    }
}
