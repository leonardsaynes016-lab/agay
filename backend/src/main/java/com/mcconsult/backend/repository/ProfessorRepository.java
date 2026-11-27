package com.mcconsult.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mcconsult.backend.entity.Professor;

public interface ProfessorRepository extends JpaRepository<Professor, Long> {
    Optional<Professor> findByFullName(String fullName);
    boolean existsByFullName(String fullName);
}