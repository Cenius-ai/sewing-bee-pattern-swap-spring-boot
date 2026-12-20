package swap.sewingbee.domain;

/** Fibre content of a fabric remnant bundle. */
public enum FibreContent {
    COTTON("Cotton"),
    LINEN("Linen"),
    WOOL("Wool"),
    SILK("Silk"),
    BLEND("Blend"),
    SYNTHETIC("Synthetic");

    private final String label;

    FibreContent(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
