package com.mcconsult.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mcconsult.backend.entity.Schedule;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findByProfessorId(Long professorId);
    List<Schedule> findByProfessorIdAndDayOfWeek(Long professorId, String dayOfWeek);
}