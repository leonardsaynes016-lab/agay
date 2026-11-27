package com.mcconsult.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mcconsult.backend.dto.ProfessorLoginRequest;
import com.mcconsult.backend.dto.ProfessorRegisterRequest;
import com.mcconsult.backend.dto.ProfessorResponse;
import com.mcconsult.backend.service.ProfessorService;

@RestController
@RequestMapping("/api/auth/professor")
public class ProfessorAuthController {

    private final ProfessorService professorService;

    public ProfessorAuthController(ProfessorService professorService) {
        this.professorService = professorService;
    }

    @PostMapping("/register")
    public ResponseEntity<ProfessorResponse> register(@RequestBody ProfessorRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(professorService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<ProfessorResponse> login(@RequestBody ProfessorLoginRequest request) {
        return ResponseEntity.ok(professorService.login(request));
    }
}