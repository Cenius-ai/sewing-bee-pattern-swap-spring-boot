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
import swap.sewingbee.domain.FabricBundle;
import swap.sewingbee.domain.FibreContent;
import swap.sewingbee.domain.ListingStatus;
import swap.sewingbee.domain.RequestStatus;
import swap.sewingbee.domain.RequestType;
import swap.sewingbee.domain.User;
import swap.sewingbee.security.CurrentMember;
import swap.sewingbee.security.MemberPrincipal;
import swap.sewingbee.service.FabricService;
import swap.sewingbee.service.MemberService;
import swap.sewingbee.service.SwatchHue;
import swap.sewingbee.service.SwapRequestService;
import swap.sewingbee.web.form.FabricForm;
import swap.sewingbee.web.form.RequestForm;

import java.util.ArrayList;
import java.util.List;

/** Fabric remnant catalogue, detail page and owner-only create/edit/delete. */
@Controller
public class FabricController {

    private final FabricService fabrics;
    private final SwapRequestService swapRequests;
    private final CurrentMember currentMember;
    private final MemberService members;

    public FabricController(FabricService fabrics, SwapRequestService swapRequests,
                            CurrentMember currentMember, MemberService members) {
        this.fabrics = fabrics;
        this.swapRequests = swapRequests;
        this.currentMember = currentMember;
        this.members = members;
    }

    @GetMapping("/fabric")
    public String browse(@RequestParam(required = false) String fibre,
                         @RequestParam(required = false) String colour,
                         Model model) {
        List<String> notices = new ArrayList<>();
        FibreContent fibreFilter = Filters.parseEnum(FibreContent.class, fibre, "fibre", notices);
        String colourFilter = colour == null ? "" : colour.trim();

        List<FabricBundle> results = fabrics.search(fibreFilter, colourFilter);
        model.addAttribute("results", results);
        model.addAttribute("resultCount", results.size());
        model.addAttribute("fibre", fibreFilter);
        model.addAttribute("colour", colourFilter);
        model.addAttribute("fibres", FibreContent.values());
        model.addAttribute("notices", notices);
        model.addAttribute("hasFilters", fibreFilter != null || !colourFilter.isEmpty());
        return "fabric";
    }

    @GetMapping("/fabric/new")
    public String createForm(Model model) {
        model.addAttribute("form", new FabricForm());
        return renderForm(model, "create", null);
    }

    @PostMapping("/fabric")
    public String create(@Valid @ModelAttribute("form") FabricForm form, BindingResult binding,
                         Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            return renderForm(model, "create", null);
        }
        User owner = members.require(currentMember.principal().orElseThrow().getId());
        FabricBundle created = fabrics.create(form, owner);
        redirect.addFlashAttribute("flash", "“" + created.getTitle() + "” is now in the fabric catalogue.");
        redirect.addFlashAttribute("flashTone", "success");
        return "redirect:/fabric/" + created.getId();
    }

    @GetMapping("/fabric/{id}")
    public String detail(@PathVariable Long id, Model model) {
        FabricBundle bundle = fabrics.require(id);
        MemberPrincipal me = currentMember.principal().orElse(null);
        boolean owned = me != null && bundle.getOwner().getId().equals(me.getId());
        RequestStatus myStatus = me == null
                ? null
                : swapRequests.latestStatusFor(RequestType.FABRIC, id, me.getId()).orElse(null);
        boolean canRequest = me != null && !owned
                && bundle.getStatus() == ListingStatus.AVAILABLE
                && (myStatus == null || myStatus == RequestStatus.DECLINED || myStatus == RequestStatus.WITHDRAWN);

        RequestForm requestForm = new RequestForm();
        requestForm.setListingId(id);
        requestForm.setListingType(RequestType.FABRIC.name());

        model.addAttribute("bundle", bundle);
        model.addAttribute("owned", owned);
        model.addAttribute("myStatus", myStatus);
        model.addAttribute("canRequest", canRequest);
        model.addAttribute("requestForm", requestForm);
        model.addAttribute("pendingCount", owned ? swapRequests.pendingCount(RequestType.FABRIC, id) : 0L);
        model.addAttribute("gist", SwatchHue.bucketForTitle(bundle.getTitle()));
        return "fabric-detail";
    }

    @GetMapping("/fabric/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Long me = currentMember.principal().orElseThrow().getId();
        FabricBundle bundle = fabrics.requireOwned(id, me);
        model.addAttribute("form", FabricForm.from(bundle));
        return renderForm(model, "edit", bundle);
    }

    @PostMapping("/fabric/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") FabricForm form,
                         BindingResult binding, Model model, RedirectAttributes redirect) {
        Long me = currentMember.principal().orElseThrow().getId();
        FabricBundle existing = fabrics.requireOwned(id, me);
        if (binding.hasErrors()) {
            return renderForm(model, "edit", existing);
        }
        fabrics.update(id, form, me);
        redirect.addFlashAttribute("flash", "“" + form.getTitle().trim() + "” was updated.");
        redirect.addFlashAttribute("flashTone", "success");
        return "redirect:/fabric/" + id;
    }

    @PostMapping("/fabric/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        Long me = currentMember.principal().orElseThrow().getId();
        String title = fabrics.requireOwned(id, me).getTitle();
        fabrics.delete(id, me);
        redirect.addFlashAttribute("flash", "“" + title + "” was deleted and its pending requests withdrawn.");
        redirect.addFlashAttribute("flashTone", "success");
        return "redirect:/dashboard";
    }

    private String renderForm(Model model, String mode, FabricBundle existing) {
        model.addAttribute("mode", mode);
        model.addAttribute("bundle", existing);
        model.addAttribute("fibres", FibreContent.values());
        return "fabric-form";
    }
}
