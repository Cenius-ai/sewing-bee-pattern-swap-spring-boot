package swap.sewingbee.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import swap.sewingbee.domain.GarmentType;
import swap.sewingbee.domain.ListingStatus;
import swap.sewingbee.domain.Pattern;
import swap.sewingbee.domain.RequestStatus;
import swap.sewingbee.domain.RequestType;
import swap.sewingbee.domain.SwapRequest;
import swap.sewingbee.domain.User;
import swap.sewingbee.repository.PatternRepository;
import swap.sewingbee.repository.SwapRequestRepository;
import swap.sewingbee.web.form.PatternForm;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
public class PatternService {

    private static final int CATALOGUE_LIMIT = 60;

    private final PatternRepository patterns;
    private final SwapRequestRepository requests;

    public PatternService(PatternRepository patterns, SwapRequestRepository requests) {
        this.patterns = patterns;
        this.requests = requests;
    }

    /**
     * Catalogue search. A null size means "any size"; a pattern matches a size
     * when its [sizeFrom, sizeTo] range brackets it.
     */
    @Transactional(readOnly = true)
    public List<Pattern> search(Integer size, GarmentType garmentType, String keyword) {
        String needle = keyword == null || keyword.isBlank()
                ? null
                : "%" + keyword.trim().toLowerCase(Locale.UK) + "%";
        return patterns.search(ListingStatus.AVAILABLE, size, garmentType, needle,
                PageRequest.of(0, CATALOGUE_LIMIT));
    }

    @Transactional(readOnly = true)
    public List<Pattern> newest(int limit) {
        return patterns.findByStatusOrderByCreatedAtDesc(ListingStatus.AVAILABLE, PageRequest.of(0, limit));
    }

    @Transactional(readOnly = true)
    public List<Pattern> ownedBy(Long memberId) {
        return patterns.findOwnedBy(memberId);
    }

    @Transactional(readOnly = true)
    public Pattern require(Long id) {
        Pattern pattern = patterns.findWithOwner(id);
        if (pattern == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No pattern with id " + id);
        }
        return pattern;
    }

    @Transactional(readOnly = true)
    public Pattern requireOwned(Long id, Long actorId) {
        Pattern pattern = require(id);
        if (!pattern.getOwner().getId().equals(actorId)) {
            // Another member's pattern is indistinguishable from a missing one.
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No pattern with id " + id);
        }
        return pattern;
    }

    @Transactional
    public Pattern create(PatternForm form, User owner) {
        Pattern pattern = new Pattern(form.getTitle().trim(), owner);
        apply(form, pattern);
        pattern.setStatus(ListingStatus.AVAILABLE);
        pattern.setCreatedAt(Instant.now());
        return patterns.save(pattern);
    }

    @Transactional
    public Pattern update(Long id, PatternForm form, Long actorId) {
        Pattern pattern = requireOwned(id, actorId);
        apply(form, pattern);
        return patterns.save(pattern);
    }

    @Transactional
    public void delete(Long id, Long actorId) {
        Pattern pattern = requireOwned(id, actorId);
        withdrawPendingRequests(pattern.getId());
        patterns.delete(pattern);
    }

    @Transactional(readOnly = true)
    public long availableCount() {
        return patterns.countByStatus(ListingStatus.AVAILABLE);
    }

    private void withdrawPendingRequests(Long patternId) {
        List<SwapRequest> pending = requests.findByListingTypeAndListingIdAndStatus(
                RequestType.PATTERN, patternId, RequestStatus.PENDING);
        Instant now = Instant.now();
        for (SwapRequest request : pending) {
            request.setStatus(RequestStatus.WITHDRAWN);
            request.setRespondedAt(now);
        }
        requests.saveAll(pending);
    }

    private void apply(PatternForm form, Pattern pattern) {
        pattern.setTitle(form.getTitle().trim());
        pattern.setDesigner(blankToNull(form.getDesigner()));
        pattern.setGarmentType(form.getGarmentType());
        pattern.setSizeFrom(form.getSizeFrom());
        pattern.setSizeTo(form.getSizeTo());
        pattern.setCondition(form.getCondition());
        pattern.setDescription(blankToNull(form.getDescription()));
        pattern.setCoverHue(SwatchHue.hueFor(pattern.getTitle()));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
