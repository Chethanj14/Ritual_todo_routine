package com.ritualtodo.service;

import com.ritualtodo.dto.DashboardDTO;
import com.ritualtodo.dto.SectionStats;
import com.ritualtodo.entity.Section;
import com.ritualtodo.entity.Task;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final TaskService taskService;
    private final GuruAIService guruAIService;

    public DashboardService(TaskService taskService, GuruAIService guruAIService) {
        this.taskService = taskService;
        this.guruAIService = guruAIService;
    }

    /**
     * Build the full dashboard for a user on a given date.
     * Postcondition: sectionStats always contains all four sections.
     */
    public DashboardDTO buildDashboard(Long userId, LocalDate date) {
        List<Task> allTasks = taskService.getAllTasksForDate(userId, date);

        int total = allTasks.size();
        int completed = (int) allTasks.stream().filter(Task::isCompleted).count();
        double rate = total == 0 ? 0.0 : (double) completed / total;

        // Group tasks by section
        Map<Section, List<Task>> bySection = allTasks.stream()
                .collect(Collectors.groupingBy(Task::getSection));

        // Build per-section stats — all four sections always present
        Map<String, SectionStats> sectionStats = new LinkedHashMap<>();
        for (Section section : Section.values()) {
            List<Task> sectionTasks = bySection.getOrDefault(section, Collections.emptyList());
            int sTotal = sectionTasks.size();
            int sCompleted = (int) sectionTasks.stream().filter(Task::isCompleted).count();
            double sRate = sTotal == 0 ? 0.0 : (double) sCompleted / sTotal;
            sectionStats.put(section.name(), new SectionStats(sTotal, sCompleted, sRate));
        }

        return new DashboardDTO(
                guruAIService.getMotivationalQuote(),
                total,
                completed,
                rate,
                guruAIService.getInsight(rate),
                sectionStats
        );
    }
}
