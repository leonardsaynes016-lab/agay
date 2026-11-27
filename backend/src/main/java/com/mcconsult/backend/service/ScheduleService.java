
package com.mcconsult.backend.service;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.mcconsult.backend.dto.ScheduleRequest;
import com.mcconsult.backend.dto.ScheduleResponse;
import com.mcconsult.backend.entity.Professor;
import com.mcconsult.backend.entity.Schedule;
import com.mcconsult.backend.repository.ProfessorRepository;
import com.mcconsult.backend.repository.ScheduleRepository;

@Service
public class ScheduleService {

    private static final Set<String> DAYS = Set.of(
        "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"
    );

    private static final Set<String> TYPES = Set.of(
        "class", "lunch", "consultation", "free"
    );

    private final ScheduleRepository scheduleRepository;
    private final ProfessorRepository professorRepository;

    public ScheduleService(
        ScheduleRepository scheduleRepository,
        ProfessorRepository professorRepository
    ) {
        this.scheduleRepository = scheduleRepository;
        this.professorRepository = professorRepository;
    }

    public ScheduleResponse create(ScheduleRequest request) {

        if (request == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Request body is required."
            );
        }

        Professor professor = professorRepository.findById(
            request.professorId()
        ).orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "Professor not found."
        ));

        String day = request.day().trim();

        if (!DAYS.contains(day)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Day must be Mon, Tue, Wed, Thu, Fri, Sat or Sun."
            );
        }

        String type = request.type().trim().toLowerCase();

        if (!TYPES.contains(type)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Type must be class, lunch, consultation or free."
            );
        }

        String room = request.room().trim();
        String subject = request.subject().trim();

        if (room.isEmpty() || subject.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Room and subject are required."
            );
        }

        String consult = null;

        if ("consultation".equals(type)) {
            if (request.consult() == null ||
                request.consult().isBlank()) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Consultation status is required."
                );
            }

            consult = request.consult().trim();
        }

        LocalTime start;
        LocalTime end;

        try {
            start = LocalTime.parse(request.start().trim());
            end = LocalTime.parse(request.end().trim());

        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Time must use HH:mm format, for example 08:00."
            );
        }

        if (!end.isAfter(start)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "End time must be after start time."
            );
        }

        List<Schedule> sameDay =
            scheduleRepository.findByProfessorIdAndDayOfWeek(
                professor.getId(), day
            );

        for (Schedule existing : sameDay) {

            boolean overlaps =
                start.isBefore(existing.getEndTime()) &&
                end.isAfter(existing.getStartTime());

            if (overlaps) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This schedule overlaps with an existing schedule."
                );
            }
        }

        Schedule schedule = new Schedule();

        schedule.setProfessor(professor);
        schedule.setDayOfWeek(day);
        schedule.setStartTime(start);
        schedule.setEndTime(end);
        schedule.setRoom(room);
        schedule.setSubject(subject);
        schedule.setType(type);
        schedule.setConsult(consult);

        Schedule saved = scheduleRepository.save(schedule);

        return toResponse(saved);
    }

    public List<ScheduleResponse> getByProfessor(Long professorId) {

        if (!professorRepository.existsById(professorId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Professor not found."
            );
        }

        return scheduleRepository.findByProfessorId(professorId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private ScheduleResponse toResponse(Schedule s) {

        return new ScheduleResponse(
            s.getId(),
            s.getProfessor().getId(),
            s.getProfessor().getFullName(),
            s.getDayOfWeek(),
            s.getStartTime().toString(),
            s.getEndTime().toString(),
            s.getRoom(),
            s.getSubject(),
            s.getType(),
            s.getConsult()
        );
    }
}
