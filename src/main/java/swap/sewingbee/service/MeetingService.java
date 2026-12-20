package swap.sewingbee.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import swap.sewingbee.domain.Meeting;
import swap.sewingbee.domain.Project;
import swap.sewingbee.repository.MeetingRepository;
import swap.sewingbee.repository.ProjectRepository;
import swap.sewingbee.service.view.MeetingCard;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class MeetingService {

    private final MeetingRepository meetings;
    private final ProjectRepository projects;

    public MeetingService(MeetingRepository meetings, ProjectRepository projects) {
        this.meetings = meetings;
        this.projects = projects;
    }

    /** Meetings newest first, each with the number of projects posted for it. */
    @Transactional(readOnly = true)
    public List<MeetingCard> cards() {
        Map<Long, Long> counts = projectCounts();
        List<MeetingCard> cards = new ArrayList<>();
        for (Meeting meeting : meetings.findAllByOrderByMeetingDateDesc()) {
            cards.add(new MeetingCard(meeting, counts.getOrDefault(meeting.getId(), 0L)));
        }
        return cards;
    }

    /** The next meeting on or after today, falling back to the most recent one. */
    @Transactional(readOnly = true)
    public Optional<MeetingCard> nextMeeting() {
        Optional<Meeting> upcoming = meetings.findFirstByMeetingDateGreaterThanEqualOrderByMeetingDateAsc(LocalDate.now());
        Optional<Meeting> meeting = upcoming.isPresent() ? upcoming : meetings.findFirstByOrderByMeetingDateDesc();
        return meeting.map(m -> new MeetingCard(m, projects.countByMeetingId(m.getId())));
    }

    @Transactional(readOnly = true)
    public Meeting require(Long id) {
        return meetings.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No meeting with id " + id));
    }

    @Transactional(readOnly = true)
    public List<Project> projectsFor(Long meetingId) {
        return projects.findByMeeting(meetingId);
    }

    @Transactional(readOnly = true)
    public List<Project> projectsFor(Long meetingId, Long memberId) {
        return projects.findByMeetingAndMember(meetingId, memberId);
    }

    @Transactional(readOnly = true)
    public long projectCount(Long meetingId) {
        return projects.countByMeetingId(meetingId);
    }

    private Map<Long, Long> projectCounts() {
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : projects.countGroupedByMeeting()) {
            counts.put((Long) row[0], (Long) row[1]);
        }
        return counts;
    }
}
