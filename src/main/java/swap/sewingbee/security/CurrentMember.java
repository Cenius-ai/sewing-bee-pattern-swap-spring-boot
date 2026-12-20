package swap.sewingbee.security;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Reads the signed-in member from the security context — never from request parameters. */
@Component
public class CurrentMember {

    public Optional<MemberPrincipal> principal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        return auth.getPrincipal() instanceof MemberPrincipal member ? Optional.of(member) : Optional.empty();
    }

    public boolean isSignedIn() {
        return principal().isPresent();
    }
}
