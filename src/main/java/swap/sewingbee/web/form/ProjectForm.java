package swap.sewingbee.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import swap.sewingbee.domain.Project;
import swap.sewingbee.domain.ProjectStatus;

/** Add/edit payload for a meeting project. */
public class ProjectForm {

    @NotBlank(message = "Give the project a title")
    @Size(max = 140, message = "Keep the title under 140 characters")
    private String title = "";

    @Size(max = 140, message = "Keep the pattern name under 140 characters")
    private String patternUsed = "";

    @Size(max = 600, message = "Keep the notes under 600 characters")
    private String notes = "";

    @NotNull(message = "Pick a status")
    private ProjectStatus status = ProjectStatus.PLANNING;

    public static ProjectForm from(Project project) {
        ProjectForm form = new ProjectForm();
        form.title = project.getTitle();
        form.patternUsed = project.getPatternUsed() == null ? "" : project.getPatternUsed();
        form.notes = project.getNotes() == null ? "" : project.getNotes();
        form.status = project.getStatus();
        return form;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPatternUsed() {
        return patternUsed;
    }

    public void setPatternUsed(String patternUsed) {
        this.patternUsed = patternUsed;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }
}
