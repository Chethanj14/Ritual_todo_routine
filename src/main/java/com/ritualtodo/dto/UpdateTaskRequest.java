package com.ritualtodo.dto;

import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** All fields are optional — only non-null fields are applied (partial update). */
public record UpdateTaskRequest(
    Boolean completed,

    @Size(max = 255, message = "Title must be at most 255 characters")
    String title,

    String priority,

    LocalDate date
) {}
