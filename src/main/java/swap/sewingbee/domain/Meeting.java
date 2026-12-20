package swap.sewingbee.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** A monthly sewing-bee meeting. Meetings are seeded, never created in the UI. */
@Entity
@Table(name = "meeting")
public class Meeting {

    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.UK);
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.UK);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 140)
    private String title;

    @Column(length = 140)
    private String theme;

    @Column(length = 80)
    private String hostName;

    @Column(length = 120)
    private String location;

    @Column(nullable = false)
    private LocalDate meetingDate;

    @Column(length = 800)
    private String description;

    protected Meeting() {
    }

    public Meeting(String title, String theme, String hostName, String location, LocalDate meetingDate,
                   String description) {
        this.title = title;
        this.theme = theme;
        this.hostName = hostName;
        this.location = location;
        this.meetingDate = meetingDate;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getTheme() {
        return theme;
    }

    public String getHostName() {
        return hostName;
    }

    public String getLocation() {
        return location;
    }

    public LocalDate getMeetingDate() {
        return meetingDate;
    }

    public String getDescription() {
        return description;
    }

    public String getMonthLabel() {
        return meetingDate.format(MONTH);
    }

    public String getDateLabel() {
        return meetingDate.format(DAY);
    }
}
