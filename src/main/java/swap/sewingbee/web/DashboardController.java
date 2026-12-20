package swap.sewingbee.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import swap.sewingbee.security.CurrentMember;
import swap.sewingbee.security.MemberPrincipal;
import swap.sewingbee.service.DashboardService;
import swap.sewingbee.service.view.DashboardData;

/** "What needs me now?" — the signed-in home. */
@Controller
public class DashboardController {

    private final DashboardService dashboard;
    private final CurrentMember currentMember;

    public DashboardController(DashboardService dashboard, CurrentMember currentMember) {
        this.dashboard = dashboard;
        this.currentMember = currentMember;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        MemberPrincipal me = currentMember.principal().orElseThrow();
        DashboardData data = dashboard.load(me.getId());
        model.addAttribute("data", data);
        model.addAttribute("member", me);
        return "dashboard";
    }
}
