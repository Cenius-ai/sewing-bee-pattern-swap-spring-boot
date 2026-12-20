package swap.sewingbee.web.form;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import swap.sewingbee.domain.FabricBundle;
import swap.sewingbee.domain.FibreContent;

import java.math.BigDecimal;

/** Create/edit payload for a fabric remnant bundle. */
public class FabricForm {

    @NotBlank(message = "Give the bundle a title")
    @Size(max = 140, message = "Keep the title under 140 characters")
    private String title = "";

    @NotNull(message = "Pick a fibre content")
    private FibreContent fibreContent = FibreContent.COTTON;

    @NotBlank(message = "Name the dominant colour")
    @Size(max = 40, message = "Keep the colour under 40 characters")
    private String dominantColour = "";

    @NotNull(message = "How many pieces are in the bundle?")
    @Min(value = 1, message = "A bundle holds at least 1 piece")
    @Max(value = 40, message = "A bundle holds at most 40 pieces")
    private Integer pieceCount = 4;

    @NotNull(message = "Give the total length in metres")
    @DecimalMin(value = "0.1", message = "Total length must be at least 0.1 m")
    @DecimalMax(value = "500.0", message = "Total length must be under 500 m")
    private BigDecimal totalLengthMetres = new BigDecimal("2.0");

    @Size(max = 800, message = "Keep the description under 800 characters")
    private String description = "";

    public static FabricForm from(FabricBundle bundle) {
        FabricForm form = new FabricForm();
        form.title = bundle.getTitle();
        form.fibreContent = bundle.getFibreContent();
        form.dominantColour = bundle.getDominantColour();
        form.pieceCount = bundle.getPieceCount();
        form.totalLengthMetres = bundle.getTotalLengthMetres();
        form.description = bundle.getDescription() == null ? "" : bundle.getDescription();
        return form;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public FibreContent getFibreContent() {
        return fibreContent;
    }

    public void setFibreContent(FibreContent fibreContent) {
        this.fibreContent = fibreContent;
    }

    public String getDominantColour() {
        return dominantColour;
    }

    public void setDominantColour(String dominantColour) {
        this.dominantColour = dominantColour;
    }

    public Integer getPieceCount() {
        return pieceCount;
    }

    public void setPieceCount(Integer pieceCount) {
        this.pieceCount = pieceCount;
    }

    public BigDecimal getTotalLengthMetres() {
        return totalLengthMetres;
    }

    public void setTotalLengthMetres(BigDecimal totalLengthMetres) {
        this.totalLengthMetres = totalLengthMetres;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
