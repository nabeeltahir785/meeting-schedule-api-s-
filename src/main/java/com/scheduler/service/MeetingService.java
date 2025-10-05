package com.scheduler.service;

import com.scheduler.dto.MeetingRequest;
import com.scheduler.dto.MeetingResponse;

import java.time.LocalDate;
import java.util.List;

public interface MeetingService {
    MeetingResponse createMeeting(MeetingRequest request);
    MeetingResponse getMeetingById(Long id);
    List<MeetingResponse> getAllMeetings();
    List<MeetingResponse> getMeetingsByOrganizer(String organizer);
    List<MeetingResponse> getMeetingsByDate(LocalDate date);
    void deleteMeeting(Long id);
}