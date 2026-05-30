package com.ritualtodo.dto;

import java.util.Map;

public record DashboardDTO(
    String quote,
    int totalTasks,
    int completedTasks,
    double completionRate,
    String guruInsight,
    Map<String, SectionStats> sectionStats
) {}
