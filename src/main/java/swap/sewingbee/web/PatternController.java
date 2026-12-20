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
import swap.sewingbee.domain.GarmentType;
import swap.sewingbee.domain.ListingStatus;
import swap.sewingbee.domain.Pattern;
import swap.sewingbee.domain.PatternCondition;
import swap.sewingbee.domain.RequestStatus;
import swap.sewingbee.domain.RequestType;
import swap.sewingbee.domain.User;
import swap.sewingbee.security.CurrentMember;
import swap.sewingbee.security.MemberPrincipal;
import swap.sewingbee.service.MemberService;
import swap.sewingbee.service.PatternService;
import swap.sewingbee.service.SwatchHue;
import swap.sewingbee.service.SwapRequestService;
import swap.sewingbee.web.form.PatternForm;
import swap.sewingbee.web.form.RequestForm;

import java.util.ArrayList;
import java.util.List;

/** Pattern catalogue, detail page and owner-only create/edit/delete. */
@Controller
public class PatternController {

    private final PatternService patterns;
    private final SwapRequestService swapRequests;
    private final CurrentMember currentMember;
    private final MemberService members;

    public PatternController(PatternService patterns, SwapRequestService swapRequests,
                             CurrentMember currentMember, MemberService members) {
        this.patterns = patterns;
        this.swapRequests = swapRequests;
        this.currentMember = currentMember;
        this.members = members;
    }

    @GetMapping("/patterns")
    public String browse(@RequestParam(required = false) String size,
                         @RequestParam(required = false) String type,
                         @RequestParam(required = false) String q,
                         Model model) {
        List<String> notices = new ArrayList<>();
        Integer sizeFilter = Filters.parseSize(size, notices);
        GarmentType garmentFilter = Filters.parseEnum(GarmentType.class, type, "garment type", notices);
        String keyword = q == null ? "" : q.trim();

        List<Pattern> results = patterns.search(sizeFilter, garmentFilter, keyword);
        model.addAttribute("results", results);
        model.addAttribute("resultCount", results.size());
        model.addAttribute("size", sizeFilter);
        model.addAttribute("type", garmentFilter);
        model.addAttribute("q", keyword);
        model.addAttribute("garmentTypes", GarmentType.values());
        model.addAttribute("notices", notices);
        model.addAttribute("hasFilters", sizeFilter != null || garmentFilter != null || !keyword.isEmpty());
        return "patterns";
    }

    @GetMapping("/patterns/new")
    public String createForm(Model model) {
        model.addAttribute("form", new PatternForm());
        model.addAttribute("mode", "create");
        model.addAttribute("garmentTypes", GarmentType.values());
        model.addAttribute("conditions", PatternCondition.values());
        return "pattern-form";
    }

    @PostMapping("/patterns")
    public String create(@Valid @ModelAttribute("form") PatternForm form, BindingResult binding,
                         Model model, RedirectAttributes redirect) {
        validateSizeRange(form, binding);
        if (binding.hasErrors()) {
            return renderForm(model, "create", null);
        }
        User owner = members.require(currentMember.principal().orElseThrow().getId());
        Pattern created = patterns.create(form, owner);
        redirect.addFlashAttribute("flash", "“" + created.getTitle() + "” is now in the pattern catalogue.");
        redirect.addFlashAttribute("flashTone", "success");
        return "redirect:/patterns/" + created.getId();
    }

    @GetMapping("/patterns/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Pattern pattern = patterns.require(id);
        MemberPrincipal me = currentMember.principal().orElse(null);
        boolean owned = me != null && pattern.getOwner().getId().equals(me.getId());
        RequestStatus myStatus = me == null
                ? null
                : swapRequests.latestStatusFor(RequestType.PATTERN, id, me.getId()).orElse(null);
        boolean canRequest = me != null && !owned
                && pattern.getStatus() == ListingStatus.AVAILABLE
                && (myStatus == null || myStatus == RequestStatus.DECLINED || myStatus == RequestStatus.WITHDRAWN);

        RequestForm requestForm = new RequestForm();
        requestForm.setListingId(id);
        requestForm.setListingType(RequestType.PATTERN.name());

        model.addAttribute("pattern", pattern);
        model.addAttribute("owned", owned);
        model.addAttribute("myStatus", myStatus);
        model.addAttribute("canRequest", canRequest);
        model.addAttribute("requestForm", requestForm);
        model.addAttribute("pendingCount", owned ? swapRequests.pendingCount(RequestType.PATTERN, id) : 0L);
        model.addAttribute("gist", SwatchHue.bucketForTitle(pattern.getTitle()));
        return "pattern-detail";
    }

    @GetMapping("/patterns/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Long me = currentMember.principal().orElseThrow().getId();
        Pattern pattern = patterns.requireOwned(id, me);
        model.addAttribute("form", PatternForm.from(pattern));
        return renderForm(model, "edit", pattern);
    }

    @PostMapping("/patterns/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") PatternForm form,
                         BindingResult binding, Model model, RedirectAttributes redirect) {
        Long me = currentMember.principal().orElseThrow().getId();
        Pattern existing = patterns.requireOwned(id, me);
        validateSizeRange(form, binding);
        if (binding.hasErrors()) {
            return renderForm(model, "edit", existing);
        }
        patterns.update(id, form, me);
        redirect.addFlashAttribute("flash", "“" + form.getTitle().trim() + "” was updated.");
        redirect.addFlashAttribute("flashTone", "success");
        return "redirect:/patterns/" + id;
    }

    @PostMapping("/patterns/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        Long me = currentMember.principal().orElseThrow().getId();
        String title = patterns.requireOwned(id, me).getTitle();
        patterns.delete(id, me);
        redirect.addFlashAttribute("flash", "“" + title + "” was deleted and its pending requests withdrawn.");
        redirect.addFlashAttribute("flashTone", "success");
        return "redirect:/dashboard";
    }

    private String renderForm(Model model, String mode, Pattern existing) {
        model.addAttribute("mode", mode);
        model.addAttribute("pattern", existing);
        model.addAttribute("garmentTypes", GarmentType.values());
        model.addAttribute("conditions", PatternCondition.values());
        return "pattern-form";
    }

    private void validateSizeRange(PatternForm form, BindingResult binding) {
        if (form.getSizeFrom() != null && form.getSizeTo() != null && form.getSizeFrom() > form.getSizeTo()) {
            binding.rejectValue("sizeTo", "size.range",
                    "The largest size must be the same as or bigger than the smallest size");
        }
    }
}
