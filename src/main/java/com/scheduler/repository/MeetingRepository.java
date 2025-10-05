package com.scheduler.repository;

import com.scheduler.model.Meeting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MeetingRepository extends JpaRepository<Meeting, Long> {

    @Query("SELECT m FROM Meeting m WHERE " +
            "(m.startTime < :endTime AND m.endTime > :startTime)")
    List<Meeting> findConflictingMeetings(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    List<Meeting> findByOrganizerOrderByStartTimeAsc(String organizer);

    @Query("SELECT m FROM Meeting m WHERE " +
            "m.startTime >= :start AND m.endTime <= :end " +
            "ORDER BY m.startTime ASC")
    List<Meeting> findMeetingsBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}