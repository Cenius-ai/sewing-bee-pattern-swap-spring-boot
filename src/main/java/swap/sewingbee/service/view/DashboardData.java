package swap.sewingbee.service.view;

import swap.sewingbee.domain.Project;

import java.util.List;

/** Everything the dashboard needs for one member, assembled in one pass. */
public class DashboardData {

    private final List<RequestRow> incoming;
    private final List<RequestRow> outgoing;
    private final List<ListingRow> listings;
    private final MeetingCard nextMeeting;
    private final List<Project> nextMeetingProjects;

    public DashboardData(List<RequestRow> incoming, List<RequestRow> outgoing, List<ListingRow> listings,
                         MeetingCard nextMeeting, List<Project> nextMeetingProjects) {
        this.incoming = incoming;
        this.outgoing = outgoing;
        this.listings = listings;
        this.nextMeeting = nextMeeting;
        this.nextMeetingProjects = nextMeetingProjects;
    }

    public List<RequestRow> getIncoming() {
        return incoming;
    }

    public List<RequestRow> getOutgoing() {
        return outgoing;
    }

    public List<ListingRow> getListings() {
        return listings;
    }

    public MeetingCard getNextMeeting() {
        return nextMeeting;
    }

    public List<Project> getNextMeetingProjects() {
        return nextMeetingProjects;
    }
}
