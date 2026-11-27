
package com.mcconsult.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mcconsult.backend.dto.ScheduleRequest;
import com.mcconsult.backend.dto.ScheduleResponse;
import com.mcconsult.backend.service.ScheduleService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/schedules")
public class ScheduleController {

    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @PostMapping
    public ResponseEntity<ScheduleResponse> create(
        @Valid @RequestBody ScheduleRequest request
    ) {
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(scheduleService.create(request));
    }

    @GetMapping("/professor/{professorId}")
    public ResponseEntity<List<ScheduleResponse>> getByProfessor(
        @PathVariable Long professorId
    ) {
        return ResponseEntity.ok(
            scheduleService.getByProfessor(professorId)
        );
    }
}
