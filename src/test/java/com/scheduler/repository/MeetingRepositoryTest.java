package com.scheduler.repository;

import com.scheduler.model.Meeting;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class MeetingRepositoryTest {

    @Autowired
    private MeetingRepository repository;

    @Test
    void shouldFindConflictingMeetings() {
        LocalDateTime now = LocalDateTime.now().plusDays(1);

        Meeting meeting1 = createMeeting("Meeting 1", now, now.plusHours(2));
        repository.save(meeting1);

        List<Meeting> conflicts = repository.findConflictingMeetings(
                now.plusHours(1), now.plusHours(3));

        assertThat(conflicts).hasSize(1);
        assertThat(conflicts.get(0).getTitle()).isEqualTo("Meeting 1");
    }

    @Test
    void shouldNotFindConflictsForNonOverlappingMeetings() {
        LocalDateTime now = LocalDateTime.now().plusDays(1);

        Meeting meeting1 = createMeeting("Meeting 1", now, now.plusHours(1));
        repository.save(meeting1);

        List<Meeting> conflicts = repository.findConflictingMeetings(
                now.plusHours(2), now.plusHours(3));

        assertThat(conflicts).isEmpty();
    }

    @Test
    void shouldFindMeetingsByOrganizer() {
        LocalDateTime now = LocalDateTime.now().plusDays(1);

        Meeting meeting1 = createMeeting("Meeting 1", "john@example.com", now, now.plusHours(1));
        Meeting meeting2 = createMeeting("Meeting 2", "john@example.com", now.plusHours(2), now.plusHours(3));
        Meeting meeting3 = createMeeting("Meeting 3", "jane@example.com", now.plusHours(4), now.plusHours(5));

        repository.saveAll(List.of(meeting1, meeting2, meeting3));

        List<Meeting> johnMeetings = repository.findByOrganizerOrderByStartTimeAsc("john@example.com");

        assertThat(johnMeetings).hasSize(2);
        assertThat(johnMeetings.get(0).getTitle()).isEqualTo("Meeting 1");
    }

    @Test
    void shouldFindMeetingsBetweenDates() {
        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(9).withMinute(0);
        LocalDateTime end = start.withHour(17);

        Meeting meeting1 = createMeeting("Meeting 1", start.withHour(10), start.withHour(11));
        Meeting meeting2 = createMeeting("Meeting 2", start.withHour(14), start.withHour(15));
        Meeting meeting3 = createMeeting("Meeting 3", start.plusDays(1).withHour(10), start.plusDays(1).withHour(11));

        repository.saveAll(List.of(meeting1, meeting2, meeting3));

        List<Meeting> dayMeetings = repository.findMeetingsBetween(start, end);

        assertThat(dayMeetings).hasSize(2);
    }

    private Meeting createMeeting(String title, LocalDateTime start, LocalDateTime end) {
        return createMeeting(title, "organizer@example.com", start, end);
    }

    private Meeting createMeeting(String title, String organizer, LocalDateTime start, LocalDateTime end) {
        return Meeting.builder()
                .title(title)
                .organizer(organizer)
                .startTime(start)
                .endTime(end)
                .description("Test meeting")
                .build();
    }
}