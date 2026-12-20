package swap.sewingbee.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import swap.sewingbee.domain.Meeting;
import swap.sewingbee.domain.Project;
import swap.sewingbee.domain.User;
import swap.sewingbee.repository.MeetingRepository;
import swap.sewingbee.repository.ProjectRepository;
import swap.sewingbee.web.form.ProjectForm;


@Service
public class ProjectService {

    private final ProjectRepository projects;
    private final MeetingRepository meetings;

    public ProjectService(ProjectRepository projects, MeetingRepository meetings) {
        this.projects = projects;
        this.meetings = meetings;
    }

    @Transactional
    public Project add(Long meetingId, User member, ProjectForm form) {
        Meeting meeting = meetings.findById(meetingId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No meeting with id " + meetingId));
        Project project = new Project(form.getTitle().trim(), meeting, member);
        apply(form, project);
        return projects.save(project);
    }

    @Transactional(readOnly = true)
    public Project requireOwned(Long id, Long memberId) {
        Project project = projects.findWithMember(id);
        if (project == null || !project.getMember().getId().equals(memberId)) {
            // Someone else's project is indistinguishable from a missing one.
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No project with id " + id);
        }
        return project;
    }

    @Transactional
    public Project update(Long id, Long memberId, ProjectForm form) {
        Project project = requireOwned(id, memberId);
        apply(form, project);
        return projects.save(project);
    }

    @Transactional
    public void delete(Long id, Long memberId) {
        Project project = requireOwned(id, memberId);
        projects.delete(project);
    }

    private void apply(ProjectForm form, Project project) {
        project.setTitle(form.getTitle().trim());
        project.setPatternUsed(blankToNull(form.getPatternUsed()));
        project.setNotes(blankToNull(form.getNotes()));
        project.setStatus(form.getStatus());
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
