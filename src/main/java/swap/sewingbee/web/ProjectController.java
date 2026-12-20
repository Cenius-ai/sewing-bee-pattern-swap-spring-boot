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
import swap.sewingbee.domain.Project;
import swap.sewingbee.domain.ProjectStatus;
import swap.sewingbee.security.CurrentMember;
import swap.sewingbee.service.ProjectService;
import swap.sewingbee.web.form.ProjectForm;

/** Edit and delete the signed-in member's own meeting projects. */
@Controller
public class ProjectController {

    private final ProjectService projects;
    private final CurrentMember currentMember;

    public ProjectController(ProjectService projects, CurrentMember currentMember) {
        this.projects = projects;
        this.currentMember = currentMember;
    }

    @GetMapping("/projects/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Long me = currentMember.principal().orElseThrow().getId();
        Project project = projects.requireOwned(id, me);
        model.addAttribute("form", ProjectForm.from(project));
        model.addAttribute("project", project);
        model.addAttribute("statuses", ProjectStatus.values());
        return "project-form";
    }

    @PostMapping("/projects/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") ProjectForm form,
                         BindingResult binding, Model model, RedirectAttributes redirect) {
        Long me = currentMember.principal().orElseThrow().getId();
        Project project = projects.requireOwned(id, me);
        if (binding.hasErrors()) {
            model.addAttribute("project", project);
            model.addAttribute("statuses", ProjectStatus.values());
            return "project-form";
        }
        projects.update(id, me, form);
        redirect.addFlashAttribute("flash", "“" + form.getTitle().trim() + "” was updated.");
        redirect.addFlashAttribute("flashTone", "success");
        return "redirect:/meetings/" + project.getMeeting().getId();
    }

    @PostMapping("/projects/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        Long me = currentMember.principal().orElseThrow().getId();
        Project project = projects.requireOwned(id, me);
        Long meetingId = project.getMeeting().getId();
        String title = project.getTitle();
        projects.delete(id, me);
        redirect.addFlashAttribute("flash", "“" + title + "” was removed from the meeting.");
        redirect.addFlashAttribute("flashTone", "success");
        return "redirect:/meetings/" + meetingId;
    }
}
