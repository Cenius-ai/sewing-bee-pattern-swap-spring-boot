package swap.sewingbee.service.view;

import swap.sewingbee.domain.RequestStatus;
import swap.sewingbee.domain.RequestType;
import swap.sewingbee.service.Dates;

import java.time.Instant;

/** One row of the requests inbox, with the listing title already resolved. */
public class RequestRow {

    private final Long id;
    private final RequestType listingType;
    private final Long listingId;
    private final String listingTitle;
    private final String listingHref;
    private final String otherName;
    private final String otherCity;
    private final String note;
    private final RequestStatus status;
    private final Instant createdAt;
    private final Instant respondedAt;

    public RequestRow(Long id, RequestType listingType, Long listingId, String listingTitle, String listingHref,
                      String otherName, String otherCity, String note, RequestStatus status, Instant createdAt,
                      Instant respondedAt) {
        this.id = id;
        this.listingType = listingType;
        this.listingId = listingId;
        this.listingTitle = listingTitle;
        this.listingHref = listingHref;
        this.otherName = otherName;
        this.otherCity = otherCity;
        this.note = note;
        this.status = status;
        this.createdAt = createdAt;
        this.respondedAt = respondedAt;
    }

    public Long getId() {
        return id;
    }

    public RequestType getListingType() {
        return listingType;
    }

    public Long getListingId() {
        return listingId;
    }

    public String getListingTitle() {
        return listingTitle;
    }

    public String getListingHref() {
        return listingHref;
    }

    public String getOtherName() {
        return otherName;
    }

    public String getOtherCity() {
        return otherCity;
    }

    public String getNote() {
        return note;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getRespondedAt() {
        return respondedAt;
    }

    public String getCreatedLabel() {
        return Dates.humanize(createdAt);
    }

    public String getRespondedLabel() {
        return Dates.humanize(respondedAt);
    }

    public boolean isPending() {
        return status == RequestStatus.PENDING;
    }

    public boolean isListingGone() {
        return listingHref == null;
    }
}
