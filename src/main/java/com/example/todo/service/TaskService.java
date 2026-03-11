package com.example.todo.service;

import com.example.todo.dto.TaskDto;
import com.example.todo.dto.TaskRequest;
import com.example.todo.model.Task;
import com.example.todo.model.User;
import com.example.todo.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserService userService;

    public TaskService(TaskRepository taskRepository, UserService userService) {
        this.taskRepository = taskRepository;
        this.userService = userService;
    }

    public List<TaskDto> getTasksForUser(String username) {
        User user = userService.findByUsername(username);
        return taskRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(TaskDto::from).toList();
    }

    @Transactional
    public TaskDto createTask(String username, TaskRequest req) {
        User user = userService.findByUsername(username);
        Task task = new Task();
        task.setTitle(req.title());
        task.setDescription(req.description() != null ? req.description() : "");
        task.setPriority(req.priority() != null ? req.priority() : Task.Priority.MEDIUM);
        task.setUser(user);
        return TaskDto.from(taskRepository.save(task));
    }

    @Transactional
    public Optional<TaskDto> toggleTask(Long id, String username) {
        User user = userService.findByUsername(username);
        return taskRepository.findByIdAndUserId(id, user.getId())
                .map(task -> {
                    task.setCompleted(!task.isCompleted());
                    return TaskDto.from(taskRepository.save(task));
                });
    }

    @Transactional
    public Optional<TaskDto> updateTask(Long id, String username, TaskRequest req) {
        User user = userService.findByUsername(username);
        return taskRepository.findByIdAndUserId(id, user.getId())
                .map(task -> {
                    // Явно обновляем все поля
                    task.setTitle(req.title().trim());
                    task.setDescription(req.description() != null ? req.description().trim() : "");
                    task.setPriority(req.priority() != null ? req.priority() : task.getPriority());
                    Task saved = taskRepository.saveAndFlush(task);
                    return TaskDto.from(saved);
                });
    }

    @Transactional
    public boolean deleteTask(Long id, String username) {
        User user = userService.findByUsername(username);
        return taskRepository.findByIdAndUserId(id, user.getId())
                .map(task -> {
                    taskRepository.delete(task);
                    return true;
                }).orElse(false);
    }
}
