package swap.sewingbee.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import swap.sewingbee.domain.User;
import swap.sewingbee.security.CurrentMember;
import swap.sewingbee.security.MemberUserDetailsService;
import swap.sewingbee.service.MemberService;
import swap.sewingbee.web.form.RegisterForm;

/** Sign-in card, registration, and a tiny health probe. */
@Controller
public class AuthController {

    private static final String DEMO_EMAIL = "cenius@cenius.ai";
    private static final String DEMO_PASSWORD = "cenius";

    private final MemberService members;
    private final CurrentMember currentMember;
    private final MemberUserDetailsService userDetailsService;
    private final HttpSessionSecurityContextRepository contextRepository =
            new HttpSessionSecurityContextRepository();

    public AuthController(MemberService members, CurrentMember currentMember,
                          MemberUserDetailsService userDetailsService) {
        this.members = members;
        this.currentMember = currentMember;
        this.userDetailsService = userDetailsService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String email,
                            @RequestParam(required = false) String error,
                            Model model) {
        if (currentMember.isSignedIn()) {
            return "redirect:/dashboard";
        }
        model.addAttribute("email", email == null ? "" : email);
        model.addAttribute("signInFailed", error != null);
        model.addAttribute("demoEmail", DEMO_EMAIL);
        model.addAttribute("demoPassword", DEMO_PASSWORD);
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (currentMember.isSignedIn()) {
            return "redirect:/dashboard";
        }
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult binding,
                           HttpServletRequest request, HttpServletResponse response) {
        if (form.getConfirmPassword() != null && !form.passwordsMatch()) {
            binding.rejectValue("confirmPassword", "mismatch", "The two passwords do not match");
        }
        if (!binding.hasFieldErrors("email") && members.emailTaken(form.getEmail())) {
            binding.rejectValue("email", "duplicate", "An account with that email already exists — sign in instead");
        }
        if (binding.hasErrors()) {
            return "register";
        }
        User created = members.register(form);
        signIn(request, response, created.getEmail());
        return "redirect:/dashboard";
    }

    @GetMapping("/health")
    @ResponseBody
    public String health() {
        return "ok";
    }

    /** Signs the freshly registered member in through the same context the form login uses. */
    private void signIn(HttpServletRequest request, HttpServletResponse response, String email) {
        UserDetails details = userDetailsService.loadUserByUsername(email);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                details, details.getPassword(), details.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        contextRepository.saveContext(context, request, response);
        session.setMaxInactiveInterval(60 * 60);
    }
}
