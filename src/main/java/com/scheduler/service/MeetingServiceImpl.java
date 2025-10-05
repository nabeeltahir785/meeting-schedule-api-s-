package com.scheduler.service;

import com.scheduler.dto.MeetingRequest;
import com.scheduler.dto.MeetingResponse;
import com.scheduler.exception.InvalidMeetingException;
import com.scheduler.exception.MeetingConflictException;
import com.scheduler.model.Meeting;
import com.scheduler.repository.MeetingRepository;
import com.scheduler.validator.MeetingValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MeetingServiceImpl implements MeetingService {

    private final MeetingRepository repository;
    private final MeetingValidator validator;

    @Override
    @Transactional
    public MeetingResponse createMeeting(MeetingRequest request) {
        validator.validate(request);
        checkForConflicts(request.getStartTime(), request.getEndTime());

        Meeting meeting = Meeting.builder()
                .title(request.getTitle())
                .organizer(request.getOrganizer())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .description(request.getDescription())
                .build();

        Meeting saved = repository.save(meeting);
        return mapToResponse(saved);
    }

    @Override
    public MeetingResponse getMeetingById(Long id) {
        Meeting meeting = repository.findById(id)
                .orElseThrow(() -> new InvalidMeetingException("Meeting not found with id: " + id));
        return mapToResponse(meeting);
    }

    @Override
    public List<MeetingResponse> getAllMeetings() {
        return repository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MeetingResponse> getMeetingsByOrganizer(String organizer) {
        return repository.findByOrganizerOrderByStartTimeAsc(organizer).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MeetingResponse> getMeetingsByDate(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);

        return repository.findMeetingsBetween(start, end).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteMeeting(Long id) {
        if (!repository.existsById(id)) {
            throw new InvalidMeetingException("Meeting not found with id: " + id);
        }
        repository.deleteById(id);
    }

    private void checkForConflicts(LocalDateTime startTime, LocalDateTime endTime) {
        List<Meeting> conflicts = repository.findConflictingMeetings(startTime, endTime);

        if (!conflicts.isEmpty()) {
            String conflictDetails = conflicts.stream()
                    .map(m -> String.format("'%s' (%s - %s)",
                            m.getTitle(),
                            m.getStartTime(),
                            m.getEndTime()))
                    .collect(Collectors.joining(", "));

            throw new MeetingConflictException(
                    "Meeting time conflicts with existing meeting(s): " + conflictDetails);
        }
    }

    private MeetingResponse mapToResponse(Meeting meeting) {
        return MeetingResponse.builder()
                .id(meeting.getId())
                .title(meeting.getTitle())
                .organizer(meeting.getOrganizer())
                .startTime(meeting.getStartTime())
                .endTime(meeting.getEndTime())
                .description(meeting.getDescription())
                .createdAt(meeting.getCreatedAt())
                .build();
    }
}