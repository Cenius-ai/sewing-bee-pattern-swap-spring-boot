package swap.sewingbee.web.form;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import swap.sewingbee.domain.GarmentType;
import swap.sewingbee.domain.Pattern;
import swap.sewingbee.domain.PatternCondition;

/** Create/edit payload for a dress pattern. */
public class PatternForm {

    @NotBlank(message = "Give the pattern a title")
    @Size(max = 140, message = "Keep the title under 140 characters")
    private String title = "";

    @Size(max = 90, message = "Keep the designer under 90 characters")
    private String designer = "";

    @NotNull(message = "Pick a garment type")
    private GarmentType garmentType = GarmentType.DRESS;

    @NotNull(message = "Enter the smallest size in the envelope")
    @Min(value = 4, message = "Sizes run from 4 to 30")
    @Max(value = 30, message = "Sizes run from 4 to 30")
    private Integer sizeFrom = 10;

    @NotNull(message = "Enter the largest size in the envelope")
    @Min(value = 4, message = "Sizes run from 4 to 30")
    @Max(value = 30, message = "Sizes run from 4 to 30")
    private Integer sizeTo = 18;

    @NotNull(message = "Pick a condition")
    private PatternCondition condition = PatternCondition.GOOD;

    @Size(max = 800, message = "Keep the description under 800 characters")
    private String description = "";

    public static PatternForm from(Pattern pattern) {
        PatternForm form = new PatternForm();
        form.title = pattern.getTitle();
        form.designer = pattern.getDesigner() == null ? "" : pattern.getDesigner();
        form.garmentType = pattern.getGarmentType();
        form.sizeFrom = pattern.getSizeFrom();
        form.sizeTo = pattern.getSizeTo();
        form.condition = pattern.getCondition();
        form.description = pattern.getDescription() == null ? "" : pattern.getDescription();
        return form;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDesigner() {
        return designer;
    }

    public void setDesigner(String designer) {
        this.designer = designer;
    }

    public GarmentType getGarmentType() {
        return garmentType;
    }

    public void setGarmentType(GarmentType garmentType) {
        this.garmentType = garmentType;
    }

    public Integer getSizeFrom() {
        return sizeFrom;
    }

    public void setSizeFrom(Integer sizeFrom) {
        this.sizeFrom = sizeFrom;
    }

    public Integer getSizeTo() {
        return sizeTo;
    }

    public void setSizeTo(Integer sizeTo) {
        this.sizeTo = sizeTo;
    }

    public PatternCondition getCondition() {
        return condition;
    }

    public void setCondition(PatternCondition condition) {
        this.condition = condition;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
