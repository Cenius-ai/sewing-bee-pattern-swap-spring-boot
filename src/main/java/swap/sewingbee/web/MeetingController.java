package swap.sewingbee.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import swap.sewingbee.domain.Meeting;
import swap.sewingbee.domain.ProjectStatus;
import swap.sewingbee.domain.User;
import swap.sewingbee.security.CurrentMember;
import swap.sewingbee.service.MeetingService;
import swap.sewingbee.service.MemberService;
import swap.sewingbee.service.ProjectService;
import swap.sewingbee.service.view.MeetingCard;
import swap.sewingbee.web.form.ProjectForm;

import java.util.List;

/** Monthly bee meetings and the projects members post for them. */
@Controller
public class MeetingController {

    private final MeetingService meetings;
    private final ProjectService projects;
    private final CurrentMember currentMember;
    private final MemberService members;

    public MeetingController(MeetingService meetings, ProjectService projects, CurrentMember currentMember,
                             MemberService members) {
        this.meetings = meetings;
        this.projects = projects;
        this.currentMember = currentMember;
        this.members = members;
    }

    @GetMapping("/meetings")
    public String list(Model model) {
        List<MeetingCard> cards = meetings.cards();
        model.addAttribute("cards", cards);
        model.addAttribute("nextMeeting", meetings.nextMeeting().orElse(null));
        return "meetings";
    }

    @GetMapping("/meetings/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("form", new ProjectForm());
        return renderDetail(id, model);
    }

    @PostMapping("/meetings/{id}/projects")
    public String addProject(@PathVariable Long id, @Valid @ModelAttribute("form") ProjectForm form,
                             BindingResult binding, Model model, RedirectAttributes redirect) {
        Meeting meeting = meetings.require(id);
        if (binding.hasErrors()) {
            model.addAttribute("formOpen", true);
            return renderDetail(id, model);
        }
        User member = members.require(currentMember.principal().orElseThrow().getId());
        projects.add(meeting.getId(), member, form);
        redirect.addFlashAttribute("flash", "“" + form.getTitle().trim() + "” was added to " + meeting.getTitle() + ".");
        redirect.addFlashAttribute("flashTone", "success");
        return "redirect:/meetings/" + id;
    }

    private String renderDetail(Long id, Model model) {
        Meeting meeting = meetings.require(id);
        Long me = currentMember.principal().map(p -> p.getId()).orElse(null);
        model.addAttribute("meeting", meeting);
        model.addAttribute("projects", meetings.projectsFor(id));
        model.addAttribute("mine", me);
        model.addAttribute("statuses", ProjectStatus.values());
        model.addAttribute("projectCount", meetings.projectCount(id));
        model.addAttribute("myProjectCount", me == null ? 0 : meetings.projectsFor(id, me).size());
        return "meeting-detail";
    }
}
