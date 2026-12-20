package swap.sewingbee.domain;

/** The swap handshake states. */
public enum RequestStatus {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    DECLINED("Declined"),
    WITHDRAWN("Withdrawn");

    private final String label;

    RequestStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** css modifier used by the status badge fragment. */
    public String getTone() {
        return switch (this) {
            case PENDING -> "pending";
            case ACCEPTED -> "accepted";
            case DECLINED -> "declined";
            case WITHDRAWN -> "withdrawn";
        };
    }
}
