package swap.sewingbee;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import swap.sewingbee.domain.FabricBundle;
import swap.sewingbee.domain.FibreContent;
import swap.sewingbee.domain.ListingStatus;
import swap.sewingbee.domain.Pattern;
import swap.sewingbee.domain.PatternCondition;
import swap.sewingbee.domain.RequestStatus;
import swap.sewingbee.domain.RequestType;
import swap.sewingbee.domain.SwapRequest;
import swap.sewingbee.repository.PatternRepository;
import swap.sewingbee.repository.FabricBundleRepository;
import swap.sewingbee.repository.SwapRequestRepository;
import swap.sewingbee.service.PatternService;
import swap.sewingbee.service.SwapNotAllowedException;
import swap.sewingbee.service.SwapRequestService;
import swap.sewingbee.web.form.PatternForm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** F4 / T9 / T10: the request → accept / decline / withdraw handshake. */
class SwapLifecycleTest extends WebTestSupport {

    @Autowired
    private PatternService patterns;
    @Autowired
    private SwapRequestService swapRequests;
    @Autowired
    private PatternRepository patternRepository;
    @Autowired
    private SwapRequestRepository requestRepository;
    @Autowired
    private FabricBundleRepository fabricRepository;

    private Pattern newPatternFor(String ownerEmail, String title) {
        PatternForm form = new PatternForm();
        form.setTitle(title);
        form.setDesigner("Test Atelier");
        form.setSizeFrom(10);
        form.setSizeTo(18);
        form.setCondition(PatternCondition.GOOD);
        form.setDescription("Listed by the integration suite.");
        return patterns.create(form, member(ownerEmail));
    }

    @Test
    void acceptingOneRequestDeclinesTheSiblingsAndMarksTheListingSwapped() throws Exception {
        Pattern pattern = newPatternFor(DEMO_EMAIL, "Accept flow test dress");
        SwapRequest first = swapRequests.create(RequestType.PATTERN, pattern.getId(),
                member("nadia.okonjo@example.com"), "May I have this one?");
        SwapRequest second = swapRequests.create(RequestType.PATTERN, pattern.getId(),
                member("tom.whitlock@example.com"), "Second in line, happy to wait.");

        MockHttpSession owner = loginAsCenius();
        mockMvc.perform(post("/requests/" + first.getId() + "/accept").session(owner).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/requests"));

        assertThat(requestRepository.findById(first.getId()).orElseThrow().getStatus())
                .isEqualTo(RequestStatus.ACCEPTED);
        assertThat(requestRepository.findById(second.getId()).orElseThrow().getStatus())
                .isEqualTo(RequestStatus.DECLINED);
        assertThat(patternRepository.findById(pattern.getId()).orElseThrow().getStatus())
                .isEqualTo(ListingStatus.SWAPPED);

        // the catalogue and the detail page both report the listing as swapped
        mockMvc.perform(get("/patterns/" + pattern.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Swapped")));
        mockMvc.perform(get("/patterns").param("q", "Accept flow test dress"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No patterns match those filters")));
    }

    @Test
    void decliningLeavesTheListingAvailableForOtherMembers() throws Exception {
        Pattern pattern = newPatternFor(DEMO_EMAIL, "Decline flow test skirt");
        SwapRequest request = swapRequests.create(RequestType.PATTERN, pattern.getId(),
                member("priya.raman@example.com"), "Is this still going?");

        MockHttpSession owner = loginAsCenius();
        mockMvc.perform(post("/requests/" + request.getId() + "/decline").session(owner).with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(requestRepository.findById(request.getId()).orElseThrow().getStatus())
                .isEqualTo(RequestStatus.DECLINED);
        assertThat(patternRepository.findById(pattern.getId()).orElseThrow().getStatus())
                .isEqualTo(ListingStatus.AVAILABLE);
    }

    @Test
    void requesterCanWithdrawAPendingRequest() throws Exception {
        Pattern pattern = newPatternFor(DEMO_EMAIL, "Withdraw flow test top");
        SwapRequest request = swapRequests.create(RequestType.PATTERN, pattern.getId(),
                member("rosie.hallett@example.com"), "Thinking about it.");

        MockHttpSession requester = login("rosie.hallett@example.com", "sewingbee");
        mockMvc.perform(post("/requests/" + request.getId() + "/withdraw").session(requester).with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(requestRepository.findById(request.getId()).orElseThrow().getStatus())
                .isEqualTo(RequestStatus.WITHDRAWN);
        // the owner no longer sees it as pending
        MockHttpSession owner = loginAsCenius();
        mockMvc.perform(get("/requests").session(owner))
                .andExpect(status().isOk());
        assertThat(swapRequests.pendingCount(RequestType.PATTERN, pattern.getId())).isZero();
    }

    @Test
    void webRequestCreationRefusesOwnListingsAndDuplicates() throws Exception {
        Pattern pattern = newPatternFor(DEMO_EMAIL, "Guarded request test coat");
        MockHttpSession owner = loginAsCenius();

        mockMvc.perform(post("/requests").session(owner).with(csrf())
                        .param("listingType", "PATTERN")
                        .param("listingId", pattern.getId().toString())
                        .param("note", "Requesting my own listing"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("flash", containsString("cannot request your own listing")));

        MockHttpSession other = login("imogen.field@example.com", "sewingbee");
        mockMvc.perform(post("/requests").session(other).with(csrf())
                        .param("listingType", "PATTERN")
                        .param("listingId", pattern.getId().toString())
                        .param("note", "Yes please"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patterns/" + pattern.getId()));

        mockMvc.perform(post("/requests").session(other).with(csrf())
                        .param("listingType", "PATTERN")
                        .param("listingId", pattern.getId().toString())
                        .param("note", "Again please"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("flash", containsString("already have a pending request")));

        assertThatThrownBy(() -> swapRequests.create(RequestType.PATTERN, pattern.getId(),
                member("imogen.field@example.com"), "third time"))
                .isInstanceOf(SwapNotAllowedException.class);
    }

    @Test
    void onlyTheOwnerMayAnswerAndOnlyTheRequesterMayWithdraw() throws Exception {
        Pattern pattern = newPatternFor("nadia.okonjo@example.com", "Ownership test dress");
        SwapRequest request = swapRequests.create(RequestType.PATTERN, pattern.getId(),
                member("tom.whitlock@example.com"), "Please consider me.");

        MockHttpSession notOwner = loginAsCenius();
        mockMvc.perform(post("/requests/" + request.getId() + "/accept").session(notOwner).with(csrf()))
                .andExpect(status().isNotFound());

        MockHttpSession owner = login("nadia.okonjo@example.com", "sewingbee");
        mockMvc.perform(post("/requests/" + request.getId() + "/withdraw").session(owner).with(csrf()))
                .andExpect(status().isNotFound());

        assertThat(requestRepository.findById(request.getId()).orElseThrow().getStatus())
                .isEqualTo(RequestStatus.PENDING);
    }

    @Test
    void fabricBundlesRideTheSameHandshake() throws Exception {
        FabricBundle bundle = new FabricBundle("Shared engine test bundle",
                member("priya.raman@example.com"));
        bundle.setFibreContent(FibreContent.LINEN);
        bundle.setDominantColour("Sand");
        bundle.setPieceCount(5);
        bundle.setTotalLengthMetres(new java.math.BigDecimal("2.1"));
        bundle.setCoverHue(200);
        bundle = fabricRepository.save(bundle);

        SwapRequest request = swapRequests.create(RequestType.FABRIC, bundle.getId(),
                member("tom.whitlock@example.com"), "Linen is my favourite.");

        MockHttpSession owner = login("priya.raman@example.com", "sewingbee");
        mockMvc.perform(post("/requests/" + request.getId() + "/accept").session(owner).with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(fabricRepository.findById(bundle.getId()).orElseThrow().getStatus())
                .isEqualTo(ListingStatus.SWAPPED);
    }
}
