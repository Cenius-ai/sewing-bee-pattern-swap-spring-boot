package swap.sewingbee.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import swap.sewingbee.security.CurrentMember;
import swap.sewingbee.security.MemberPrincipal;

import java.time.Year;

/** Exposes the signed-in member and a few globals (current path, year) to every template. */
@ControllerAdvice
public class GlobalModelAdvice {

    private final CurrentMember currentMember;

    public GlobalModelAdvice(CurrentMember currentMember) {
        this.currentMember = currentMember;
    }

    @ModelAttribute("me")
    public MemberPrincipal currentMember() {
        return currentMember.principal().orElse(null);
    }

    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        return request.getRequestURI();
    }

    @ModelAttribute("currentYear")
    public int currentYear() {
        return Year.now().getValue();
    }
}
