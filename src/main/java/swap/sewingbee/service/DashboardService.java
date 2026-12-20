package swap.sewingbee.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import swap.sewingbee.domain.FabricBundle;
import swap.sewingbee.domain.ListingStatus;
import swap.sewingbee.domain.Pattern;
import swap.sewingbee.domain.Project;
import swap.sewingbee.service.view.DashboardData;
import swap.sewingbee.service.view.ListingRow;
import swap.sewingbee.service.view.MeetingCard;
import swap.sewingbee.service.view.RequestRow;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Assembles the member home in one pass so the dashboard renders without N+1 queries. */
@Service
public class DashboardService {

    private static final int INBOX_LIMIT = 6;
    private static final int LISTING_LIMIT = 8;

    private final SwapRequestService swapRequests;
    private final PatternService patterns;
    private final FabricService fabrics;
    private final MeetingService meetings;

    public DashboardService(SwapRequestService swapRequests, PatternService patterns, FabricService fabrics,
                            MeetingService meetings) {
        this.swapRequests = swapRequests;
        this.patterns = patterns;
        this.fabrics = fabrics;
        this.meetings = meetings;
    }

    @Transactional(readOnly = true)
    public DashboardData load(Long memberId) {
        List<RequestRow> incoming = swapRequests.incomingRows(memberId).stream()
                .filter(RequestRow::isPending)
                .limit(INBOX_LIMIT)
                .toList();
        List<RequestRow> outgoing = swapRequests.outgoingRows(memberId).stream()
                .limit(INBOX_LIMIT)
                .toList();

        List<ListingRow> listings = new ArrayList<>();
        for (Pattern pattern : patterns.ownedBy(memberId)) {
            listings.add(new ListingRow(
                    pattern.getId(),
                    "Pattern",
                    "/patterns/" + pattern.getId(),
                    pattern.getTitle(),
                    pattern.getGarmentType().getLabel() + " · sizes " + pattern.getSizeRange()
                            + " · " + pattern.getCondition().getLabel(),
                    pattern.getStatus(),
                    SwatchHue.bucketForTitle(pattern.getTitle())));
        }
        for (FabricBundle bundle : fabrics.ownedBy(memberId)) {
            listings.add(new ListingRow(
                    bundle.getId(),
                    "Fabric",
                    "/fabric/" + bundle.getId(),
                    bundle.getTitle(),
                    bundle.getFibreContent().getLabel() + " · " + bundle.getPieceCount() + " pieces · "
                            + bundle.getLengthLabel(),
                    bundle.getStatus(),
                    SwatchHue.bucketForTitle(bundle.getTitle())));
        }
        listings.sort(Comparator
                .comparing((ListingRow row) -> row.getStatus() != ListingStatus.AVAILABLE)
                .thenComparing(ListingRow::getTitle));

        Optional<MeetingCard> nextMeeting = meetings.nextMeeting();
        List<Project> myProjects = nextMeeting
                .map(card -> meetings.projectsFor(card.getMeeting().getId(), memberId))
                .orElseGet(List::of);

        return new DashboardData(incoming, outgoing, listings.stream().limit(LISTING_LIMIT).toList(),
                nextMeeting.orElse(null), myProjects);
    }
}
