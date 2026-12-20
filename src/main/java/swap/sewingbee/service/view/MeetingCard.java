package swap.sewingbee.service.view;

import swap.sewingbee.domain.Meeting;

/** A meeting plus the project count shown on the meetings list. */
public class MeetingCard {

    private final Meeting meeting;
    private final long projectCount;

    public MeetingCard(Meeting meeting, long projectCount) {
        this.meeting = meeting;
        this.projectCount = projectCount;
    }

    public Meeting getMeeting() {
        return meeting;
    }

    public long getProjectCount() {
        return projectCount;
    }
}
