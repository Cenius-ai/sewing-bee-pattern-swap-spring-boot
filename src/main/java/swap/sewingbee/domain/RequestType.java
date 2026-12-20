package swap.sewingbee.domain;

/** Which catalogue a swap request points at. */
public enum RequestType {
    PATTERN("Pattern"),
    FABRIC("Fabric bundle");

    private final String label;

    RequestType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
