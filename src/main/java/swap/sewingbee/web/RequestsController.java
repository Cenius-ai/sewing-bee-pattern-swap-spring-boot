package swap.sewingbee.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import swap.sewingbee.domain.RequestStatus;
import swap.sewingbee.domain.RequestType;
import swap.sewingbee.domain.SwapRequest;
import swap.sewingbee.domain.User;
import swap.sewingbee.security.CurrentMember;
import swap.sewingbee.service.MemberService;
import swap.sewingbee.service.SwapNotAllowedException;
import swap.sewingbee.service.SwapRequestService;
import swap.sewingbee.service.view.RequestRow;
import swap.sewingbee.web.form.RequestForm;

import java.util.List;
import java.util.Locale;

/** The requests inbox plus the request / accept / decline / withdraw actions. */
@Controller
public class RequestsController {

    private final SwapRequestService swapRequests;
    private final CurrentMember currentMember;
    private final MemberService members;

    public RequestsController(SwapRequestService swapRequests, CurrentMember currentMember,
                              MemberService members) {
        this.swapRequests = swapRequests;
        this.currentMember = currentMember;
        this.members = members;
    }

    @GetMapping("/requests")
    public String inbox(Model model) {
        Long me = currentMember.principal().orElseThrow().getId();
        List<RequestRow> incoming = swapRequests.incomingRows(me);
        List<RequestRow> outgoing = swapRequests.outgoingRows(me);
        model.addAttribute("incoming", incoming);
        model.addAttribute("outgoing", outgoing);
        model.addAttribute("pendingIncoming",
                incoming.stream().filter(row -> row.getStatus() == RequestStatus.PENDING).count());
        return "requests";
    }

    @PostMapping("/requests")
    public String create(@Valid @ModelAttribute("requestForm") RequestForm form, BindingResult binding,
                         RedirectAttributes redirect) {
        RequestType type = parseType(form.getListingType());
        Long listingId = form.getListingId();
        if (listingId == null || type == null) {
            redirect.addFlashAttribute("flash",
                    "That request did not name a listing. Try again from the listing page.");
            redirect.addFlashAttribute("flashTone", "error");
            return "redirect:/patterns";
        }
        if (binding.hasErrors()) {
            redirect.addFlashAttribute("flash", "Your note is too long — keep it under 400 characters.");
            redirect.addFlashAttribute("flashTone", "error");
            return "redirect:" + listingHref(type, listingId);
        }
        User requester = members.require(currentMember.principal().orElseThrow().getId());
        try {
            swapRequests.create(type, listingId, requester, form.getNote());
        } catch (SwapNotAllowedException ex) {
            redirect.addFlashAttribute("flash", ex.getMessage());
            redirect.addFlashAttribute("flashTone", "error");
            return "redirect:" + listingHref(type, listingId);
        }
        redirect.addFlashAttribute("flash", "Your request is on its way. You'll see the answer in Requests.");
        redirect.addFlashAttribute("flashTone", "success");
        return "redirect:" + listingHref(type, listingId);
    }

    @PostMapping("/requests/{id}/accept")
    public String accept(@PathVariable Long id, @RequestParam(required = false) String from,
                         RedirectAttributes redirect) {
        Long me = currentMember.principal().orElseThrow().getId();
        try {
            SwapRequest request = swapRequests.accept(id, me);
            redirect.addFlashAttribute("flash", "Swap agreed. “"
                    + swapRequests.listingTitle(request.getListingType(), request.getListingId())
                    + "” is now marked as swapped and the other requests were declined.");
            redirect.addFlashAttribute("flashTone", "success");
        } catch (SwapNotAllowedException ex) {
            redirect.addFlashAttribute("flash", ex.getMessage());
            redirect.addFlashAttribute("flashTone", "error");
        }
        return back(from);
    }

    @PostMapping("/requests/{id}/decline")
    public String decline(@PathVariable Long id, @RequestParam(required = false) String from,
                          RedirectAttributes redirect) {
        Long me = currentMember.principal().orElseThrow().getId();
        try {
            swapRequests.decline(id, me);
            redirect.addFlashAttribute("flash", "Request declined — the listing stays available.");
            redirect.addFlashAttribute("flashTone", "success");
        } catch (SwapNotAllowedException ex) {
            redirect.addFlashAttribute("flash", ex.getMessage());
            redirect.addFlashAttribute("flashTone", "error");
        }
        return back(from);
    }

    @PostMapping("/requests/{id}/withdraw")
    public String withdraw(@PathVariable Long id, @RequestParam(required = false) String from,
                           RedirectAttributes redirect) {
        Long me = currentMember.principal().orElseThrow().getId();
        try {
            swapRequests.withdraw(id, me);
            redirect.addFlashAttribute("flash", "Request withdrawn.");
            redirect.addFlashAttribute("flashTone", "success");
        } catch (SwapNotAllowedException ex) {
            redirect.addFlashAttribute("flash", ex.getMessage());
            redirect.addFlashAttribute("flashTone", "error");
        }
        return back(from);
    }

    private static String back(String from) {
        return "dashboard".equals(from) ? "redirect:/dashboard" : "redirect:/requests";
    }

    private static RequestType parseType(String raw) {
        if (raw == null) {
            return null;
        }
        try {
            return RequestType.valueOf(raw.trim().toUpperCase(Locale.UK));
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private static String listingHref(RequestType type, Long listingId) {
        return (type == RequestType.PATTERN ? "/patterns/" : "/fabric/") + listingId;
    }
}
