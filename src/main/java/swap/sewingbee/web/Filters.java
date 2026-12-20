package swap.sewingbee.web;

import java.util.List;
import java.util.Locale;

/** Defensive parsing of optional catalogue filter query parameters. */
final class Filters {

    private Filters() {
    }

    static Integer parseSize(String raw, List<String> notices) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            int value = Integer.parseInt(raw.trim());
            if (value < 4 || value > 30) {
                notices.add("Sizes run from 4 to 30, so the size filter was ignored.");
                return null;
            }
            return value;
        } catch (NumberFormatException ex) {
            notices.add("That size filter was not a number, so it was ignored.");
            return null;
        }
    }

    static <E extends Enum<E>> E parseEnum(Class<E> type, String raw, String label, List<String> notices) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(type, raw.trim().toUpperCase(Locale.UK));
        } catch (IllegalArgumentException ex) {
            notices.add("That " + label + " filter was not recognised, so it was ignored.");
            return null;
        }
    }
}
