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

import java.math.BigDecimal;
import java.time.Instant;

/** A bundle of fabric leftovers a member will post to another member. */
@Entity
@Table(name = "fabric_bundle")
public class FabricBundle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 140)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FibreContent fibreContent;

    @Column(nullable = false, length = 40)
    private String dominantColour;

    @Column(nullable = false)
    private int pieceCount;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal totalLengthMetres;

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

    protected FabricBundle() {
    }

    public FabricBundle(String title, User owner) {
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

    public int getPieceCount() {
        return pieceCount;
    }

    public void setPieceCount(int pieceCount) {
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

    /** "2.4 m" formatted for the dense catalogue rows. */
    public String getLengthLabel() {
        return totalLengthMetres == null
                ? "—"
                : totalLengthMetres.stripTrailingZeros().toPlainString() + " m";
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
