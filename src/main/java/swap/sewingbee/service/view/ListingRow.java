package swap.sewingbee.service.view;

import swap.sewingbee.domain.ListingStatus;

/** A compact row for "my listings" blocks in the dashboard. */
public class ListingRow {

    private final Long id;
    private final String kind;
    private final String href;
    private final String title;
    private final String meta;
    private final ListingStatus status;
    private final int gist;

    public ListingRow(Long id, String kind, String href, String title, String meta, ListingStatus status, int gist) {
        this.id = id;
        this.kind = kind;
        this.href = href;
        this.title = title;
        this.meta = meta;
        this.status = status;
        this.gist = gist;
    }

    public Long getId() {
        return id;
    }

    public String getKind() {
        return kind;
    }

    public String getHref() {
        return href;
    }

    public String getTitle() {
        return title;
    }

    public String getMeta() {
        return meta;
    }

    public ListingStatus getStatus() {
        return status;
    }

    public int getGist() {
        return gist;
    }

    public boolean isAvailable() {
        return status == ListingStatus.AVAILABLE;
    }
}
