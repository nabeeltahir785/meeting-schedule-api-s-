package com.scheduler.validator;

import com.scheduler.dto.MeetingRequest;
import com.scheduler.exception.InvalidMeetingException;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class MeetingValidator {

    private static final int MAX_MEETING_HOURS = 24;

    public void validate(MeetingRequest request) {
        validateTimeOrder(request);
        validateSameDay(request);
        validateDuration(request);
        validateNotInPast(request);
    }

    private void validateTimeOrder(MeetingRequest request) {
        if (request.getEndTime().isBefore(request.getStartTime()) ||
                request.getEndTime().isEqual(request.getStartTime())) {
            throw new InvalidMeetingException("End time must be after start time");
        }
    }

    private void validateSameDay(MeetingRequest request) {
        LocalDate startDate = request.getStartTime().toLocalDate();
        LocalDate endDate = request.getEndTime().toLocalDate();

        if (!startDate.isEqual(endDate)) {
            throw new InvalidMeetingException("Meeting cannot span multiple days");
        }
    }

    private void validateDuration(MeetingRequest request) {
        Duration duration = Duration.between(request.getStartTime(), request.getEndTime());
        long hours = duration.toHours();

        if (hours > MAX_MEETING_HOURS) {
            throw new InvalidMeetingException("Meeting duration cannot exceed 24 hours");
        }
    }

    private void validateNotInPast(MeetingRequest request) {
        if (request.getStartTime().isBefore(java.time.LocalDateTime.now())) {
            throw new InvalidMeetingException("Cannot schedule meeting in the past");
        }
    }
}