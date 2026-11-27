
package com.mcconsult.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ScheduleRequest(

    @NotNull(message = "Professor ID is required")
    Long professorId,

    @NotBlank(message = "Day is required")
    String day,

    @NotBlank(message = "Start time is required")
    String start,

    @NotBlank(message = "End time is required")
    String end,

    @NotBlank(message = "Room is required")
    String room,

    @NotBlank(message = "Subject is required")
    String subject,

    @NotBlank(message = "Schedule type is required")
    String type,

    String consult

) {}
