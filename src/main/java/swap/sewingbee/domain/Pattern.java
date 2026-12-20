package swap.sewingbee.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

/** A dress pattern a member is willing to swap. */
@Entity
@Table(name = "pattern")
public class Pattern {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 140)
    private String title;

    @Column(length = 90)
    private String designer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GarmentType garmentType;

    @Column(nullable = false)
    private int sizeFrom;

    @Column(nullable = false)
    private int sizeTo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PatternCondition condition;

    @Column(length = 800)
    private String description;

    @Column(nullable = false)
    private int coverHue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ListingStatus status = ListingStatus.AVAILABLE;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    protected Pattern() {
    }

    public Pattern(String title, User owner) {
        this.title = title;
        this.owner = owner;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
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

    public int getSizeFrom() {
        return sizeFrom;
    }

    public void setSizeFrom(int sizeFrom) {
        this.sizeFrom = sizeFrom;
    }

    public int getSizeTo() {
        return sizeTo;
    }

    public void setSizeTo(int sizeTo) {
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

    public int getCoverHue() {
        return coverHue;
    }

    public void setCoverHue(int coverHue) {
        this.coverHue = coverHue;
    }

    public ListingStatus getStatus() {
        return status;
    }

    public void setStatus(ListingStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    /** "10 – 18" for the size column. */
    public String getSizeRange() {
        return sizeFrom + " – " + sizeTo;
    }

    /** Deterministic swatch class from the stored cover hue. */
    public String getSwatchClass() {
        return "swatch-" + Math.floorMod(coverHue / 30, 12);
    }

    /** "on 3 Oct" — humanised listing date for the detail page. */
    public String getListedLabel() {
        return swap.sewingbee.service.Dates.humanize(createdAt);
    }
}
