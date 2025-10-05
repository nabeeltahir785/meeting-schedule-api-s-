package com.scheduler.service;

import com.scheduler.dto.MeetingRequest;
import com.scheduler.dto.MeetingResponse;
import com.scheduler.exception.InvalidMeetingException;
import com.scheduler.exception.MeetingConflictException;
import com.scheduler.model.Meeting;
import com.scheduler.repository.MeetingRepository;
import com.scheduler.validator.MeetingValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MeetingServiceTest {

    @Mock
    private MeetingRepository repository;

    @Mock
    private MeetingValidator validator;

    @InjectMocks
    private MeetingServiceImpl service;

    private MeetingRequest request;
    private Meeting meeting;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);

        request = MeetingRequest.builder()
                .title("Team Meeting")
                .organizer("john@example.com")
                .startTime(now)
                .endTime(now.plusHours(1))
                .description("Weekly sync")
                .build();

        meeting = Meeting.builder()
                .id(1L)
                .title(request.getTitle())
                .organizer(request.getOrganizer())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .description(request.getDescription())
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void shouldCreateMeetingSuccessfully() {
        when(repository.findConflictingMeetings(any(), any())).thenReturn(List.of());
        when(repository.save(any(Meeting.class))).thenReturn(meeting);

        MeetingResponse response = service.createMeeting(request);

        assertThat(response).isNotNull();
        assertThat(response.getTitle()).isEqualTo("Team Meeting");
        assertThat(response.getOrganizer()).isEqualTo("john@example.com");

        verify(validator).validate(request);
        verify(repository).findConflictingMeetings(request.getStartTime(), request.getEndTime());
        verify(repository).save(any(Meeting.class));
    }

    @Test
    void shouldThrowExceptionWhenMeetingConflicts() {
        Meeting existingMeeting = Meeting.builder()
                .id(2L)
                .title("Existing Meeting")
                .startTime(now.plusMinutes(30))
                .endTime(now.plusHours(2))
                .build();

        when(repository.findConflictingMeetings(any(), any())).thenReturn(List.of(existingMeeting));

        assertThatThrownBy(() -> service.createMeeting(request))
                .isInstanceOf(MeetingConflictException.class)
                .hasMessageContaining("conflicts with existing meeting");

        verify(repository, never()).save(any());
    }

    @Test
    void shouldGetMeetingById() {
        when(repository.findById(1L)).thenReturn(Optional.of(meeting));

        MeetingResponse response = service.getMeetingById(1L);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo("Team Meeting");
    }

    @Test
    void shouldThrowExceptionWhenMeetingNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getMeetingById(999L))
                .isInstanceOf(InvalidMeetingException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void shouldGetAllMeetings() {
        when(repository.findAll()).thenReturn(List.of(meeting));

        List<MeetingResponse> meetings = service.getAllMeetings();

        assertThat(meetings).hasSize(1);
        assertThat(meetings.get(0).getTitle()).isEqualTo("Team Meeting");
    }

    @Test
    void shouldGetMeetingsByOrganizer() {
        when(repository.findByOrganizerOrderByStartTimeAsc("john@example.com"))
                .thenReturn(List.of(meeting));

        List<MeetingResponse> meetings = service.getMeetingsByOrganizer("john@example.com");

        assertThat(meetings).hasSize(1);
        assertThat(meetings.get(0).getOrganizer()).isEqualTo("john@example.com");
    }

    @Test
    void shouldDeleteMeeting() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deleteMeeting(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentMeeting() {
        when(repository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> service.deleteMeeting(999L))
                .isInstanceOf(InvalidMeetingException.class)
                .hasMessageContaining("not found");
    }
}