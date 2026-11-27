package com.mcconsult.backend.controller;

import com.mcconsult.backend.dto.StudentLoginRequest;
import com.mcconsult.backend.dto.StudentRegisterRequest;
import com.mcconsult.backend.dto.StudentResponse;
import com.mcconsult.backend.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/student")
public class StudentAuthController {

    private final StudentService studentService;

    public StudentAuthController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping("/register")
    public ResponseEntity<StudentResponse> register(@RequestBody StudentRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<StudentResponse> login(@RequestBody StudentLoginRequest request) {
        return ResponseEntity.ok(studentService.login(request));
    }
}