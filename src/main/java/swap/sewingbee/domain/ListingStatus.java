package swap.sewingbee.domain;

/** Lifecycle of a listing: patterns and fabric bundles share it. */
public enum ListingStatus {
    AVAILABLE("Available"),
    SWAPPED("Swapped"),
    WITHDRAWN("Withdrawn");

    private final String label;

    ListingStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
