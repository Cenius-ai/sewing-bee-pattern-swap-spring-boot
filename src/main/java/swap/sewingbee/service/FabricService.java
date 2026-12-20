package swap.sewingbee.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import swap.sewingbee.domain.FabricBundle;
import swap.sewingbee.domain.FibreContent;
import swap.sewingbee.domain.ListingStatus;
import swap.sewingbee.domain.RequestStatus;
import swap.sewingbee.domain.RequestType;
import swap.sewingbee.domain.SwapRequest;
import swap.sewingbee.domain.User;
import swap.sewingbee.repository.FabricBundleRepository;
import swap.sewingbee.repository.SwapRequestRepository;
import swap.sewingbee.web.form.FabricForm;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
public class FabricService {

    private static final int CATALOGUE_LIMIT = 60;

    private final FabricBundleRepository bundles;
    private final SwapRequestRepository requests;

    public FabricService(FabricBundleRepository bundles, SwapRequestRepository requests) {
        this.bundles = bundles;
        this.requests = requests;
    }

    @Transactional(readOnly = true)
    public List<FabricBundle> search(FibreContent fibre, String colour) {
        String needle = colour == null || colour.isBlank()
                ? null
                : "%" + colour.trim().toLowerCase(Locale.UK) + "%";
        return bundles.search(ListingStatus.AVAILABLE, fibre, needle, PageRequest.of(0, CATALOGUE_LIMIT));
    }

    @Transactional(readOnly = true)
    public List<FabricBundle> newest(int limit) {
        return bundles.findByStatusOrderByCreatedAtDesc(ListingStatus.AVAILABLE, PageRequest.of(0, limit));
    }

    @Transactional(readOnly = true)
    public List<FabricBundle> ownedBy(Long memberId) {
        return bundles.findOwnedBy(memberId);
    }

    @Transactional(readOnly = true)
    public FabricBundle require(Long id) {
        FabricBundle bundle = bundles.findWithOwner(id);
        if (bundle == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No fabric bundle with id " + id);
        }
        return bundle;
    }

    @Transactional(readOnly = true)
    public FabricBundle requireOwned(Long id, Long actorId) {
        FabricBundle bundle = require(id);
        if (!bundle.getOwner().getId().equals(actorId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No fabric bundle with id " + id);
        }
        return bundle;
    }

    @Transactional
    public FabricBundle create(FabricForm form, User owner) {
        FabricBundle bundle = new FabricBundle(form.getTitle().trim(), owner);
        apply(form, bundle);
        bundle.setStatus(ListingStatus.AVAILABLE);
        bundle.setCreatedAt(Instant.now());
        return bundles.save(bundle);
    }

    @Transactional
    public FabricBundle update(Long id, FabricForm form, Long actorId) {
        FabricBundle bundle = requireOwned(id, actorId);
        apply(form, bundle);
        return bundles.save(bundle);
    }

    @Transactional
    public void delete(Long id, Long actorId) {
        FabricBundle bundle = requireOwned(id, actorId);
        withdrawPendingRequests(bundle.getId());
        bundles.delete(bundle);
    }

    @Transactional(readOnly = true)
    public long availableCount() {
        return bundles.countByStatus(ListingStatus.AVAILABLE);
    }

    private void withdrawPendingRequests(Long bundleId) {
        List<SwapRequest> pending = requests.findByListingTypeAndListingIdAndStatus(
                RequestType.FABRIC, bundleId, RequestStatus.PENDING);
        Instant now = Instant.now();
        for (SwapRequest request : pending) {
            request.setStatus(RequestStatus.WITHDRAWN);
            request.setRespondedAt(now);
        }
        requests.saveAll(pending);
    }

    private void apply(FabricForm form, FabricBundle bundle) {
        bundle.setTitle(form.getTitle().trim());
        bundle.setFibreContent(form.getFibreContent());
        bundle.setDominantColour(form.getDominantColour().trim());
        bundle.setPieceCount(form.getPieceCount());
        bundle.setTotalLengthMetres(form.getTotalLengthMetres());
        bundle.setDescription(blankToNull(form.getDescription()));
        bundle.setCoverHue(SwatchHue.hueFor(bundle.getTitle()));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
