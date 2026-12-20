package swap.sewingbee;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import swap.sewingbee.domain.Meeting;
import swap.sewingbee.domain.Project;
import swap.sewingbee.domain.ProjectStatus;
import swap.sewingbee.repository.MeetingRepository;
import swap.sewingbee.repository.ProjectRepository;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** F6 / T14 / T15: meetings list, meeting detail and member-owned projects. */
class MeetingProjectTest extends WebTestSupport {

    @Autowired
    private MeetingRepository meetings;
    @Autowired
    private ProjectRepository projects;

    private Meeting nextMeeting() {
        return meetings.findFirstByMeetingDateGreaterThanEqualOrderByMeetingDateAsc(LocalDate.now())
                .orElseThrow();
    }

    @Test
    void meetingsListShowsDatesThemesHostsAndProjectCounts() throws Exception {
        mockMvc.perform(get("/meetings"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Monthly bee meetings")))
                .andExpect(content().string(containsString("French seams")))
                .andExpect(content().string(containsString("projects")));
    }

    @Test
    void meetingDetailListsProjectsWithTheirMembers() throws Exception {
        Meeting meeting = nextMeeting();
        mockMvc.perform(get("/meetings/" + meeting.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Liberty lawn camisole")))
                .andExpect(content().string(containsString("Cenius Demo")));
    }

    @Test
    void addingAProjectAttributesItToTheMemberAndRaisesTheCount() throws Exception {
        Meeting meeting = nextMeeting();
        long before = projects.countByMeetingId(meeting.getId());
        MockHttpSession session = login("rosie.hallett@example.com", "sewingbee");

        mockMvc.perform(post("/meetings/" + meeting.getId() + "/projects").session(session).with(csrf())
                        .param("title", "Corduroy pinafore toile")
                        .param("patternUsed", "Tilly and the Buttons Coco")
                        .param("notes", "Second toile, shorter bodice.")
                        .param("status", "IN_PROGRESS"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/meetings/" + meeting.getId()));

        Project created = projects.findByMeeting(meeting.getId()).stream()
                .filter(p -> p.getTitle().equals("Corduroy pinafore toile"))
                .findFirst().orElseThrow();
        assertThat(created.getMember().getDisplayName()).isEqualTo("Rosie Hallett");
        assertThat(created.getStatus()).isEqualTo(ProjectStatus.IN_PROGRESS);
        assertThat(projects.countByMeetingId(meeting.getId())).isEqualTo(before + 1);

        mockMvc.perform(get("/meetings/" + meeting.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Corduroy pinafore toile")))
                .andExpect(content().string(containsString("Rosie Hallett")));
    }

    @Test
    void editAndDeleteControlsAppearOnlyForYourOwnProject() throws Exception {
        Meeting meeting = nextMeeting();
        MockHttpSession rosie = login("rosie.hallett@example.com", "sewingbee");
        mockMvc.perform(post("/meetings/" + meeting.getId() + "/projects").session(rosie).with(csrf())
                        .param("title", "Ownership check jacket")
                        .param("status", "PLANNING"))
                .andExpect(status().is3xxRedirection());

        Project project = projects.findByMeeting(meeting.getId()).stream()
                .filter(p -> p.getTitle().equals("Ownership check jacket"))
                .findFirst().orElseThrow();

        mockMvc.perform(get("/meetings/" + meeting.getId()).session(rosie))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/projects/" + project.getId() + "/edit")));

        MockHttpSession tom = login("tom.whitlock@example.com", "sewingbee");
        mockMvc.perform(get("/meetings/" + meeting.getId()).session(tom))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("/projects/" + project.getId() + "/edit"))));

        mockMvc.perform(get("/projects/" + project.getId() + "/edit").session(tom))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/projects/" + project.getId()).session(tom).with(csrf())
                        .param("title", "Someone else's title")
                        .param("status", "FINISHED"))
                .andExpect(status().isNotFound());
    }

    @Test
    void aMemberCanFinishAndThenDeleteTheirOwnProject() throws Exception {
        Meeting meeting = nextMeeting();
        MockHttpSession rosie = login("rosie.hallett@example.com", "sewingbee");
        mockMvc.perform(post("/meetings/" + meeting.getId() + "/projects").session(rosie).with(csrf())
                        .param("title", "Lifecycle waistcoat")
                        .param("status", "IN_PROGRESS"))
                .andExpect(status().is3xxRedirection());

        Project project = projects.findByMeeting(meeting.getId()).stream()
                .filter(p -> p.getTitle().equals("Lifecycle waistcoat"))
                .findFirst().orElseThrow();

        mockMvc.perform(post("/projects/" + project.getId()).session(rosie).with(csrf())
                        .param("title", "Lifecycle waistcoat")
                        .param("patternUsed", "Vogue V8987")
                        .param("status", "FINISHED"))
                .andExpect(status().is3xxRedirection());

        assertThat(projects.findById(project.getId()).orElseThrow().getStatus())
                .isEqualTo(ProjectStatus.FINISHED);
        mockMvc.perform(get("/meetings/" + meeting.getId()).session(rosie))
                .andExpect(content().string(containsString("Finished")));

        long before = projects.countByMeetingId(meeting.getId());
        mockMvc.perform(post("/projects/" + project.getId() + "/delete").session(rosie).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/meetings/" + meeting.getId()));

        assertThat(projects.findById(project.getId())).isEmpty();
        assertThat(projects.countByMeetingId(meeting.getId())).isEqualTo(before - 1);
        mockMvc.perform(get("/meetings/" + meeting.getId()))
                .andExpect(content().string(not(containsString("Lifecycle waistcoat"))));
    }

    @Test
    void dashboardShowsTheNextMeetingWithYourProjects() throws Exception {
        MockHttpSession session = loginAsCenius();
        mockMvc.perform(get("/dashboard").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Next bee meeting")))
                .andExpect(content().string(containsString("French seams &amp; rolled hems")))
                .andExpect(content().string(containsString("Liberty lawn camisole")));
    }
}
