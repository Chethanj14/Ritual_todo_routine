package com.ritualtodo.controller;

import com.ritualtodo.dto.CreateTaskRequest;
import com.ritualtodo.dto.TaskDTO;
import com.ritualtodo.dto.UpdateTaskRequest;
import com.ritualtodo.entity.Section;
import com.ritualtodo.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /** GET /api/tasks?section=MORNING&date=2024-01-01 */
    @GetMapping
    public ResponseEntity<List<TaskDTO>> getTasks(
            @AuthenticationPrincipal Long userId,
            @RequestParam String section,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        LocalDate queryDate = date != null ? date : LocalDate.now();
        Section sec = Section.valueOf(section.toUpperCase());
        return ResponseEntity.ok(taskService.getTasksByUserAndSection(userId, sec, queryDate));
    }

    /** POST /api/tasks */
    @PostMapping
    public ResponseEntity<TaskDTO> createTask(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody CreateTaskRequest request) {

        TaskDTO task = taskService.createTask(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(task);
    }

    /** PUT /api/tasks/{id} */
    @PutMapping("/{id}")
    public ResponseEntity<TaskDTO> updateTask(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskRequest request) {

        return ResponseEntity.ok(taskService.updateTask(userId, id, request));
    }

    /** DELETE /api/tasks/{id} */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {

        taskService.deleteTask(userId, id);
        return ResponseEntity.noContent().build();
    }
}
