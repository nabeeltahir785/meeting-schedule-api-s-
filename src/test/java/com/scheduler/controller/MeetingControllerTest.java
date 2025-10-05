package com.scheduler.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scheduler.dto.MeetingRequest;
import com.scheduler.dto.MeetingResponse;
import com.scheduler.exception.InvalidMeetingException;
import com.scheduler.exception.MeetingConflictException;
import com.scheduler.service.MeetingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MeetingController.class)
class MeetingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MeetingService meetingService;

    private MeetingRequest request;
    private MeetingResponse response;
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

        response = MeetingResponse.builder()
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
    void shouldCreateMeeting() throws Exception {
        when(meetingService.createMeeting(any(MeetingRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/meetings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Team Meeting"))
                .andExpect(jsonPath("$.organizer").value("john@example.com"));

        verify(meetingService).createMeeting(any(MeetingRequest.class));
    }

    @Test
    void shouldReturnBadRequestForInvalidMeeting() throws Exception {
        MeetingRequest invalidRequest = MeetingRequest.builder()
                .title("")
                .organizer("john@example.com")
                .startTime(now)
                .endTime(now.plusHours(1))
                .build();

        mockMvc.perform(post("/api/meetings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnConflictWhenMeetingOverlaps() throws Exception {
        when(meetingService.createMeeting(any(MeetingRequest.class)))
                .thenThrow(new MeetingConflictException("Meeting conflicts"));

        mockMvc.perform(post("/api/meetings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Meeting conflicts"));
    }

    @Test
    void shouldGetMeetingById() throws Exception {
        when(meetingService.getMeetingById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/meetings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Team Meeting"));
    }

    @Test
    void shouldReturnNotFoundForNonExistentMeeting() throws Exception {
        when(meetingService.getMeetingById(999L))
                .thenThrow(new InvalidMeetingException("Meeting not found"));

        mockMvc.perform(get("/api/meetings/999"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetAllMeetings() throws Exception {
        when(meetingService.getAllMeetings()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/meetings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Team Meeting"));
    }

    @Test
    void shouldGetMeetingsByOrganizer() throws Exception {
        when(meetingService.getMeetingsByOrganizer("john@example.com"))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/meetings")
                        .param("organizer", "john@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].organizer").value("john@example.com"));
    }

    @Test
    void shouldDeleteMeeting() throws Exception {
        doNothing().when(meetingService).deleteMeeting(1L);

        mockMvc.perform(delete("/api/meetings/1"))
                .andExpect(status().isNoContent());

        verify(meetingService).deleteMeeting(1L);
    }
}