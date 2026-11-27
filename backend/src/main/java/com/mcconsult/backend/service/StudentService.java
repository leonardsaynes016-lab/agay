package com.mcconsult.backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.mcconsult.backend.dto.StudentLoginRequest;
import com.mcconsult.backend.dto.StudentRegisterRequest;
import com.mcconsult.backend.dto.StudentResponse;
import com.mcconsult.backend.entity.Student;
import com.mcconsult.backend.repository.StudentRepository;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public StudentResponse register(StudentRegisterRequest request) {
        if (request.fullName() == null || request.fullName().isBlank()
                || request.studentNumber() == null || request.studentNumber().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Please enter your full name and student number.");
        }

        String studentNumber = request.studentNumber().trim();

        if (studentRepository.existsByStudentNumber(studentNumber)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "An account with this student number already exists.");
        }

        Student student = new Student();
        student.setFullName(request.fullName().trim());
        student.setStudentNumber(studentNumber);

        return toResponse(studentRepository.save(student));
    }

    public StudentResponse login(StudentLoginRequest request) {
        if (request.studentNumber() == null || request.studentNumber().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Please enter your student number.");
        }

        Student student = studentRepository.findByStudentNumber(request.studentNumber().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Student number not found. Please register first."));

        return toResponse(student);
    }

    private StudentResponse toResponse(Student s) {
        return new StudentResponse(s.getId(), s.getFullName(), s.getStudentNumber());
    }
}