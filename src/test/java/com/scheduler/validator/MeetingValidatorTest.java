package com.scheduler.validator;

import com.scheduler.dto.MeetingRequest;
import com.scheduler.exception.InvalidMeetingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;

class MeetingValidatorTest {

    private MeetingValidator validator;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        validator = new MeetingValidator();
        now = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
    }

    @Test
    void shouldValidateCorrectMeeting() {
        MeetingRequest request = createValidRequest();

        assertThatCode(() -> validator.validate(request))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectMeetingWithEndTimeBeforeStartTime() {
        MeetingRequest request = MeetingRequest.builder()
                .title("Meeting")
                .organizer("john@example.com")
                .startTime(now)
                .endTime(now.minusHours(1))
                .build();

        assertThatThrownBy(() -> validator.validate(request))
                .isInstanceOf(InvalidMeetingException.class)
                .hasMessageContaining("End time must be after start time");
    }

    @Test
    void shouldRejectMeetingWithEqualStartAndEndTime() {
        MeetingRequest request = MeetingRequest.builder()
                .title("Meeting")
                .organizer("john@example.com")
                .startTime(now)
                .endTime(now)
                .build();

        assertThatThrownBy(() -> validator.validate(request))
                .isInstanceOf(InvalidMeetingException.class)
                .hasMessageContaining("End time must be after start time");
    }

    @Test
    void shouldRejectMeetingSpanningMultipleDays() {
        MeetingRequest request = MeetingRequest.builder()
                .title("Meeting")
                .organizer("john@example.com")
                .startTime(now.withHour(23))
                .endTime(now.plusDays(1).withHour(1))
                .build();

        assertThatThrownBy(() -> validator.validate(request))
                .isInstanceOf(InvalidMeetingException.class)
                .hasMessageContaining("cannot span multiple days");
    }

    @Test
    void shouldRejectMeetingExceeding24Hours() {
        MeetingRequest request = MeetingRequest.builder()
                .title("Meeting")
                .organizer("john@example.com")
                .startTime(now)
                .endTime(now.plusHours(25))
                .build();

        assertThatThrownBy(() -> validator.validate(request))
                .isInstanceOf(InvalidMeetingException.class)
                .hasMessageContaining("cannot exceed 24 hours");
    }

    @Test
    void shouldRejectMeetingInThePast() {
        MeetingRequest request = MeetingRequest.builder()
                .title("Meeting")
                .organizer("john@example.com")
                .startTime(LocalDateTime.now().minusHours(1))
                .endTime(LocalDateTime.now().plusHours(1))
                .build();

        assertThatThrownBy(() -> validator.validate(request))
                .isInstanceOf(InvalidMeetingException.class)
                .hasMessageContaining("Cannot schedule meeting in the past");
    }

    @Test
    void shouldAcceptFullDayMeeting() {
        MeetingRequest request = MeetingRequest.builder()
                .title("All Day Meeting")
                .organizer("john@example.com")
                .startTime(now.withHour(0).withMinute(0))
                .endTime(now.withHour(23).withMinute(59))
                .build();

        assertThatCode(() -> validator.validate(request))
                .doesNotThrowAnyException();
    }
}