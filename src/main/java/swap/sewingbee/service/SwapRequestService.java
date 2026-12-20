package swap.sewingbee.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import swap.sewingbee.domain.FabricBundle;
import swap.sewingbee.domain.ListingStatus;
import swap.sewingbee.domain.Pattern;
import swap.sewingbee.domain.RequestStatus;
import swap.sewingbee.domain.RequestType;
import swap.sewingbee.domain.SwapRequest;
import swap.sewingbee.domain.User;
import swap.sewingbee.repository.FabricBundleRepository;
import swap.sewingbee.repository.PatternRepository;
import swap.sewingbee.repository.SwapRequestRepository;
import swap.sewingbee.service.view.RequestRow;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The swap handshake, shared by patterns and fabric bundles.
 *
 * Accepting a request is a single transaction that accepts the winner,
 * auto-declines every other pending request on the same listing and flips the
 * listing to SWAPPED, so two members can never both believe they won.
 */
@Service
public class SwapRequestService {

    private final SwapRequestRepository requests;
    private final PatternRepository patterns;
    private final FabricBundleRepository bundles;

    public SwapRequestService(SwapRequestRepository requests, PatternRepository patterns,
                              FabricBundleRepository bundles) {
        this.requests = requests;
        this.patterns = patterns;
        this.bundles = bundles;
    }

    @Transactional
    public SwapRequest create(RequestType type, Long listingId, User requester, String note) {
        OwnerListing listing = resolve(type, listingId);
        if (listing.owner().getId().equals(requester.getId())) {
            throw new SwapNotAllowedException("You cannot request your own listing.");
        }
        if (listing.status() != ListingStatus.AVAILABLE) {
            throw new SwapNotAllowedException("That listing has already been swapped.");
        }
        boolean alreadyPending = requests.existsByListingTypeAndListingIdAndRequesterIdAndStatus(
                type, listingId, requester.getId(), RequestStatus.PENDING);
        if (alreadyPending) {
            throw new SwapNotAllowedException("You already have a pending request on this listing.");
        }
        String cleanNote = note == null || note.isBlank() ? null : note.trim();
        return requests.save(new SwapRequest(type, listingId, requester, listing.owner(), cleanNote));
    }

    @Transactional
    public SwapRequest accept(Long requestId, Long ownerId) {
        SwapRequest request = requireOwnedBy(requestId, ownerId);
        requirePending(request);
        Instant now = Instant.now();
        request.setStatus(RequestStatus.ACCEPTED);
        request.setRespondedAt(now);
        requests.saveAndFlush(request);

        for (SwapRequest sibling : requests.findByListingTypeAndListingIdAndStatus(
                request.getListingType(), request.getListingId(), RequestStatus.PENDING)) {
            if (!sibling.getId().equals(request.getId())) {
                sibling.setStatus(RequestStatus.DECLINED);
                sibling.setRespondedAt(now);
                requests.save(sibling);
            }
        }
        flipListingToSwapped(request.getListingType(), request.getListingId());
        return request;
    }

    @Transactional
    public SwapRequest decline(Long requestId, Long ownerId) {
        SwapRequest request = requireOwnedBy(requestId, ownerId);
        requirePending(request);
        request.setStatus(RequestStatus.DECLINED);
        request.setRespondedAt(Instant.now());
        return requests.save(request);
    }

    @Transactional
    public SwapRequest withdraw(Long requestId, Long requesterId) {
        SwapRequest request = requests.findWithMembers(requestId);
        if (request == null || !request.getRequester().getId().equals(requesterId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No request with id " + requestId);
        }
        requirePending(request);
        request.setStatus(RequestStatus.WITHDRAWN);
        request.setRespondedAt(Instant.now());
        return requests.save(request);
    }

    @Transactional(readOnly = true)
    public List<RequestRow> incomingRows(Long memberId) {
        return toRows(requests.findIncoming(memberId), true);
    }

    @Transactional(readOnly = true)
    public List<RequestRow> outgoingRows(Long memberId) {
        return toRows(requests.findOutgoing(memberId), false);
    }

    /** How many requests are still waiting on one listing. */
    @Transactional(readOnly = true)
    public long pendingCount(RequestType type, Long listingId) {
        return requests.findByListing(type, listingId).stream()
                .filter(request -> request.getStatus() == RequestStatus.PENDING)
                .count();
    }

    /** The member's most recent request on a listing, if any. */
    @Transactional(readOnly = true)
    public Optional<RequestStatus> latestStatusFor(RequestType type, Long listingId, Long memberId) {
        return requests.findByListing(type, listingId).stream()
                .filter(r -> r.getRequester().getId().equals(memberId))
                .max(Comparator.comparing(SwapRequest::getCreatedAt))
                .map(SwapRequest::getStatus);
    }

    @Transactional(readOnly = true)
    public String listingTitle(RequestType type, Long listingId) {
        if (type == RequestType.PATTERN) {
            return patterns.findById(listingId).map(Pattern::getTitle).orElse("a pattern that has since been removed");
        }
        return bundles.findById(listingId).map(FabricBundle::getTitle).orElse("a bundle that has since been removed");
    }

    private SwapRequest requireOwnedBy(Long requestId, Long ownerId) {
        SwapRequest request = requests.findWithMembers(requestId);
        if (request == null || !request.getOwner().getId().equals(ownerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No request with id " + requestId);
        }
        return request;
    }

    private void requirePending(SwapRequest request) {
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new SwapNotAllowedException(
                    "That request was already " + request.getStatus().getLabel().toLowerCase() + ".");
        }
    }

    private void flipListingToSwapped(RequestType type, Long listingId) {
        if (type == RequestType.PATTERN) {
            patterns.findById(listingId).ifPresent(pattern -> {
                pattern.setStatus(ListingStatus.SWAPPED);
                patterns.save(pattern);
            });
        } else {
            bundles.findById(listingId).ifPresent(bundle -> {
                bundle.setStatus(ListingStatus.SWAPPED);
                bundles.save(bundle);
            });
        }
    }

    private OwnerListing resolve(RequestType type, Long listingId) {
        if (type == RequestType.PATTERN) {
            Pattern pattern = patterns.findWithOwner(listingId);
            if (pattern == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No pattern with id " + listingId);
            }
            return new OwnerListing(pattern.getOwner(), pattern.getStatus());
        }
        FabricBundle bundle = bundles.findWithOwner(listingId);
        if (bundle == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No fabric bundle with id " + listingId);
        }
        return new OwnerListing(bundle.getOwner(), bundle.getStatus());
    }

    /** Resolves listing titles in bulk so the requests page never N+1s. */
    private List<RequestRow> toRows(List<SwapRequest> source, boolean asOwner) {
        Set<Long> patternIds = new HashSet<>();
        Set<Long> bundleIds = new HashSet<>();
        for (SwapRequest request : source) {
            if (request.getListingType() == RequestType.PATTERN) {
                patternIds.add(request.getListingId());
            } else {
                bundleIds.add(request.getListingId());
            }
        }
        Map<Long, String> patternTitles = new HashMap<>();
        for (Pattern pattern : patterns.findAllById(patternIds)) {
            patternTitles.put(pattern.getId(), pattern.getTitle());
        }
        Map<Long, String> bundleTitles = new HashMap<>();
        for (FabricBundle bundle : bundles.findAllById(bundleIds)) {
            bundleTitles.put(bundle.getId(), bundle.getTitle());
        }

        List<RequestRow> rows = new ArrayList<>(source.size());
        for (SwapRequest request : source) {
            boolean isPattern = request.getListingType() == RequestType.PATTERN;
            String title = isPattern
                    ? patternTitles.get(request.getListingId())
                    : bundleTitles.get(request.getListingId());
            String href = title == null
                    ? null
                    : (isPattern ? "/patterns/" : "/fabric/") + request.getListingId();
            User other = asOwner ? request.getRequester() : request.getOwner();
            rows.add(new RequestRow(
                    request.getId(),
                    request.getListingType(),
                    request.getListingId(),
                    title == null ? "A listing that is no longer here" : title,
                    href,
                    other.getDisplayName(),
                    other.getCity(),
                    request.getNote(),
                    request.getStatus(),
                    request.getCreatedAt(),
                    request.getRespondedAt()));
        }
        return rows;
    }

    private record OwnerListing(User owner, ListingStatus status) {
    }
}
