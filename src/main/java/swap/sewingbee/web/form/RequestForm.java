package swap.sewingbee.web.form;

import jakarta.validation.constraints.Size;

/** The one-line note attached to a swap request. */
public class RequestForm {

    @Size(max = 400, message = "Keep your note under 400 characters")
    private String note = "";

    private Long listingId;

    private String listingType;

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Long getListingId() {
        return listingId;
    }

    public void setListingId(Long listingId) {
        this.listingId = listingId;
    }

    public String getListingType() {
        return listingType;
    }

    public void setListingType(String listingType) {
        this.listingType = listingType;
    }
}
