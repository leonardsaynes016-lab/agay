package com.mcconsult.backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.mcconsult.backend.dto.ProfessorLoginRequest;
import com.mcconsult.backend.dto.ProfessorRegisterRequest;
import com.mcconsult.backend.dto.ProfessorResponse;
import com.mcconsult.backend.entity.Professor;
import com.mcconsult.backend.repository.ProfessorRepository;

@Service
public class ProfessorService {

    private final ProfessorRepository professorRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfessorService(ProfessorRepository professorRepository, PasswordEncoder passwordEncoder) {
        this.professorRepository = professorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public ProfessorResponse register(ProfessorRegisterRequest request) {
        if (request.fullName() == null || request.fullName().isBlank()
                || request.password() == null || request.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Please enter your name and password.");
        }

        String fullName = request.fullName().trim();

        if (professorRepository.existsByFullName(fullName)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A professor with this name is already registered.");
        }

        Professor professor = new Professor();
        professor.setFullName(fullName);
        professor.setPassword(passwordEncoder.encode(request.password()));

        return toResponse(professorRepository.save(professor));
    }

    public ProfessorResponse login(ProfessorLoginRequest request) {
        if (request.fullName() == null || request.fullName().isBlank()
                || request.password() == null || request.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Please enter your name and password.");
        }

        Professor professor = professorRepository.findByFullName(request.fullName().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Incorrect name or password."));

        if (!passwordEncoder.matches(request.password(), professor.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Incorrect name or password.");
        }

        return toResponse(professor);
    }

    private ProfessorResponse toResponse(Professor p) {
        return new ProfessorResponse(p.getId(), p.getFullName());
    }
}