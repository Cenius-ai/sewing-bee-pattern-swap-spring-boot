package swap.sewingbee.domain;

/** Where a member is up to with a bee meeting project. */
public enum ProjectStatus {
    PLANNING("Planning"),
    IN_PROGRESS("In progress"),
    FINISHED("Finished");

    private final String label;

    ProjectStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public String getTone() {
        return switch (this) {
            case PLANNING -> "planning";
            case IN_PROGRESS -> "progress";
            case FINISHED -> "finished";
        };
    }
}
