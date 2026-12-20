package swap.sewingbee.domain;

/** Garment categories a dress pattern can fall into. */
public enum GarmentType {
    DRESS("Dress"),
    TOP("Top"),
    SKIRT("Skirt"),
    TROUSER("Trouser"),
    COAT("Coat"),
    OTHER("Other");

    private final String label;

    GarmentType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
