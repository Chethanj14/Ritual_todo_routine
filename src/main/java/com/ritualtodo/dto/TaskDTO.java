package com.ritualtodo.dto;

import java.time.LocalDate;

public record TaskDTO(
    Long id,
    String title,
    boolean completed,
    String section,
    String priority,
    LocalDate date,
    boolean isDefault
) {}
