package swap.sewingbee.service;

import java.util.Locale;

/**
 * Deterministic cover swatches: the hue comes from the listing title so every
 * card is distinct but stable across renders, and no image upload is needed.
 */
public final class SwatchHue {

    private static final int BUCKETS = 12;

    private SwatchHue() {
    }

    public static int hueFor(String seed) {
        String text = seed == null ? "" : seed.trim().toLowerCase(Locale.UK);
        int hash = 7;
        for (int i = 0; i < text.length(); i++) {
            hash = Math.floorMod(hash * 31 + text.charAt(i), 360);
        }
        return hash;
    }

    /** 0..11 — mapped to a .swatch-N class in app.css. */
    public static int bucketForTitle(String title) {
        return Math.floorMod(hueFor(title) / (360 / BUCKETS), BUCKETS);
    }
}
