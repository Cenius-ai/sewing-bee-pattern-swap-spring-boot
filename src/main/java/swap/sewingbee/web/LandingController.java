package swap.sewingbee.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import swap.sewingbee.service.FabricService;
import swap.sewingbee.service.MeetingService;
import swap.sewingbee.service.PatternService;

/** The public front door: promise, how a swap works, newest listings. */
@Controller
public class LandingController {

    private final PatternService patterns;
    private final FabricService fabrics;
    private final MeetingService meetings;

    public LandingController(PatternService patterns, FabricService fabrics, MeetingService meetings) {
        this.patterns = patterns;
        this.fabrics = fabrics;
        this.meetings = meetings;
    }

    @GetMapping("/")
    public String landing(Model model) {
        model.addAttribute("newestPatterns", patterns.newest(6));
        model.addAttribute("newestBundles", fabrics.newest(4));
        model.addAttribute("patternCount", patterns.availableCount());
        model.addAttribute("bundleCount", fabrics.availableCount());
        model.addAttribute("nextMeeting", meetings.nextMeeting().orElse(null));
        return "index";
    }
}
