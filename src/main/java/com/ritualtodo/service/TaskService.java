package com.ritualtodo.service;

import com.ritualtodo.dto.CreateTaskRequest;
import com.ritualtodo.dto.TaskDTO;
import com.ritualtodo.dto.UpdateTaskRequest;
import com.ritualtodo.entity.*;
import com.ritualtodo.exception.ForbiddenException;
import com.ritualtodo.exception.ResourceNotFoundException;
import com.ritualtodo.repository.TaskRepository;
import com.ritualtodo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    // ─── Default task titles per section ────────────────────────────────────

    private static final Map<Section, List<String>> DEFAULT_TASKS = Map.of(
        Section.MORNING, List.of(
            "Wake up early",
            "Drink water",
            "Exercise / Yoga",
            "Meditation / Prayer",
            "Study / Skill learning"
        ),
        Section.AFTERNOON, List.of(
            "Attend classes",
            "Work on assignments",
            "Project work",
            "Lunch",
            "Short rest"
        ),
        Section.EVENING, List.of(
            "Revision",
            "Practice coding",
            "Physical activity",
            "Reading"
        ),
        Section.NIGHT, List.of(
            "Plan next day",
            "Light reading",
            "Reflection",
            "Sleep early"
        )
    );

    /**
     * Seed exactly 18 default tasks for a new user.
     * Called once at signup — never repeated on login.
     */
    @Transactional
    public void seedDefaultTasks(Long userId, Category category) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        LocalDate today = LocalDate.now();
        List<Task> tasks = new ArrayList<>();

        for (Section section : Section.values()) {
            for (String title : DEFAULT_TASKS.get(section)) {
                tasks.add(Task.builder()
                        .user(user)
                        .title(title)
                        .section(section)
                        .priority(Priority.MEDIUM)
                        .date(today)
                        .isDefault(true)
                        .completed(false)
                        .build());
            }
        }

        taskRepository.saveAll(tasks);
    }

    /** Get tasks for a user, section, and date. Never returns null. */
    public List<TaskDTO> getTasksByUserAndSection(Long userId, Section section, LocalDate date) {
        return taskRepository.findByUserIdAndSectionAndDate(userId, section, date)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /** Create a new task for the authenticated user. */
    @Transactional
    public TaskDTO createTask(Long userId, CreateTaskRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Section section = Section.valueOf(request.section().toUpperCase());
        Priority priority = Priority.valueOf(request.priority().toUpperCase());
        LocalDate date = request.date() != null ? request.date() : LocalDate.now();

        Task task = Task.builder()
                .user(user)
                .title(request.title())
                .section(section)
                .priority(priority)
                .date(date)
                .completed(false)
                .isDefault(false)
                .build();

        return toDTO(taskRepository.save(task));
    }

    /** Partial update — only non-null fields are applied. */
    @Transactional
    public TaskDTO updateTask(Long userId, Long taskId, UpdateTaskRequest request) {
        Task task = assertOwnership(userId, taskId);

        if (request.completed() != null) task.setCompleted(request.completed());
        if (request.title() != null) task.setTitle(request.title());
        if (request.priority() != null) task.setPriority(Priority.valueOf(request.priority().toUpperCase()));
        if (request.date() != null) task.setDate(request.date());

        return toDTO(taskRepository.save(task));
    }

    /** Delete a task — enforces ownership. */
    @Transactional
    public void deleteTask(Long userId, Long taskId) {
        Task task = assertOwnership(userId, taskId);
        taskRepository.delete(task);
    }

    /** Get all tasks for a user on a given date (for dashboard). */
    public List<Task> getAllTasksForDate(Long userId, LocalDate date) {
        return taskRepository.findByUserIdAndDate(userId, date);
    }

    // ─── Helpers ────────────────────────────────────────────────────────────

    /** Verify task exists and belongs to the authenticated user. */
    private Task assertOwnership(Long userId, Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        if (!task.getUser().getId().equals(userId)) {
            throw new ForbiddenException("Access denied");
        }
        return task;
    }

    private TaskDTO toDTO(Task task) {
        return new TaskDTO(
                task.getId(),
                task.getTitle(),
                task.isCompleted(),
                task.getSection().name(),
                task.getPriority().name(),
                task.getDate(),
                task.isDefault()
        );
    }
}
