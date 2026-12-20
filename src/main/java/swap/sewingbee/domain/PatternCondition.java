package swap.sewingbee.domain;

/** How much life is left in the pattern envelope. */
public enum PatternCondition {
    LIKE_NEW("Like new"),
    GOOD("Good"),
    WELL_LOVED("Well loved");

    private final String label;

    PatternCondition(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
