
package com.mcconsult.backend.dto;

public record ScheduleResponse(
    Long id,
    Long professorId,
    String professorName,
    String day,
    String start,
    String end,
    String room,
    String subject,
    String type,
    String consult
) {}
