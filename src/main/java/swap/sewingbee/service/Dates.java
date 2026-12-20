package swap.sewingbee.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/** Human timestamps for the dense lists: "Today", "Yesterday", "4 days ago", "on 3 Oct". */
public final class Dates {

    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("d MMM", Locale.UK);
    private static final DateTimeFormatter LONG = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.UK);

    private Dates() {
    }

    public static String humanize(Instant instant) {
        if (instant == null) {
            return "";
        }
        LocalDate date = instant.atZone(ZoneId.systemDefault()).toLocalDate();
        long days = ChronoUnit.DAYS.between(date, LocalDate.now());
        if (days <= 0) {
            return "today";
        }
        if (days == 1) {
            return "yesterday";
        }
        if (days < 7) {
            return days + " days ago";
        }
        if (date.getYear() == LocalDate.now().getYear()) {
            return "on " + date.format(SHORT);
        }
        return "on " + date.format(LONG);
    }
}
